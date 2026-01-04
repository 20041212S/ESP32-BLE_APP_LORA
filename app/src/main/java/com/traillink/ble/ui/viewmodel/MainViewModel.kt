package com.traillink.ble.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.traillink.ble.ble.BLEService
import com.traillink.ble.ble.ConnectionState
import com.traillink.ble.ble.DeviceInfo
import com.traillink.ble.ble.ScanState
import com.traillink.ble.data.Message
import com.traillink.ble.data.MessageDirection
import com.traillink.ble.data.MessageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val bleService: BLEService,
    private val messageRepository: MessageRepository
) : ViewModel() {
    
    // BLE State
    val scanState: StateFlow<ScanState> = bleService.scanState
    val connectionState: StateFlow<ConnectionState> = bleService.connectionState
    val deviceInfo: StateFlow<DeviceInfo?> = bleService.deviceInfo
    val rssi: StateFlow<Int> = bleService.rssi
    
    // Messages
    val messages: StateFlow<List<Message>> = messageRepository.getAllMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val messageCount: StateFlow<Int> = messageRepository.getMessageCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    
    val latestSentMessage: StateFlow<Message?> = messages
        .map { it.firstOrNull { msg -> msg.direction == MessageDirection.SENT } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    
    val latestReceivedMessage: StateFlow<Message?> = messages
        .map { it.firstOrNull { msg -> msg.direction == MessageDirection.RECEIVED } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    
    // Observe received messages from BLE
    init {
        viewModelScope.launch {
            bleService.receivedMessages.collect { receivedMessages ->
                if (receivedMessages.isNotEmpty()) {
                    val latestMessage = receivedMessages.last()
                    val msg = Message(
                        content = latestMessage,
                        direction = MessageDirection.RECEIVED,
                        nodeId = deviceInfo.value?.address
                    )
                    messageRepository.insertMessage(msg)
                }
            }
        }
        
        // Periodically read RSSI when connected
        viewModelScope.launch {
            connectionState.collect { state ->
                if (state is ConnectionState.Ready || state is ConnectionState.Connected) {
                    bleService.readRssi()
                }
            }
        }
    }
    
    fun startScan() {
        bleService.startScan()
    }
    
    fun stopScan() {
        bleService.stopScan()
    }
    
    fun connectToDevice(deviceAddress: String) {
        bleService.connect(deviceAddress)
    }
    
    fun disconnect() {
        bleService.disconnect()
    }
    
    fun sendMessage(content: String) {
        viewModelScope.launch {
            val success = bleService.sendMessage(content)
            if (success) {
                val message = Message(
                    content = content,
                    direction = MessageDirection.SENT,
                    nodeId = deviceInfo.value?.address
                )
                messageRepository.insertMessage(message)
            }
        }
    }
    
    fun clearAllMessages() {
        viewModelScope.launch {
            messageRepository.deleteAllMessages()
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        bleService.cleanup()
    }
}



