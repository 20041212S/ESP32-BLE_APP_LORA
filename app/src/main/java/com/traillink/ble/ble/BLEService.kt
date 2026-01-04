package com.traillink.ble.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import android.os.ParcelUuid
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * ESP32 BLE Service UUIDs - Standard Nordic UART Service
 */
object ESP32BLEUUIDs {
    // Nordic UART Service (commonly used by ESP32)
    val UART_SERVICE_UUID = UUID.fromString("6E400001-B5A3-F393-E0A9-E50E24DCCA9E")
    val UART_TX_CHARACTERISTIC_UUID = UUID.fromString("6E400002-B5A3-F393-E0A9-E50E24DCCA9E") // Write
    val UART_RX_CHARACTERISTIC_UUID = UUID.fromString("6E400003-B5A3-F393-E0A9-E50E24DCCA9E") // Notify
    
    // Client Characteristic Configuration Descriptor
    val CLIENT_CHARACTERISTIC_CONFIG = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
}

/**
 * Efficient BLE Manager for ESP32 connectivity
 */
class BLEService(private val context: Context) {
    
    private val bluetoothManager: BluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager.adapter
    private val bluetoothLeScanner: BluetoothLeScanner? = bluetoothAdapter?.bluetoothLeScanner
    
    private var bluetoothGatt: BluetoothGatt? = null
    private var currentDevice: BluetoothDevice? = null
    
    // State flows for UI observation
    private val _scanState = MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()
    
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()
    
    private val _receivedMessages = MutableStateFlow<List<String>>(emptyList())
    val receivedMessages: StateFlow<List<String>> = _receivedMessages.asStateFlow()
    
    private val _rssi = MutableStateFlow<Int>(0)
    val rssi: StateFlow<Int> = _rssi.asStateFlow()
    
    private val _deviceInfo = MutableStateFlow<DeviceInfo?>(null)
    val deviceInfo: StateFlow<DeviceInfo?> = _deviceInfo.asStateFlow()
    
    private val _receivedMessagesList = mutableListOf<String>()
    
    // GATT characteristics
    private var txCharacteristic: BluetoothGattCharacteristic? = null
    private var rxCharacteristic: BluetoothGattCharacteristic? = null
    
    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val deviceName = device.name ?: "Unknown Device"
            val rssiValue = result.rssi
            
            // Filter for ESP32 devices (you can customize this filter)
            if (deviceName.contains("ESP32", ignoreCase = true) || 
                deviceName.contains("TrailLink", ignoreCase = true) ||
                result.scanRecord?.serviceUuids?.any { it.toString().contains("6E400001", ignoreCase = true) } == true) {
                
                val deviceInfo = DeviceInfo(
                    address = device.address,
                    name = deviceName,
                    rssi = rssiValue
                )
                
                val currentState = _scanState.value
                if (currentState is ScanState.Scanning) {
                    val updatedDevices = currentState.devices.toMutableList()
                    val existingIndex = updatedDevices.indexOfFirst { it.address == device.address }
                    
                    if (existingIndex >= 0) {
                        // Update existing device
                        updatedDevices[existingIndex] = deviceInfo.copy(rssi = rssiValue)
                    } else {
                        // Add new device
                        updatedDevices.add(deviceInfo)
                    }
                    
                    _scanState.value = ScanState.Scanning(updatedDevices)
                }
            }
        }
        
        override fun onScanFailed(errorCode: Int) {
            Log.e("BLEService", "Scan failed: $errorCode")
            _scanState.value = ScanState.Error("Scan failed with error code: $errorCode")
        }
    }
    
    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    if (status == BluetoothGatt.GATT_SUCCESS) {
                        Log.d("BLEService", "Connected to GATT server successfully")
                        _connectionState.value = ConnectionState.Connected
                        bluetoothGatt = gatt
                        currentDevice?.let { device ->
                            _deviceInfo.value = DeviceInfo(
                                address = device.address,
                                name = device.name ?: "Unknown",
                                rssi = 0
                            )
                        }
                        // Discover services
                        gatt.discoverServices()
                    } else {
                        Log.e("BLEService", "Connection failed with status: $status")
                        _connectionState.value = ConnectionState.Error(
                            when (status) {
                                133 -> "Connection failed - Device may already be connected to another device"
                                8 -> "Connection timeout - Check if ESP32 is advertising"
                                19 -> "Device not found - Ensure ESP32 is powered on and advertising"
                                else -> "Connection failed with error code: $status"
                            }
                        )
                        bluetoothGatt?.disconnect()
                        bluetoothGatt = null
                    }
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    Log.d("BLEService", "Disconnected from GATT server (status: $status)")
                    _connectionState.value = ConnectionState.Disconnected
                    bluetoothGatt = null
                    currentDevice = null
                    txCharacteristic = null
                    rxCharacteristic = null
                    
                    // If disconnected unexpectedly, provide helpful message
                    if (status != 0) {
                        Log.w("BLEService", "Unexpected disconnection with status: $status")
                    }
                }
            }
        }
        
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d("BLEService", "Services discovered")
                val service = gatt.getService(ESP32BLEUUIDs.UART_SERVICE_UUID)
                
                if (service != null) {
                    // Get TX characteristic (write)
                    txCharacteristic = service.getCharacteristic(ESP32BLEUUIDs.UART_TX_CHARACTERISTIC_UUID)
                    
                    // Get RX characteristic (notify)
                    rxCharacteristic = service.getCharacteristic(ESP32BLEUUIDs.UART_RX_CHARACTERISTIC_UUID)
                    
                    // Enable notifications for RX
                    rxCharacteristic?.let { characteristic ->
                        gatt.setCharacteristicNotification(characteristic, true)
                        
                        val descriptor = characteristic.getDescriptor(ESP32BLEUUIDs.CLIENT_CHARACTERISTIC_CONFIG)
                        descriptor?.let {
                            it.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                            gatt.writeDescriptor(it)
                        }
                    }
                    
                    _connectionState.value = ConnectionState.Ready
                    Log.d("BLEService", "UART service ready")
                } else {
                    Log.e("BLEService", "UART service not found")
                    _connectionState.value = ConnectionState.Error("UART service not found")
                }
            } else {
                Log.e("BLEService", "Service discovery failed: $status")
                _connectionState.value = ConnectionState.Error("Service discovery failed")
            }
        }
        
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            if (characteristic.uuid == ESP32BLEUUIDs.UART_RX_CHARACTERISTIC_UUID) {
                val data = characteristic.value
                val message = String(data, Charsets.UTF_8)
                Log.d("BLEService", "Received message: $message")
                
                val currentMessages = _receivedMessages.value.toMutableList()
                currentMessages.add(message)
                _receivedMessages.value = currentMessages
            }
        }
        
        override fun onCharacteristicWrite(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.d("BLEService", "Message sent successfully")
            } else {
                Log.e("BLEService", "Failed to send message: $status")
            }
        }
        
        override fun onReadRemoteRssi(gatt: BluetoothGatt, rssi: Int, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                _rssi.value = rssi
            }
        }
    }
    
    /**
     * Start scanning for BLE devices
     */
    @SuppressLint("MissingPermission")
    fun startScan() {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            _scanState.value = ScanState.Error("Bluetooth is not enabled. Please enable Bluetooth in Android settings.")
            return
        }
        
        if (bluetoothLeScanner == null) {
            _scanState.value = ScanState.Error("BLE Scanner not available. Your device may not support BLE.")
            return
        }
        
        _scanState.value = ScanState.Scanning(emptyList())
        
        // Create scan filter for ESP32 devices (optional - can be removed for broader scanning)
        // Note: Filtering by service UUID may miss devices that haven't advertised the service yet
        // For better discovery, you can remove the filter or make it optional
        val scanFilter = ScanFilter.Builder()
            .setServiceUuid(ParcelUuid(ESP32BLEUUIDs.UART_SERVICE_UUID))
            .build()
        
        val scanSettings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .setReportDelay(0) // Report results immediately
            .build()
        
        try {
            // Try with filter first (for devices advertising the service)
            bluetoothLeScanner.startScan(listOf(scanFilter), scanSettings, scanCallback)
            Log.d("BLEService", "Started BLE scan with service filter")
        } catch (e: SecurityException) {
            Log.e("BLEService", "Permission denied for BLE scan", e)
            _scanState.value = ScanState.Error(
                "Permission denied. Please grant Bluetooth and Location permissions in app settings."
            )
        } catch (e: Exception) {
            Log.e("BLEService", "Failed to start scan", e)
            _scanState.value = ScanState.Error("Failed to start scan: ${e.message}")
        }
    }
    
    /**
     * Stop scanning for BLE devices
     */
    @SuppressLint("MissingPermission")
    fun stopScan() {
        bluetoothLeScanner?.stopScan(scanCallback)
        val currentState = _scanState.value
        if (currentState is ScanState.Scanning) {
            _scanState.value = ScanState.Idle
        }
    }
    
    /**
     * Connect to a BLE device
     */
    @SuppressLint("MissingPermission")
    fun connect(deviceAddress: String) {
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            _connectionState.value = ConnectionState.Error("Bluetooth is not enabled")
            return
        }
        
        val device = bluetoothAdapter.getRemoteDevice(deviceAddress)
        currentDevice = device
        _connectionState.value = ConnectionState.Connecting
        
        // Connect with auto-connect disabled for better control
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            bluetoothGatt = device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        } else {
            @Suppress("DEPRECATION")
            bluetoothGatt = device.connectGatt(context, false, gattCallback)
        }
    }
    
    /**
     * Disconnect from current device
     */
    @SuppressLint("MissingPermission")
    fun disconnect() {
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
        currentDevice = null
        _connectionState.value = ConnectionState.Disconnected
    }
    
    /**
     * Send message to ESP32 via BLE
     */
    @SuppressLint("MissingPermission")
    fun sendMessage(message: String): Boolean {
        val characteristic = txCharacteristic
        val gatt = bluetoothGatt
        
        if (characteristic == null || gatt == null) {
            Log.e("BLEService", "Cannot send message: not connected or characteristic not found")
            return false
        }
        
        val data = message.toByteArray(Charsets.UTF_8)
        
        // Split large messages if needed (BLE MTU is typically 20-23 bytes)
        val chunkSize = 20
        if (data.size <= chunkSize) {
            characteristic.value = data
            characteristic.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
            return gatt.writeCharacteristic(characteristic)
        } else {
            // For larger messages, split into chunks
            var offset = 0
            while (offset < data.size) {
                val chunk = data.sliceArray(offset until minOf(offset + chunkSize, data.size))
                characteristic.value = chunk
                characteristic.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                gatt.writeCharacteristic(characteristic)
                offset += chunkSize
                Thread.sleep(10) // Small delay between chunks
            }
            return true
        }
    }
    
    /**
     * Request RSSI update
     */
    @SuppressLint("MissingPermission")
    fun readRssi() {
        bluetoothGatt?.readRemoteRssi()
    }
    
    /**
     * Cleanup resources
     */
    fun cleanup() {
        stopScan()
        disconnect()
    }
}

/**
 * Scan state sealed class
 */
sealed class ScanState {
    object Idle : ScanState()
    data class Scanning(val devices: List<DeviceInfo>) : ScanState()
    data class Error(val message: String) : ScanState()
}

/**
 * Connection state sealed class
 */
sealed class ConnectionState {
    object Disconnected : ConnectionState()
    object Connecting : ConnectionState()
    object Connected : ConnectionState()
    object Ready : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}

/**
 * Device information data class
 */
data class DeviceInfo(
    val address: String,
    val name: String,
    val rssi: Int
)



