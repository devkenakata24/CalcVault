# Framework feasibility review

Review date: 2026-12-31

## Findings

### Android Work Profile

Android's official managed-profile model creates a separate profile with separately scoped app data and accounts. The same package can exist in both the primary and work profiles with isolated data. Android documentation also describes work-profile apps as badged and commonly displayed alongside personal apps in launcher surfaces.

Assessment:
- Strong candidate for a controlled Dual-data demonstration.
- Does not provide a calculator-gated private vault UI by itself.
- Does not meet the requirement that the managed copy be absent from ordinary launcher surfaces while still being opened only inside CalcVault.

Reference: https://developer.android.com/work/managed-profiles

### VirtualSpace (chiyuan5/VirtualSpace)

The project README claims Android 9–16 support and multi-instance app virtualization. Its described architecture includes PackageManager and ActivityManager interception, native hooks, service proxies, and device-identity spoofing.

Assessment:
- Technically close to the requested container behavior.
- Its reliance on system-behavior interception and device spoofing creates compatibility, security-review, and Play distribution concerns.
- Do not integrate or ship without an independent source/security review and a clean Android 13 test.

Reference: https://github.com/chiyuan5/VirtualSpace

### ISEKHON/VirtualApp

The repository describes a no-root app-cloning engine and Android 14 support, but explicitly labels itself highly unstable and not recommended for production. Its known-issues document describes hidden-API bypass fragility on newer Android versions.

Assessment:
- Not suitable as a production dependency based on its own warnings.
- Could be inspected for research only; no bypass techniques should be adopted.

References:
- https://github.com/ISEKHON/VirtualApp
- https://github.com/ISEKHON/VirtualApp/blob/main/docs/KNOWN-ISSUES.md

## Decision

No virtualization framework is approved for integration yet.

The next engineering step is a source/license/security review of a candidate that does not require security-evasion behavior, followed by an Android 13 sample-app experiment. Work Profile can be used as a control test for separate app data, but it is not a complete implementation of CalcVault's Hidden UX.

No original application should be uninstalled as part of testing until the container copy is independently verified and the test owner explicitly authorizes that test.
