# MCv2 EXA v0.3.0 — Compatibility Lab

Android starter project for MASKCRAFTv2. This version adds on-device diagnostics for supported Android ABIs, app process bitness, RAM, available storage and CPU core count. The report can be copied for compatibility testing.

## Current capabilities
- Local container profile management (name, resolution, color depth, active profile).
- Persisted selection of a Windows EXE document (selection only; it is not executed).
- Device compatibility report.
- GitHub Actions debug APK build.

## Not implemented
No Linux userspace, Wine, Box86/Box64, graphics translation, audio bridge or Windows EXE execution is included. Device diagnostics do not imply that a runtime is installed.

## Architecture note
The app reports the ABIs actually exposed by Android. A 32-bit ARM device requires a compatible 32-bit ARM runtime path; Box64 is not a substitute for Box86 on ARMv7. The full runtime integration is a separate engineering task and must be validated on the target device.

## Build
Open the repository's **Actions** tab and run **Build MCv2 EXA APK**, or push to `main` to trigger the workflow.
