# Delivery roadmap

## Milestone 1 — Foundation
- [x] Module boundaries and Android API baseline.
- [x] Typed action model and deny-by-default authorization.
- [x] Consent and audit interfaces.
- [x] Demo host.

## Milestone 2 — Shizuku
- [ ] Verify official SDK coordinates.
- [ ] Implement binder/service lifecycle and runtime permission request.
- [ ] Add read-only diagnostics first.
- [ ] Instrumentation tests on a real Android 14+ device.

## Milestone 3 — Termux / rish
- [ ] Detect installation and setup state.
- [ ] Treat rish as a separately configured provider.
- [ ] Allow-list typed operations; reject arbitrary remote shell input.

## Milestone 4 — Transports
- [ ] MCP adapter.
- [ ] Local HTTP adapter: loopback-only default, authentication, request IDs and replay protection.
- [ ] Transport tests independent from provider tests.

## Milestone 5 — Release
- [ ] Persistent audit log with retention controls.
- [ ] Consent UI and capability dashboard.
- [ ] CI, static analysis, dependency review, APK build and device validation.
- [ ] Security review before signed release.
