JARVIS AI - Android (Java, no extra libraries)

=== Tareeqa 1 (sabse aasaan, recommended): GitHub se APK ===
1. github.com par free repo banao, is zip ka sara content upload karo
2. Actions tab -> "Build APK" -> run
3. Artifact "Jarvis-APK" download karo -> install

=== Tareeqa 2: Termux me build ===
pkg update && pkg install openjdk-17 gradle aapt2 unzip
- Android SDK (platforms;android-34 + build-tools) Termux ke liye alag install karni padti hai
- ~/.gradle ya gradle.properties me aapt2 override uncomment karo
- phir: gradle assembleDebug
- APK: app/build/outputs/apk/debug/app-debug.apk

Voice commands: "open whatsapp", "call 0300...", "flashlight on/off",
"volume up", "play <gana>", "search <kuch bhi>", "translate ...", "upload video", "wifi"
