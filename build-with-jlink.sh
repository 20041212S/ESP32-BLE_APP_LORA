#!/bin/bash
# Build script that creates jlink symlink and builds APK

echo "Setting up jlink symlink..."
# Create bin directory if it doesn't exist
mkdir -p /usr/lib/jvm/java-17-openjdk-amd64/bin 2>/dev/null || true

# Create symlink (requires sudo)
if [ ! -f "/usr/lib/jvm/java-17-openjdk-amd64/bin/jlink" ]; then
    echo "Creating jlink symlink (requires sudo password)..."
    sudo ln -sf /usr/bin/jlink /usr/lib/jvm/java-17-openjdk-amd64/bin/jlink
fi

echo "Building APK with Java 17..."
cd "$(dirname "$0")"
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew clean assembleDebug

if [ -f "app/build/outputs/apk/debug/app-debug.apk" ]; then
    echo ""
    echo "✅ APK built successfully!"
    echo "Location: $(pwd)/app/build/outputs/apk/debug/app-debug.apk"
    ls -lh app/build/outputs/apk/debug/app-debug.apk
else
    echo ""
    echo "❌ APK build failed."
    exit 1
fi



