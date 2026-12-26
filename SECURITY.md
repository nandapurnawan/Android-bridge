# Security policy

This project is experimental and must not be used as a privileged remote-control service.

Do not publish exploit details or secrets in public issues. Use GitHub's private security reporting when available.

## Design rules
- Use public Android SDK APIs only.
- No Termux, Termux:API, Shizuku, rish, root requirement or privilege escalation in the active runtime.
- No arbitrary shell endpoint.
- User approval is explicit and action-specific.
- Remote requests are untrusted input and cannot approve themselves.
- Never commit credentials or tokens.
- Do not enable a network listener before authentication, replay protection and threat modelling are complete.
- Fail closed on missing permission, malformed request, provider disconnect or policy error.
- Do not collect private user data unless a narrowly scoped feature, disclosure and Android permission flow are implemented and approved.
