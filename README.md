# Trail Link BLE - ESP32 Android App

A modern Android application for connecting to ESP32 devices via Bluetooth Low Energy (BLE), featuring the Trail Link UI and efficient backend for ESP32 connectivity.

## Features

- 🔵 **ESP32 BLE Connectivity**: Efficient backend service for connecting to ESP32 devices
- 📱 **Trail Link UI**: Modern Jetpack Compose interface with Material 3
- 💬 **Message Management**: Send and receive messages via BLE
- 📊 **Dashboard**: Real-time connection status and statistics
- 📜 **Message History**: Persistent storage using Room database
- 🔧 **Troubleshooting Guide**: Built-in help for connection issues

## Screens

- **Connection Screen**: Scan and connect to ESP32 devices
- **Dashboard**: View connection status, signal strength, and recent messages
- **Message Composer**: Send messages to ESP32
- **Message History**: View all sent and received messages
- **Troubleshooting**: Helpful guide for common connection issues

## Requirements

- Android 8.0 (API 26) or higher
- Bluetooth Low Energy (BLE) support
- Location permission (required for BLE scanning on Android 12+)

## ESP32 Setup

The app uses the Nordic UART Service (NUS) with these UUIDs:

- **Service UUID**: `6E400001-B5A3-F393-E0A9-E50E24DCCA9E`
- **TX Characteristic** (Write): `6E400002-B5A3-F393-E0A9-E50E24DCCA9E`
- **RX Characteristic** (Notify): `6E400003-B5A3-F393-E0A9-E50E24DCCA9E`

See `ESP32_BLUETOOTH_TROUBLESHOOTING.md` for complete ESP32 code examples.

## Building

### Prerequisites

- JDK 17 (full JDK, not just JRE)
- Android SDK
- Gradle 8.2+

### Build Steps

1. Clone the repository:
```bash
git clone https://github.com/20041212S/ESP32-BLE_APP_LORA.git
cd ESP32-BLE_APP_LORA
```

2. Set up Android SDK path in `local.properties`:
```
sdk.dir=/path/to/Android/Sdk
```

3. Build the APK:
```bash
./gradlew assembleDebug
```

The APK will be at: `app/build/outputs/apk/debug/app-debug.apk`

For detailed build instructions, see:
- `BUILD_INSTRUCTIONS_FINAL.md` - General build guide
- `KALI_BUILD_SOLUTION.md` - Kali Linux specific instructions

## Project Structure

```
android-app/
├── app/
│   ├── src/main/java/com/traillink/ble/
│   │   ├── ble/              # BLE service for ESP32
│   │   ├── data/              # Room database
│   │   ├── di/                # Dependency injection
│   │   ├── ui/                # UI screens and components
│   │   └── MainActivity.kt    # Main entry point
│   └── build.gradle.kts       # App build configuration
├── build.gradle               # Project build configuration
└── gradle.properties          # Gradle settings
```

## Technologies

- **Kotlin**: Primary language
- **Jetpack Compose**: Modern UI framework
- **Material 3**: Design system
- **Hilt**: Dependency injection
- **Room**: Local database
- **Coroutines**: Asynchronous operations
- **Navigation Compose**: Screen navigation

## Permissions

The app requires:
- `BLUETOOTH` - Basic Bluetooth access
- `BLUETOOTH_SCAN` - Scan for BLE devices (Android 12+)
- `BLUETOOTH_CONNECT` - Connect to BLE devices (Android 12+)
- `ACCESS_FINE_LOCATION` - Required for BLE scanning (Android 12+)

## Troubleshooting

See `ESP32_BLUETOOTH_TROUBLESHOOTING.md` for:
- Common connection issues
- ESP32 code examples
- Debugging steps
- Quick checklist

## License

This project is part of the Trail Link system for ESP32 LoRa connectivity.

## Contributing

Contributions are welcome! Please feel free to submit issues or pull requests.

## Related Projects

- ESP32 firmware code (see troubleshooting guide for examples)
- Trail Link Companion App (web version)

