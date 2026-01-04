#!/bin/bash
# Build script for Trail Link BLE APK

echo "Building Trail Link BLE APK..."

# Try Java 17 first (if jlink exists), otherwise use Java 21
if [ -f "/usr/lib/jvm/java-17-openjdk-amd64/bin/jlink" ]; then
    export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
    echo "Using Java 17"
elif [ -d "/usr/lib/jvm/java-17-openjdk-amd64" ]; then
    # Java 17 exists but no jlink - try Java 21 with KAPT fixes
    unset JAVA_HOME
    echo "Using Java 21 (Java 17 missing jlink)"
else
    unset JAVA_HOME
    echo "Using default Java"
fi

./gradlew clean
./gradlew assembleDebug

if [ -f "app/build/outputs/apk/debug/app-debug.apk" ]; then
    echo ""
    echo "✅ APK built successfully!"
    echo "Location: app/build/outputs/apk/debug/app-debug.apk"
    ls -lh app/build/outputs/apk/debug/app-debug.apk
else
    echo ""
    echo "❌ APK build failed. Check errors above."
    exit 1
fi




