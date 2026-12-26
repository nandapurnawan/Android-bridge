# Jovi Agent — delivery roadmap

Jovi Agent, Android Bridge and Termux are layers of one system.

## Milestone 1 — Foundation
- [x] Android module boundaries and API baseline.
- [x] Typed action model and deny-by-default authorization.
- [x] Consent and audit interfaces.
- [x] Demo host.
- [x] Initial read-only Termux CLI for status, device info, battery and storage.
- [x] Unified system architecture and security boundaries documented.
- [x] Android-native read-only provider for device, battery and storage summaries.
- [x] Demo screen wired to the three read-only diagnostics through BridgeCoordinator.

## Milestone 2 — Provider integration
- [x] Add typed actions for battery, device and storage summaries.
- [x] Register Android provider module in the app build.
- [x] Add security-policy unit tests and configure GitHub Actions build/test workflow.
- [ ] Confirm CI passes on the latest commit.
- [ ] Add provider instrumentation tests and verify on the target phone.
- [ ] Verify Termux:API commands on the target Termux installation.

## Milestone 3 — Shizuku
- [ ] Verify official SDK coordinates.
- [ ] Implement binder/service lifecycle and runtime permission request.
- [ ] Add read-only diagnostics first.
- [ ] Instrumentation tests on a real Android 14+ device.

## Milestone 4 — Agent interaction and control
- [x] Add user-enabled Accessibility service declaration and bounded typed actions.
- [x] Require confirmation in the core policy for every Accessibility action.
- [x] Restrict text entry to enabled, editable, non-password fields (500 characters maximum).
- [x] Reject ambiguous view targets; require exactly one matching resource ID.
- [x] Add a one-time confirmation dialog for typed Accessibility actions.\n- [ ] Add an active-window target picker.
- [ ] Wire Accessibility executor into the app coordinator and audit UI actions.
- [x] Show Accessibility connection status and shortcut to Android settings.
- [ ] Never bypass lock screens, Android permission dialogs or app security controls.

## Milestone 5 — Transports
- [ ] Authenticated loopback-only HTTP adapter with request IDs and replay protection.
- [ ] MCP adapter over the same typed capability interface.
- [ ] Transport tests independent from provider tests.

## Milestone 6 — Release
- [ ] CI, static analysis, dependency review and automated tests.
- [ ] APK build and real-device validation.
- [ ] Security review before signed release.
