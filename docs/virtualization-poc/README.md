# Android App Virtualization PoC

## Status

Source/license feasibility review completed on 2027-01-01. Runtime validation is still pending. No virtualization engine or app-cloning behavior is implemented, and no APK has been built or tested from this PoC.

## Product requirements

- Keep CalcVault as a normal launcher app; do not request or become the default Home/Launcher app.
- A Dual instance must have a separate app data area and account state from the original.
- A Hidden instance must remain launchable inside a supported, standards-compliant container after the original app is removed from the normal Android profile.
- Never remove the original app until the container copy has launched successfully, its test data has been verified, and the user explicitly confirms that specific test.
- Do not bypass Play Protect, Android permission boundaries, app integrity checks, or another app's security controls.

## PoC scope

Use only a harmless, purpose-built sample APK with no personal data and no sensitive permissions. Runtime validation requires an Android 13 device/emulator.

### Gate A — separate instance

1. Install the sample app normally.
2. Launch it and store a unique test marker in its private app storage.
3. Use a supported Android profile/container mechanism, if available.
4. Verify the two instances do not read or overwrite each other's private marker.
5. Verify launch, process restart, and app data persistence.

### Gate B — original-app removal

Not authorized or scheduled. Do not perform this as part of the current PoC. Any future proposal would require a supported mechanism, independent verification, and explicit test-owner authorization for that exact action.

## Acceptance criteria

- Separate private data is demonstrated, not inferred from two icons.
- Runtime behavior survives process restart and device reboot.
- No Accessibility abuse, launcher substitution, privileged package-manager operations, or security-evasion behavior is required.
- Android 13 compatibility is repeatable on a clean test environment.
- Limitations and distribution/policy risks are documented.

## Phone-only Android 13 validation

A handset-only procedure is documented in [PHONE-ONLY-TEST-PLAN.md](PHONE-ONLY-TEST-PLAN.md). It starts with a non-invasive Work Profile availability check and does not authorize app removal or unofficial profile provisioning.

## Current result

- Source/license review: complete; see [FRAMEWORK-FEASIBILITY.md](FRAMEWORK-FEASIBILITY.md).
- Framework decision: no reviewed framework approved for integration.
- Android 13 runtime test: pending; requires access to a test device/emulator.
- Product implementation: not started.
- Main branch, existing PR, and release APK: unchanged.
