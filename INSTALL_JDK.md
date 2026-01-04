# Install OpenJDK 17 JDK

To install the full OpenJDK 17 JDK (which includes jlink), run:

```bash
sudo apt-get update
sudo apt-get install openjdk-17-jdk
```

After installation, verify jlink is available:
```bash
/usr/lib/jvm/java-17-openjdk-amd64/bin/jlink --version
```

Then build the APK:
```bash
cd /home/siddharth/Downloads/Android-nRF-Connect-version_4.29.1/android-app
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew assembleDebug
```

## Alternative: Use System jlink

If jlink is available at `/usr/bin/jlink`, we can try creating a symlink or using it directly.




