# Termux Connector (Android Bridge V3)

This directory contains safe, local diagnostics for connecting a Termux environment to Android Bridge V3.

## Current scope

- Checks whether Termux, Python, Git, and the `rish` command are available.
- Checks whether `rish` can reach Shizuku and reports the effective Android shell identity.
- Reads Android release and device model through read-only Android properties.
- Does not install packages, change settings, enumerate private data, or run arbitrary commands.

## Run

From the repository root in Termux:

```bash
bash termux/doctor.sh
```

Or download/clone the repository first, then run the same command.

## Important access boundary

The ChatGPT Termux connector currently exposes device information only; it does not expose a Termux shell or filesystem API. Therefore an assistant cannot directly run this script on the phone through that connector. The user must run it in Termux and share the output.

## Planned next integration

1. Verify this diagnostic output on the actual device.
2. Add a narrowly scoped Termux provider to the Android Bridge app.
3. Add a loopback-only authenticated HTTP transport.
4. Add typed, allow-listed actions with explicit user approval and audit events.
5. Add MCP as a separate adapter.

Never expose an unrestricted shell endpoint to an AI agent. Do not bind a local bridge to all network interfaces by default.
