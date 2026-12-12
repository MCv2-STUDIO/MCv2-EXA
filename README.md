# MCv2 EXA v0.2.0

Developer: MASKCRAFTv2

MCv2 EXA is an experimental Android project aiming to provide a low-resource-friendly interface for managing Windows compatibility environments.

## What's new in 0.2.0
- ExaGear-inspired dark container manager UI.
- Create, select, edit and delete local container profiles.
- Save display resolution and color-depth preferences locally.
- Select an EXE document and remember its URI.
- GitHub Actions debug APK build.

## Important status
This version is still a launcher and profile manager. It does **not** include Wine, Box86, a Linux root filesystem, a Windows runtime, or an executable loader. Selecting an EXE only stores the document reference; it does not run the program. Container profiles are settings records, not actual emulated Windows containers.

## Build
Requires JDK 17 and Gradle 8.9. Run `gradle assembleDebug`.
