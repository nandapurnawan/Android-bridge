# Jovi Agent — Android Bridge

A local-first personal assistant foundation for Android 14+ that is being developed on top of a security-first Android capability bridge.

> **Status: experimental foundation.** The first native Jovi UI is now present on `feature/jovi-first-ui`. AI connectivity, camera access, notifications, Shizuku execution, Termux/rish integration, HTTP/MCP transports, and device validation are not yet implemented.

## Current app experience

The Android demo app now opens as **Jovi Agent** and includes five tabs:
- **Beranda:** greeting, assistant entry point, local task list, water tracker, and device-feature placeholders.
- **Asisten:** local conversation demo; messages are stored in app-private preferences. It does not call an AI service yet.
- **Vision:** clearly marked placeholders for camera and browser-page reading; no camera permission is requested.
- **Security:** local-first privacy status and a basic activity summary.
- **Setelan:** dark theme status, local storage information, AI connection status, and local chat-history deletion.

The task list, water total, and demo chat history are stored locally with Android app preferences. Clearing app data removes them.

## Architecture

- `:app`: native Android host and Jovi user interface.
- `:bridge-core`: typed actions, policy, consent and audit contracts.
- `:bridge-shizuku`: provider boundary; official SDK binding is a later milestone.

## Security principles

1. Typed actions only; arbitrary shell text is never a bridge action.
2. Unknown actions are denied.
3. Sensitive actions require explicit user confirmation.
4. Provider availability is not authorization.
5. Audit events must not contain secrets or private command payloads.
6. Missing permission or provider failure must fail closed.

## Build

Requirements: JDK 17, Android SDK Platform 35, and Gradle 8.9.

```bash
gradle assembleDebug
gradle test
```

The build has not yet been run or verified on a device. Android API 34+ is the target, not a guarantee of identical OEM behavior.

## Roadmap

- [x] Standalone repository and module boundaries.
- [x] Typed action policy, consent and audit contracts.
- [x] Initial Jovi native UI and local demo storage.
- [ ] Automated build/test workflow and first verified APK.
- [ ] Official Shizuku SDK binding and permission lifecycle.
- [ ] Termux/rish provider with allow-listed typed operations.
- [ ] MCP and authenticated loopback HTTP transports.
- [ ] Persistent audit log, consent UI and capability dashboard.
- [ ] Security review and versioned release.

## License

Apache-2.0.
