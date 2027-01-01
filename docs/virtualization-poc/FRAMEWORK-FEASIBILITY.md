# Framework feasibility and source review

Review date: 2027-01-01

## Scope and limits

This is a repository/source review only. No framework has been integrated, no APK has been built from this PoC, and no Android 13 device/emulator test has been run. A README claim of OS support is not treated as runtime proof.

## Findings

### Android Work Profile

Android's official managed-profile model creates a separate profile with separately scoped app data and accounts. The same package can exist in both the primary and work profiles with isolated data. Work-profile apps are normally surfaced as managed/badged apps in launcher surfaces.

Assessment:
- Suitable as a controlled demonstration of profile-separated app data where a device/user can provision a work profile.
- Does not provide a calculator-gated private vault UI by itself.
- Does not meet CalcVault's requested Hidden experience where the app is absent from the ordinary launcher but remains accessible only inside CalcVault.

Reference: https://developer.android.com/work/managed-profiles

### VirtualSpace (chiyuan5/VirtualSpace)

Repository reviewed: https://github.com/chiyuan5/VirtualSpace
Reviewed snapshot: main at b1ff7988ac598b00b45c22003390ff43396c1c01 (2026-05-14).

README claims Android 9-16 support, multi-instance virtualization and an MIT license. The repository tree did not contain a LICENSE file at the reviewed snapshot, so the license claim is not independently verifiable from the repository's license file. Do not copy or redistribute it until the licensing status is clarified.

Source-level observations:
- App module uses compileSdk 34, minSdk 28, targetSdk 34 and Java 17.
- Manifest requests QUERY_ALL_PACKAGES, REQUEST_DELETE_PACKAGES, GET_PACKAGE_SIZE and RECEIVE_BOOT_COMPLETED.
- Core code includes virtual package/activity managers, a virtual file-system abstraction, Binder service interception, and generated device/Android identifiers.
- BinderHook uses reflection to access Android framework internals such as ServiceManager and its service cache.
- The build workflow runs Gradle assembleDebug and assembleRelease. It does not demonstrate successful runtime behavior on Android 13 devices or prove app-data isolation.
- The README's Android-version list and build workflow are not evidence that the Hidden requirement works after original-app removal.

Assessment:
- The approach depends on framework interception and hidden/internal Android implementation details. This is a major compatibility and security-review concern for a general-purpose app distributed to ordinary users.
- Device-identity spoofing and broad package visibility increase privacy, policy and trust concerns.
- The repository's license status is unclear at the reviewed revision.
- Do not integrate or ship this framework in CalcVault.

### Android platform security constraints

Android isolates apps using OS-enforced per-app identities and sandboxing. An ordinary app cannot simply take over another app's private sandbox or assume privileged package-manager/system-service authority. Any proposal that depends on breaking those boundaries is rejected.

References:
- https://source.android.com/docs/security/app-sandbox
- https://source.android.com/docs/compatibility/13/android-13-cdd
- https://source.android.com/docs/core/virtualization/security

## Decision

No reviewed framework is approved for integration.

- VirtualSpace: rejected for CalcVault integration at this time due to internal framework interception, device-identity spoofing, unverified license file, and lack of device-level proof.
- Work Profile: retained only as a standards-based control experiment for separate app data; it does not satisfy the requested Hidden UX.
- No implementation should attempt to bypass Play Protect, Android permission boundaries, app integrity checks, or another app's security controls.

## Remaining validation

The following steps require a clean Android 13 test device/emulator and an explicitly controlled harmless sample app:
1. Demonstrate separate data through a supported Android profile/container mechanism.
2. Verify persistence after process restart and device reboot.
3. Record launcher visibility and clearly mark whether the result meets Dual or Hidden requirements.
4. Do not remove the original app as part of any experiment unless the supported mechanism and test procedure are independently verified and the test owner explicitly authorizes that specific action.

Until those device tests are completed, the PoC status remains **research complete; runtime validation pending**. No production code, APK, or release has been changed.
