# Android Virtualization PoC — Safety and Feasibility Plan

## Status
Experimental only. This branch is isolated from `main`. No production code, release APK, or pull request merge is authorized by this work.

## Product requirements to validate
- Dual: two usable instances of a selected test app with independently stored app data.
- Hidden: a test-app instance remains launchable from the CalcVault-style container after the ordinary-profile copy is removed.
- The device's existing launcher remains the default launcher.
- Never remove the ordinary-profile app until the container copy has been installed, launched, and its test data independently verified.

## Non-goals
- No Accessibility Service, device-admin abuse, privileged API assumptions, launcher replacement, package-manager tricks, or security/Play Protect evasion.
- No attempt to access another app's private data or migrate credentials.
- No tests with banking, identity, messaging, or other sensitive real-world apps. Use only a purpose-built sample app with disposable data.

## Feasibility findings
- Android Work Profile provides a supported separate user/profile and per-profile app data, but apps are visibly badged and this does not by itself provide a hidden vault.
- Android Virtualization Framework APIs are restricted system APIs and are not a general third-party app-cloning interface.
- Third-party virtual-container projects require careful Android-version, architecture, security, maintenance, and license review. A project claiming compatibility is not sufficient evidence of production readiness.

## PoC test sequence
1. Record the test device model, Android version, ABI, available storage, and security patch level.
2. Build a minimal sample app that stores a random non-sensitive marker locally.
3. Verify whether a candidate container can install and launch the sample app without modifying the host launcher.
4. Verify two sample instances have independent markers and independent app state.
5. Verify restart, process death, and container update behavior.
6. Only after the above passes, on a disposable test device and with an independently backed-up sample app, evaluate whether the container instance remains launchable after removing the sample app from the ordinary profile.
7. Record crashes, missing services, notifications, network behavior, compatibility limitations, license obligations, and Play distribution risks.

## Acceptance criteria
- No data loss or changes to personal apps.
- Independent state is demonstrated, not inferred from UI labels.
- Container copy launches after host app restart.
- Any uninstall test uses only the disposable sample app and is performed only after successful backup and verification.
- License permits the intended distribution model.
- No unresolved high-risk security or policy issue.

## Current limitation
A GitHub branch and this plan do not constitute a working virtualization engine. Device/emulator execution and build verification are still required before any feature can be claimed as implemented.
