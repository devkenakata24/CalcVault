# CalcVault UI and feature-state specification

Date: 2027-01-02
Target baseline: Android 13, ordinary third-party app.

## Product information architecture

### 1. Calculator entry
- Keep the existing calculator as the launcher activity.
- Secret-code entry opens the PIN gate.
- Do not imply that the calculator disguise provides app-hiding privileges.

### 2. Private Vault
- Purpose: protect content that CalcVault itself stores and owns (for example, user-selected documents or media, subject to appropriate platform permissions and privacy disclosures).
- This is not an app clone and does not change another app's launcher icon.
- Use labels such as "Private Vault" and "Vault items".

### 3. Dual Apps
- Purpose: a second app instance with OS-enforced separate private data and account state.
- Android 13 generic third-party route: only through a legitimately provisioned managed profile, where supported. The profile must be provisioned through the official user-consent flow by a valid DPC/profile owner.
- The UI must say "Managed profile required" when none exists.
- If profile provisioning cannot be completed, show "Not available on this device" and explain that no clone was created.
- Never label a normal launch shortcut as a Dual app.
- Never silently install, remove, or modify another app.

### 4. Hidden Apps
- Status: unsupported on the reviewed Android 13 public APIs for the requested ordinary-app model.
- Do not present an actionable "Hide" button.
- Do not place original app shortcuts in a list titled "Hidden Apps".
- Show an explanatory, non-actionable state: "True app hiding is not supported on this Android version/device configuration. No app has been hidden."
- Do not use Accessibility to manipulate launcher UI, privileged package-manager calls, launcher replacement, hidden framework hooks, or security-control workarounds.

## Existing-code mismatch to resolve before any feature claim

- `MainActivity.kt` enumerates installed apps, but its primary action says "Hide" even though the action only displays an unsupported message.
- `HiddenAppsActivity.kt` calls `getLaunchIntentForPackage` for the original installed app; it does not start a private/virtual copy.
- The current screen title `Hidden Apps` is therefore inaccurate.
- `PrefsHelper` stores package-name strings in CalcVault preferences only. This does not isolate app data and does not hide launcher entries.
- Do not reuse the current `hidden_packages` preference as proof of a hidden or cloned installation.

## Proposed UI copy

| Screen / control | Copy |
|---|---|
| Main section | App features |
| Private content feature | Private Vault |
| Dual section | Dual Apps |
| Dual unavailable state | A supported managed profile is required. No second app instance has been created. |
| Hidden section | App Hiding |
| Hidden unavailable state | True app hiding is not supported on this Android configuration. No app has been hidden. |
| Original-app action | Open original app |
| Saved metadata | Saved in CalcVault only; original app and its launcher icon are unchanged. |

## Acceptance rules

- Every UI state must describe what the app actually did, not what the user requested.
- "Dual" may be shown as active only after a second OS-isolated instance is verified.
- "Hidden" may be shown as active only after a supported mechanism is verified on the target OS and OEM build.
- No app removal or launcher modification is part of this UI work.
- Do not claim device-level testing: no Android 13 virtualization runtime test has been completed.

## Implementation sequence

1. Replace misleading Hide/Hidden wording with truthful unavailable-state copy.
2. Separate Private Vault navigation from app-instance management.
3. Add Dual Apps UI only as a managed-profile capability gate; do not claim provisioning succeeded unless Android confirms it.
4. Add tests for labels and state transitions.
5. Build and run on the user's Android 13 device only after a separate review of the implementation.
