# Jovi Agent — unified Android system

This repository is the single implementation of **Jovi Agent + Android Bridge + Termux capabilities**.
They are layers of one system, not separate projects.

## System layers

- **Jovi Agent** — intent understanding, planning and user-facing assistant.
- **Android Bridge Core** — typed requests, authorization, consent and audit.
- **Providers** — Termux:API, Shizuku/rish and Android platform APIs. Each provider has its own permission boundary.
- **Transports** — local in-process calls first; authenticated loopback HTTP/MCP can be added later.

## Current implementation baseline

- Kotlin bridge core and demo Android host already exist.
- Shizuku provider boundary exists; official SDK lifecycle is not yet wired.
- `termux/jovi-agent.sh` is a local, read-only allow-listed CLI for status, device info, battery and storage.
- The ChatGPT Termux connector is a separate integration surface. Its current `info_hp` action has returned an internal error; this repository cannot repair that hosted connector's backend source. It can provide a reliable local Termux capability layer for Jovi Agent.

## Security model

1. Never expose an unrestricted shell to an AI model.
2. Every capability is a typed action, not a command string.
3. Unknown actions fail closed.
4. Read-only diagnostics are the first milestone.
5. App launches, taps, text entry, file writes and settings changes require explicit user approval and an auditable action.
6. Screen/mouse-like control must use a user-enabled Android Accessibility service with a visible enable/disable state. It must not bypass lock screens, permission dialogs or other platform security boundaries.
7. Bind any future local server to loopback only; authenticate requests and reject replayed request IDs.

## Run on the Android device

From the repository root in Termux:

```bash
bash termux/jovi-agent.sh status
bash termux/jovi-agent.sh device
bash termux/jovi-agent.sh battery
bash termux/jovi-agent.sh storage
```

Battery requires the Termux:API app and the `termux-api` package. The script does not install packages or change settings.

## Build order

1. Stabilize read-only Termux:API diagnostics.
2. Implement a typed Kotlin Termux provider in Android Bridge Core.
3. Add user-consent UI and persistent audit records.
4. Implement Shizuku provider lifecycle.
5. Add constrained Accessibility actions for user-approved UI interaction.
6. Add authenticated local transport and MCP adapter.
7. Run Gradle, unit, instrumentation and real-device tests before release.
