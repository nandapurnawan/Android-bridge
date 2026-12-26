# Android Bridge V3 — Native Agent

A modular Android-native foundation for an AI-assisted device agent with explicit user authorization.

> **Status: experimental.** Accessibility gesture primitives and a basic local session screen are present on the feature branch. MCP transport, remote agent connectivity, persistent audit storage, full consent wiring, APK build verification and real-device testing are not complete.

## Product direction
- Android 14+ baseline (API 34+).
- Kotlin and Android SDK native APIs.
- No runtime dependency on Termux, Termux:API, Shizuku or rish.
- Optional AccessibilityService for bounded mouse-like gestures.
- Typed actions, explicit consent, audit events and post-action verification.
- MCP and authenticated local transport are future adapters.

## Modules
- `:bridge-core`: typed actions, security policy, consent and audit contracts.
- `:app`: Android host, optional accessibility provider and session controls.
- `:bridge-shizuku`: retained historical provider abstraction; not included as an app runtime dependency.

## Agent Control
The optional AccessibilityService provides a visible cursor overlay and bounded tap, swipe and Back primitives. The device owner must enable it manually in Android Accessibility settings and start a control session in the app. The service does not read screen text, enter text or capture the screen.

The current branch contains provider primitives and a local start/stop screen. It is not yet connected to an AI transport or BridgeCoordinator, and must not be treated as a complete remote-control system.

## Security boundaries
1. Typed actions only; arbitrary shell text is never a bridge action.
2. Unknown actions are denied.
3. UI control actions require action-specific user confirmation in the final integration.
4. Accessibility permission is not blanket consent.
5. No hidden screen capture, credential entry, payment automation or destructive actions.
6. Missing permission, inactive session or provider failure must fail closed.
7. Audit events must not contain secrets, screen contents or private payloads.

## Build
Requirements: JDK 17, Android SDK Platform 35 and Gradle 8.9 installed.
```bash
./gradlew assembleDebug
./gradlew test
```

## Roadmap
See [docs/ROADMAP.md](docs/ROADMAP.md).

Android API 34+ is the target, not a guarantee of identical OEM behavior. Accessibility behavior must be tested on real devices before release.

## License
Apache-2.0.
