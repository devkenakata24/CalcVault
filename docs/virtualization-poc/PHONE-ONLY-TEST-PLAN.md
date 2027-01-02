# Phone-only Android 13 validation plan

## Purpose

This plan is for the user's Android 13 handset when no Android Studio or computer is available. It does not claim that CalcVault can clone or hide other apps.

## Current baseline

- The installed App Hider build correctly reports that ordinary third-party apps cannot disable another app's launcher activity.
- The current PoC branch contains research documentation only; it does not contain a virtualization engine.
- No sample-app isolation test has yet been performed on the handset.

## Phase 0 — record the device environment

On the handset, open Settings and check:
1. Settings > About phone: record Android version and the device model (do not share IMEI, serial number, phone number, or account identifiers).
2. Settings search: search for "Work profile" and report whether Android shows an existing Work profile or a supported setup option.
3. Do not add a device-management account, install a device-policy controller, or change device administration settings as part of this check.

A Work Profile is only a control experiment for Android's supported profile data isolation. It is not CalcVault's hidden vault UX and work apps may remain visible in launcher surfaces.

## Phase 1 — safe control experiment (only if a Work Profile is already available)

- Use only a harmless sample app with no personal data and no sensitive permissions.
- Install the same sample app in the personal and work profiles through the normal profile UI.
- Put a different harmless marker in each instance, if the sample app supports it.
- Verify each profile sees only its own marker.
- Verify launch and persistence after force-stopping/reopening the sample app.
- Do not remove the personal-profile copy or any existing app.
- If the phone has no Work Profile, stop and report that result; do not attempt to bypass device policy or provision a profile through unofficial methods.

## Phase 2 — evaluate CalcVault product fit

Record separately:
- Whether separate profile data was demonstrated.
- Whether both instances can be launched.
- Whether work-profile apps remain visible in launcher surfaces.
- Whether this meets the requested Dual behavior.
- Whether it fails the requested Hidden behavior.

Do not label a profile-separated app as a CalcVault Hidden instance.

## Safety and authorization

- No original app uninstall/removal test is authorized or included.
- Do not request Accessibility, privileged package-manager access, device identity spoofing, or Play Protect/security bypasses.
- Do not install APKs from unknown mirrors or disable Android security protections.
- Do not use personal or sensitive apps for testing.

## Next engineering decision

If a supported profile control test is possible, document its result. It may establish OS-supported data isolation, but it does not establish that an ordinary third-party CalcVault app can create/manage a private container or satisfy Hidden UX. Any further implementation must be separately justified against Android platform APIs and distribution policy.
