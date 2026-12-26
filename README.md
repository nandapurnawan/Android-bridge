# Android Bridge V3 — Native Android Agent

A standalone Android application foundation for an AI-assisted device agent, built on public Android SDK APIs.

> **Status: experimental foundation.** A first read-only native provider is implemented, but APK build and physical-device validation are still outstanding.

## Product direction
- Android 14+ baseline (API 34+).
- Native Android app; no Termux, Termux:API, Shizuku, rish or root dependency.
- Typed capabilities only; no arbitrary shell execution.
- Explicit, action-specific user approval for sensitive operations.
- Audit events and fail-closed behavior.
- MCP is a future transport adapter, not a permission bypass.

## Modules
- `:bridge-core`: typed actions, security policy, consent and audit contracts.
- `:app`: Android host and initial native provider.

Legacy Shizuku and Termux diagnostic sources remain in the repository temporarily for reference, but are excluded from the active Gradle build and runtime.

## Implemented native capabilities
- Read device manufacturer, model, Android release and SDK level.
- Read aggregate internal-storage capacity and available space.

These are read-only summaries. The app does not browse private files or change device settings.

## Security
1. Typed actions only; arbitrary shell text is never a bridge action.
2. Unknown actions are denied.
3. Sensitive actions require explicit user confirmation.
4. Android permission prompts and app-op restrictions remain authoritative.
5. Audit events must not contain secrets or private command payloads.
6. Missing permission or provider failure must fail closed.
7. No remote listener is enabled by default.

## Build
Requirements: JDK 17 and Android SDK Platform 35.
```bash
gradle assembleDebug
gradle test
```

Build and device validation have not yet been performed in this change.

## Roadmap
See [docs/ROADMAP.md](docs/ROADMAP.md).

## License
Apache-2.0.
