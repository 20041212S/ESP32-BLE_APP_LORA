#!/bin/bash
# Script to fix Java environment and build APK

set -e

echo "=== Setting up Java environment ==="

# Create bin directory if needed
sudo mkdir -p /usr/lib/jvm/java-17-openjdk-amd64/bin 2>/dev/null || true

# Create symlinks for Java 17 (if not exists)
if [ ! -f "/usr/lib/jvm/java-17-openjdk-amd64/bin/jlink" ]; then
    echo "Creating jlink symlink..."
    sudo ln -sf /usr/bin/jlink /usr/lib/jvm/java-17-openjdk-amd64/bin/jlink
fi

if [ ! -f "/usr/lib/jvm/java-17-openjdk-amd64/bin/javac" ]; then
    echo "Creating javac symlink..."
    sudo ln -sf /usr/bin/javac /usr/lib/jvm/java-17-openjdk-amd64/bin/javac
fi

if [ ! -f "/usr/lib/jvm/java-17-openjdk-amd64/bin/jmod" ]; then
    echo "Creating jmod symlink..."
    sudo ln -sf /usr/bin/jmod /usr/lib/jvm/java-17-openjdk-amd64/bin/jmod
fi

echo "=== Building APK with Java 17 ==="
cd "$(dirname "$0")"

JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew clean assembleDebug

if [ -f "app/build/outputs/apk/debug/app-debug.apk" ]; then
    echo ""
    echo "✅ APK built successfully!"
    echo "Location: $(pwd)/app/build/outputs/apk/debug/app-debug.apk"
    ls -lh app/build/outputs/apk/debug/app-debug.apk
    xdg-open app/build/outputs/apk/debug 2>/dev/null || true
else
    echo ""
    echo "❌ APK build failed."
    exit 1
fi

