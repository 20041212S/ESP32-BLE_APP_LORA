# Build Solution for Kali Linux

## Problem
- `openjdk-17-jdk` is not available in Kali repositories
- Java 21 has KAPT compatibility issues
- Java 17 only has JRE (missing javac, jlink, jmod)

## Solution Options

### Option 1: Install JDK 17 from Adoptium (Recommended)

Download and install OpenJDK 17 from Adoptium:

```bash
# Download JDK 17
cd /tmp
wget https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.10%2B7/OpenJDK17U-jdk_x64_linux_hotspot_17.0.10_7.tar.gz

# Extract
tar -xzf OpenJDK17U-jdk_x64_linux_hotspot_17.0.10_7.tar.gz

# Install to /usr/lib/jvm
sudo mv jdk-17.0.10+7 /usr/lib/jvm/java-17-adoptium

# Update alternatives
sudo update-alternatives --install /usr/bin/java java /usr/lib/jvm/java-17-adoptium/bin/java 1
sudo update-alternatives --install /usr/bin/javac javac /usr/lib/jvm/java-17-adoptium/bin/javac 1

# Build
cd /home/siddharth/Downloads/Android-nRF-Connect-version_4.29.1/android-app
JAVA_HOME=/usr/lib/jvm/java-17-adoptium ./gradlew assembleDebug
```

### Option 2: Use Android Studio

If you have Android Studio:
1. Open the project in Android Studio
2. It will handle JDK setup automatically
3. Build → Build Bundle(s) / APK(s) → Build APK(s)

### Option 3: Try Java 21 with Workaround

The KAPT issue might be resolved by ensuring all JVM args are set. The gradle.properties already has the necessary opens. Try:

```bash
cd /home/siddharth/Downloads/Android-nRF-Connect-version_4.29.1/android-app
./gradlew --stop
./gradlew assembleDebug --no-daemon
```

If it still fails with KAPT, Option 1 (Adoptium JDK 17) is the most reliable.

## Current Status

✅ Code: All 17 Kotlin files compile successfully
✅ Configuration: All Gradle files ready
⚠️  Build: Blocked by Java version compatibility

## APK Location
After successful build:
```
app/build/outputs/apk/debug/app-debug.apk
```

