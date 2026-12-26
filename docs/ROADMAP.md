# Delivery roadmap — Native Android Agent

## Milestone 1 — Native foundation
- [x] Keep the typed action, policy, consent and audit contracts.
- [x] Remove Shizuku from the active Gradle build.
- [x] Remove Termux/rish from the active runtime architecture.
- [x] Add a native read-only provider for device and storage summaries.
- [ ] Build the APK with Android SDK 35 and JDK 17.
- [ ] Verify on a physical Android 14+ device.

## Milestone 2 — Security and consent
- [ ] Add a visible, action-specific consent screen.
- [ ] Add request expiry, cancellation and duplicate-request protection.
- [ ] Add persistent audit storage with retention controls.
- [ ] Add tests for deny, consent, cancellation and provider failures.

## Milestone 3 — Native capability expansion
- [ ] Add battery status using public Android APIs.
- [ ] Add network connectivity summary without collecting traffic contents.
- [ ] Add user-selected document access through the Storage Access Framework.
- [ ] Add app launch and app-details navigation using supported intents.
- [ ] Review each capability's Android permission and Play policy requirements.

## Milestone 4 — Agent transport
- [ ] Define a narrow MCP adapter and typed request schema.
- [ ] Add authenticated transport only after threat modelling.
- [ ] Keep remote requests unable to approve themselves.
- [ ] Add replay protection, rate limits and loopback-first networking.

## Milestone 5 — Release readiness
- [ ] Add CI, static analysis and dependency review.
- [ ] Add automated unit and instrumentation tests.
- [ ] Verify behavior on Android 14, 15 and 16 devices.
- [ ] Complete a security review, signed APK build and release documentation.

## Non-goals
- No Termux or Termux:API runtime dependency.
- No Shizuku, rish, root, privilege escalation or arbitrary shell endpoint.
- No silent access to private files, messages, contacts or location.
