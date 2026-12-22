# Security policy

This project is experimental and must not be used as a privileged remote-control service.

Do not publish exploit details or secrets in public issues. Use GitHub's private security reporting when available.

Design rules:
- No root requirement or privilege escalation.
- No arbitrary shell endpoint.
- User approval is explicit and action-specific.
- Remote requests are untrusted input.
- Never commit credentials or tokens.
- Network listeners bind to loopback by default.
- Fail closed on missing permission, provider disconnect, malformed request or policy error.
