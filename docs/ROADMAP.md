# Delivery roadmap

## Product direction — Native Android Agent
The app is moving to Android-native APIs. Termux, Termux:API, Shizuku and rish are not runtime dependencies for the target architecture. Existing diagnostic files are historical/development notes and will be retired after migration.

## Milestone 1 — Native foundation
- [x] Module boundaries and Android API baseline.
- [x] Typed action model and conservative authorization policy.
- [x] Consent and audit interfaces.
- [x] Demo host.
- [ ] Build and run on a real Android 14+ device.
- [ ] Add unit tests and CI.

## Milestone 2 — Agent Control (mouse-like accessibility)
- [x] Add an opt-in AccessibilityService declaration.
- [x] Add bounded tap, swipe and Back gesture primitives.
- [x] Add a visible cursor overlay during an explicitly started session.
- [ ] Add a user-facing start/stop screen and persistent session notification.
- [ ] Wire each gesture through BridgeCoordinator consent and audit.
- [ ] Verify gesture completion and report failures.
- [ ] Add tests for bounds, duration limits, inactive sessions and denied actions.
- [ ] Test manually on Android 14+ and Android 16.

## Milestone 3 — Native device capabilities
- [ ] Device information and battery status.
- [ ] User-approved app navigation and app inventory.
- [ ] Scoped file access using Android Storage Access Framework.
- [ ] Explicit consent and verification for every state-changing action.

## Milestone 4 — AI transport
- [ ] MCP adapter with typed actions only.
- [ ] Authenticated local transport, loopback-only by default.
- [ ] Request expiry, replay protection and session revocation.
- [ ] Transport tests independent from Android providers.

## Milestone 5 — Release
- [ ] Persistent audit log with privacy-conscious retention controls.
- [ ] Capability dashboard and consent UI.
- [ ] CI, static analysis, dependency review, APK build and device validation.
- [ ] Accessibility disclosure and security review before signed release.

## Safety boundaries
- No arbitrary shell, hidden screen capture, credential entry, payment automation, or destructive actions.
- Accessibility access is optional and must be enabled by the device owner in Android Settings.
- Agent Control is inactive by default and stops when the app session ends or the service is interrupted.
- Never claim a gesture succeeded until the Android service reports completion.
