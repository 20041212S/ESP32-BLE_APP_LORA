# Quick Build Instructions

## To Build the APK:

**Step 1:** Create jlink symlink (requires sudo password):
```bash
sudo ln -sf /usr/bin/jlink /usr/lib/jvm/java-17-openjdk-amd64/bin/jlink
```

**Step 2:** Build the APK:
```bash
cd /home/siddharth/Downloads/Android-nRF-Connect-version_4.29.1/android-app
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew assembleDebug
```

**Step 3:** The APK will be at:
```
app/build/outputs/apk/debug/app-debug.apk
```

## Or Use the Build Script:

```bash
cd /home/siddharth/Downloads/Android-nRF-Connect-version_4.29.1/android-app
./build-with-jlink.sh
```

This script will:
1. Ask for sudo password to create the symlink
2. Build the APK automatically
3. Show you where the APK is located

## Alternative: Install Full JDK 17

```bash
sudo apt-get update
sudo apt-get install openjdk-17-jdk
```

Then build normally:
```bash
cd /home/siddharth/Downloads/Android-nRF-Connect-version_4.29.1/android-app
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew assembleDebug
```

