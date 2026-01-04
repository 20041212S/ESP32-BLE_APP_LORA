# ESP32 Bluetooth Connection Troubleshooting Guide

## Common Issues and Solutions

### 1. Bluetooth Type Mismatch
**Problem:** ESP32 supports both Classic Bluetooth and BLE (Bluetooth Low Energy). The app and ESP32 must use the same type.

**Solution:**
- This app uses **BLE (Bluetooth Low Energy)**
- Ensure your ESP32 code uses BLE, not Classic Bluetooth
- ESP32 BLE example:
  ```cpp
  #include <BLEDevice.h>
  #include <BLEServer.h>
  #include <BLEUtils.h>
  #include <BLE2902.h>
  ```

### 2. ESP32 Not Advertising
**Problem:** ESP32 must be actively advertising for the app to discover it.

**Solution:**
- Ensure BLE advertising is started in ESP32 code:
  ```cpp
  BLEDevice::init("YourDeviceName");
  BLEServer *pServer = BLEDevice::createServer();
  // ... setup services ...
  pServer->getAdvertising()->start();
  ```
- Check that advertising interval is reasonable (not too long)
- Verify ESP32 is powered on and running

### 3. App Permissions (Android 12+)
**Problem:** Android 12+ requires explicit Bluetooth permissions.

**Solution:**
- The app requests these permissions automatically:
  - `BLUETOOTH_SCAN`
  - `BLUETOOTH_CONNECT`
  - `ACCESS_FINE_LOCATION` (required for BLE scanning)
- If permissions are denied, go to:
  - Settings → Apps → Trail Link BLE → Permissions
  - Enable Bluetooth and Location permissions

### 4. UUID Mismatch (BLE)
**Problem:** Service and characteristic UUIDs must match exactly between app and ESP32.

**Solution:**
- **App uses Nordic UART Service UUIDs:**
  - Service: `6E400001-B5A3-F393-E0A9-E50E24DCCA9E`
  - TX (Write): `6E400002-B5A3-F393-E0A9-E50E24DCCA9E`
  - RX (Notify): `6E400003-B5A3-F393-E0A9-E50E24DCCA9E`
- **ESP32 code must use matching UUIDs:**
  ```cpp
  #define SERVICE_UUID        "6E400001-B5A3-F393-E0A9-E50E24DCCA9E"
  #define CHARACTERISTIC_UUID_TX "6E400002-B5A3-F393-E0A9-E50E24DCCA9E"
  #define CHARACTERISTIC_UUID_RX "6E400003-B5A3-F393-E0A9-E50E24DCCA9E"
  ```

### 5. Already Connected Device
**Problem:** ESP32 allows only one BLE connection at a time.

**Solution:**
- Disconnect from other devices/apps first
- If app shows "Already Connected":
  - Disconnect from current connection
  - Wait a few seconds
  - Try connecting again
- ESP32 code should handle disconnection:
  ```cpp
  void onDisconnect(BLEServer* pServer) {
    BLEDevice::startAdvertising();
  }
  ```

### 6. Power or Reset Issues
**Problem:** Insufficient power or connection issues.

**Solution:**
- Use a good quality USB cable
- Ensure stable power supply (5V, 500mA minimum)
- Try resetting ESP32 (press RESET button)
- Check USB port is working (try different port)
- Verify ESP32 board is not damaged

### 7. App-side Logic Issues
**Problem:** Improper scan, connect, or service discovery sequence.

**Solution:**
- **Proper sequence:**
  1. Enable Bluetooth on Android device
  2. Start scan (app does this automatically)
  3. Wait for ESP32 to appear in device list
  4. Tap "Connect" on the ESP32 device
  5. Wait for "Ready" status
  6. Send messages

- **If connection fails:**
  - Check connection state in app
  - Try disconnecting and reconnecting
  - Restart Bluetooth on Android device
  - Restart ESP32

## Debugging Steps

### On Android Device:
1. Enable Developer Options
2. Enable "Bluetooth HCI snoop log"
3. Check app logs: `adb logcat | grep BLEService`

### On ESP32:
1. Use Serial Monitor (115200 baud)
2. Check for error messages
3. Verify advertising status
4. Monitor connection events

## ESP32 Code Template

```cpp
#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLEUtils.h>
#include <BLE2902.h>

#define SERVICE_UUID        "6E400001-B5A3-F393-E0A9-E50E24DCCA9E"
#define CHARACTERISTIC_UUID_TX "6E400002-B5A3-F393-E0A9-E50E24DCCA9E"
#define CHARACTERISTIC_UUID_RX "6E400003-B5A3-F393-E0A9-E50E24DCCA9E"

BLECharacteristic *pCharacteristicTX;
bool deviceConnected = false;

class MyServerCallbacks: public BLEServerCallbacks {
    void onConnect(BLEServer* pServer) {
      deviceConnected = true;
    }
    void onDisconnect(BLEServer* pServer) {
      deviceConnected = false;
      BLEDevice::startAdvertising();
    }
};

class MyCallbacks: public BLECharacteristicCallbacks {
    void onWrite(BLECharacteristic *pCharacteristic) {
      std::string rxValue = pCharacteristic->getValue();
      if (rxValue.length() > 0) {
        Serial.println("Received: ");
        for (int i = 0; i < rxValue.length(); i++) {
          Serial.print(rxValue[i]);
        }
        Serial.println();
      }
    }
};

void setup() {
  Serial.begin(115200);
  
  BLEDevice::init("TrailLink-ESP32");
  BLEServer *pServer = BLEDevice::createServer();
  pServer->setCallbacks(new MyServerCallbacks());
  
  BLEService *pService = pServer->createService(SERVICE_UUID);
  
  pCharacteristicTX = pService->createCharacteristic(
    CHARACTERISTIC_UUID_TX,
    BLECharacteristic::PROPERTY_NOTIFY
  );
  pCharacteristicTX->addDescriptor(new BLE2902());
  
  BLECharacteristic *pCharacteristicRX = pService->createCharacteristic(
    CHARACTERISTIC_UUID_RX,
    BLECharacteristic::PROPERTY_WRITE
  );
  pCharacteristicRX->setCallbacks(new MyCallbacks());
  
  pService->start();
  pServer->getAdvertising()->start();
  Serial.println("BLE Server Started");
}

void loop() {
  if (deviceConnected) {
    // Send data if needed
    // pCharacteristicTX->setValue("Hello");
    // pCharacteristicTX->notify();
  }
  delay(1000);
}
```

## Quick Checklist

- [ ] ESP32 is powered on
- [ ] Bluetooth enabled on Android device
- [ ] App permissions granted
- [ ] ESP32 is advertising (check Serial Monitor)
- [ ] UUIDs match exactly
- [ ] No other device connected to ESP32
- [ ] Within BLE range (~10 meters)
- [ ] ESP32 code compiled and uploaded correctly

## Still Having Issues?

1. Check ESP32 Serial Monitor for errors
2. Verify ESP32 board is working (test with simple LED blink)
3. Try a different ESP32 board
4. Check Android device Bluetooth is working (test with other BLE devices)
5. Review app connection logs


