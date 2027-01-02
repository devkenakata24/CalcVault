# CalcVault product feasibility: Dual and Hidden

Review date: 2027-01-02
Target: Android 13, ordinary third-party application, no root or privileged system access.

## Executive result

The current CalcVault app is a launcher-disguised calculator plus a PIN-gated UI. It can enumerate visible installed applications and launch their original activities. It does not clone, virtualize, or hide other installed apps.

The requested product has two distinct requirements:

- **Dual:** run a second instance of an app with separate private data and account state.
- **Hidden:** make an app available only inside CalcVault while it is absent from the ordinary Android launcher, without relying on a replacement launcher or privileged/system access.

No standards-compliant, generally available Android 13 API was identified that lets an ordinary third-party app install and run arbitrary third-party APKs inside its own private sandbox while providing full app compatibility. Android's app sandbox and Android 13 compatibility requirements constrain alternate runtimes; a runtime must not obtain another app's sandbox or system-only privileges.

## Current source inspection

Inspected on branch `poc/android-virtual-container`:

- `app/src/main/AndroidManifest.xml`: calculator launcher activity, biometric permissions, and package visibility query permission; no managed-profile owner or app-runtime implementation.
- `MainActivity.kt`: lists installed non-system apps and explicitly reports that hiding is unsupported.
- `HiddenAppsActivity.kt`: launches the original installed package via PackageManager; it does not launch a virtual copy.
- `docs/virtualization-poc/FRAMEWORK-FEASIBILITY.md`: previously rejected VirtualSpace integration due to internal framework/Binder interception, device-identity spoofing, unclear license evidence and lack of device runtime proof.

## Supported Android options

### Managed / Work Profile

Android's managed profile provides OS-enforced separate app data and accounts for the same package. Android 13 compatibility requirements also call for managed apps to be visibly badged. The profile is managed through DevicePolicyManager and a profile-owner / DPC provisioning flow.

Assessment:
- Can support a legitimate separate app-data instance if the device successfully provisions a managed profile and the app is installed there.
- Requires a supported provisioning/management flow; it is not a private in-app virtual container that CalcVault can freely create without user-visible profile management.
- Work apps remain identifiable as managed apps in launcher surfaces; this does not meet the requested Hidden behavior.
- The user's Realme setup asking for an IT admin code means that particular setup path is not currently provisioned for personal use. Do not seek unofficial enrollment workarounds.

### Android secondary users

A secondary Android user has OS-separated app data, but user switching and app installation are system-level user-management functions. This is a device-level separation feature, not an in-app vault. It does not meet Hidden UX.

### In-app APK virtualization

A general-purpose runtime would need to safely reproduce package installation, app lifecycle, permissions, intents, storage, notifications, services, and platform APIs. Reimplementing these through hidden framework hooks, Binder interception, privileged operations, sandbox sharing, or device-identity spoofing is not acceptable for CalcVault. It would also carry significant Android-version compatibility and distribution-policy risks.

## Engineering decision

1. Do not implement a fake "clone" list that merely opens the original app and labels it Dual or Hidden.
2. Do not integrate VirtualSpace based on its current reviewed state.
3. Do not attempt to hide another app by disabling its launcher component, taking over the Home role, using Accessibility to manipulate system UI, or bypassing Play Protect.
4. Keep the existing calculator/PIN vault UI separate from claims about app cloning.
5. A limited, clearly labelled **Dual via managed profile** feature may be considered only if a supported user-driven provisioning path is validated on the target device and product/distribution requirements are met. It will not be marketed as Hidden.
6. The exact requested Hidden behavior is currently **not feasible as a generally compatible ordinary third-party Android 13 app under the reviewed supported APIs**. Revisit only if a documented public Android API or OEM-supported integration becomes available.

## Device test status

- Android 13 handset available.
- No Work Profile was provisioned; the handset's attempted setup requested an IT-admin enrollment code.
- Multiple Users settings are present, but no separate-user experiment has been performed. It is not necessary to continue that test to decide the Hidden limitation.
- No original app has been removed.
- No PoC APK has been built or installed from this branch.
- No production source, main branch, existing PR, or release APK was changed.

## Next safe engineering work

- Update product/UI copy so CalcVault never claims an app is hidden or cloned when it only stores a package entry or launches the original app.
- Keep the calculator disguise and PIN-gated private content vault as independently implementable features.
- If Dual via managed profile remains a product option, design a transparent profile-owner provisioning prototype and validate it on a supported test environment before committing to implementation. No enrollment workaround or user-data removal is part of this work.


## Official Android API verification (2027-01-02)

The platform references were checked again against the Android 13 compatibility requirements and current SDK API reference:

- Android 13 managed-profile support requires managed applications and related launcher/UI surfaces to carry a visible work-profile badge. This is incompatible with the requested invisible Hidden mode. The platform also requires the supported DPC/profile-owner provisioning flow and user-facing consent: https://source.android.com/docs/compatibility/13/android-13-cdd
- Android's DPC guide describes the managed-profile route as a Device Policy Controller becoming profile owner and initiating the platform provisioning flow. A settings screen asking for an organization/IT administrator code is not a supported self-service path that CalcVault can bypass: https://developer.android.com/work/dpc/build-dpc
- The public `UserManager.USER_TYPE_PROFILE_CLONE` constant is marked as added in API level 35, not Android 13/API 33. It therefore cannot be used as an Android 13 solution: https://developer.android.com/reference/android/os/UserManager
- The public DevicePolicyManager APIs describe managed-profile provisioning; they do not grant an ordinary application permission to silently create profiles, install arbitrary apps into them, or conceal profile apps from the system launcher: https://developer.android.com/reference/android/app/admin/DevicePolicyManager

### Updated decision

- **Hidden:** no supported Android 13 public API path has been found for an ordinary third-party app to make arbitrary installed apps disappear from the normal launcher while keeping them privately runnable inside CalcVault. Do not implement this through launcher manipulation, Accessibility automation, package-manager abuse, hidden framework hooks, or security-control workarounds.
- **Dual:** a managed profile can provide OS-enforced separate app data only when a legitimate DPC/profile-owner provisioning flow succeeds. The user’s current handset setup has not provisioned such a profile, and the required visible work-profile indicators mean this still would not meet Hidden mode. Do not build a fake Dual feature or ask the user to obtain an organization code.
- **Next safe product direction:** keep the calculator/PIN entry and build a clearly separate Private Vault for content that CalcVault itself owns, if the product owner chooses that scope. This is not a substitute for app cloning or hiding and must not be marketed as such.
- No APK, production code, main branch, or existing PR is changed by this verification note.
