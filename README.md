# Android Bridge V3

A standalone, modular Android bridge foundation for apps and agents that need explicitly authorized access to Android capabilities.

> **Status: experimental foundation.** This is not yet a finished Android app or a verified Shizuku integration. Build and device validation remain outstanding.

## Goals
- Android 14+ baseline (API 34+).
- Reusable core independent of Jovi Assistant.
- Shizuku and Termux/rish as optional, separately permissioned providers.
- MCP and HTTP as independent future transports.
- Explicit user approval, deny-by-default policy, and audit events.
- No artificial usage quota; Android and provider permissions still apply.

## Modules
- `:bridge-core`: typed actions, policy, consent and audit contracts.
- `:bridge-shizuku`: provider boundary (SDK binding is a later milestone).
- `:app`: minimal demo host.

Termux/rish, MCP, HTTP, persistent audit storage and consent UI are planned, not yet implemented.

## Security
1. Typed actions only; arbitrary shell text is never a bridge action.
2. Unknown actions are denied.
3. Sensitive actions require explicit user confirmation.
4. Provider availability is not authorization.
5. Audit events must not contain secrets or private command payloads.
6. Missing permission or provider failure must fail closed.

## Build
Requirements: JDK 17, Android SDK Platform 35, Gradle 8.9.
```bash
gradle assembleDebug
gradle test
```

## Roadmap
- [x] Standalone repository and module boundaries.
- [x] Typed action policy, consent and audit contracts.
- [x] Shizuku provider abstraction.
- [ ] Official Shizuku SDK binding and permission lifecycle.
- [ ] Termux/rish provider.
- [ ] MCP and authenticated local HTTP transports.
- [ ] Consent UI, persistent audit log, CI and device tests.
- [ ] Security review and versioned release.

Android API 34+ is the target, not a guarantee of identical OEM behavior. No component silently elevates privileges or bypasses Android permission prompts.

## License
Apache-2.0.
