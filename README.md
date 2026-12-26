# Jovi Agent — Android Bridge

**Jovi Agent + Android Bridge + Termux are one integrated Android agent system.** This repository is the single codebase for the assistant's Android capability layer.

> **Status: experimental.** The Kotlin bridge foundation, Android read-only provider, demo diagnostics screen and local read-only Termux CLI exist. Shizuku SDK binding, real consent UI, transports and real-device validation remain in progress.

## Architecture

- **Jovi Agent:** interprets user intent and plans tasks.
- **Android Bridge Core:** validates typed capability requests, applies policy, obtains consent and records audit events.
- **Providers:** Android platform APIs, Termux:API and Shizuku/rish, each with a separate permission boundary.
- **Transports:** local calls first; authenticated loopback HTTP and MCP are later adapters.

See [the unified system design](docs/JOVI_AGENT_SYSTEM.md).

## Modules and tools

- `:bridge-core`: typed actions, policy, consent and audit contracts.
- `:bridge-android`: read-only device, battery and storage summaries using Android framework APIs.
- `:bridge-shizuku`: Shizuku provider boundary; official SDK lifecycle is not wired yet.
- `:app`: Jovi Agent demo with buttons for device, battery and storage diagnostics.
- `:termux/jovi-agent.sh`: read-only allow-listed device, battery, storage and status commands.
- `:termux/doctor.sh`: environment and rish diagnostics.

## Run local Termux diagnostics

From the repository root in Termux:

```bash
bash termux/jovi-agent.sh status
bash termux/jovi-agent.sh device
bash termux/jovi-agent.sh battery
bash termux/jovi-agent.sh storage
bash termux/doctor.sh
```

Battery status in the CLI requires the Termux:API Android app and the `termux-api` package. The Android provider uses Android framework APIs directly. These scripts do not install packages or change device settings.

## Security principles

1. Typed, allow-listed actions only; never expose arbitrary shell execution to the AI.
2. Unknown actions are denied by default.
3. Sensitive actions require explicit user approval.
4. Provider availability is not authorization.
5. Audit records must not contain secrets or private command output.
6. UI control must use a user-enabled Accessibility service and must not bypass Android security prompts or lock screens.
7. Future local servers must bind to loopback, authenticate requests and prevent replay.

## Build

Requirements: JDK 17, Android SDK Platform 35, Gradle 8.9.

```bash
gradle assembleDebug
gradle test
```

GitHub Actions is configured to run unit tests and assemble the debug APK. The current run is pending; successful CI and real-device validation have not yet been confirmed.

## License

Apache-2.0.
