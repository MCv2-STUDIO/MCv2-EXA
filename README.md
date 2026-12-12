# MCv2 EXA 0.1.0

An independent Android launcher project for a future ExaGear-style Windows compatibility environment.

## Current status

This is a **starter launcher**, not a working Windows emulator. It can open Android's document picker and let you select a file. It does not execute `.exe` files yet.

## Build in the cloud

1. Create a GitHub account if you do not already have one.
2. Create a new repository named `MCv2-EXA`.
3. Upload the contents of this project ZIP to the repository root.
4. Open the repository's **Actions** tab.
5. Select **Build MCv2 EXA APK** and tap **Run workflow**.
6. When the run finishes, open it and download the `MCv2-EXA-debug-apk` artifact.

The workflow builds `app-debug.apk`.

## Device target

The Android launcher itself is a normal Android app. ARMv7/x86 compatibility components have not yet been added. The Redmi A3's 3 GB RAM is a significant constraint for running Windows software.

## Next engineering stages

1. Verify the APK installs and launches.
2. Add a proper file browser and container data model.
3. Integrate a Linux userspace and Wine.
4. Evaluate an ARMv7-compatible x86 translation path and graphics/audio support.
5. Test with small, legally obtained Windows applications.

## Licensing

This starter contains original project code and standard Android/Gradle configuration. Any future third-party engine, driver, Wine build, or compatibility component must be reviewed for its own license and redistribution requirements.
