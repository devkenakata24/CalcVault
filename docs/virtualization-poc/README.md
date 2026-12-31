# Android App Virtualization PoC

## Status

Research and test-plan scaffold only. No virtualization engine or app-cloning behavior is implemented yet.

## Product requirements

- Keep CalcVault as a normal launcher app; do not request or become the default Home/Launcher app.
- A Dual instance must have a separate app data area and account state from the original.
- A Hidden instance must remain launchable inside the supported container after the original app is removed from the normal Android profile.
- Never remove the original app until the container copy has launched successfully, its test data has been verified, and the user explicitly confirms the removal test.
- Do not bypass Play Protect, Android permission boundaries, app integrity checks, or another app's security controls.

## PoC scope

Use only a harmless, purpose-built sample APK with no personal data and no sensitive permissions. Test on an Android 13 device/emulator.

### Gate A — separate instance

1. Install the sample app normally.
2. Launch it and store a unique test marker in its private app storage.
3. Launch a container-managed instance, if the selected framework supports it.
4. Verify the two instances do not read or overwrite each other's private marker.
5. Verify launch, process restart, and app data persistence.

### Gate B — original-app removal (only after Gate A passes)

1. Preserve the normal installation and its test marker.
2. Confirm the container copy starts and persists independently.
3. Remove only the sample app's normal-profile installation, with explicit test-owner confirmation.
4. Reboot the device and verify whether the container copy still starts and retains its own test marker.
5. Record all failures and Android/Play Protect warnings. Stop if the method requires privileged access, security bypasses, or misleading users.

## Acceptance criteria

- Separate private data is demonstrated, not inferred from two icons.
- Container instance remains usable after original uninstall and reboot.
- No Accessibility abuse, launcher substitution, privileged package-manager operations, or security-evasion behavior is required.
- Android 13 compatibility is repeatable on a clean test environment.
- Limitations and Play distribution/policy risks are documented.

## Current result

Not tested yet. This branch contains only the plan. A framework must pass a source review and compatibility review before implementation is selected.
