# Architecture

## Product direction

The active runtime is a standalone Android application using public Android SDK APIs. It does not require Termux, Termux:API, Shizuku, rish, or root.

## Trust boundaries
- **Host app:** requests a capability. A requester label is not proof of authorization.
- **Bridge core:** validates typed requests, applies policy, obtains consent and emits audit events.
- **Native Android provider:** performs narrowly scoped operations using Android SDK APIs.
- **Transport:** a future MCP or authenticated local transport may carry requests, but never grants permissions.

## Request lifecycle
```text
Host -> Transport -> BridgeRequest
                    -> SecurityPolicy
                    -> ConsentProvider (when required)
                    -> Native Android Executor
                    -> Sanitized Result + Audit Event
```

## Initial native capabilities
- Read device manufacturer, model, Android release and SDK level.
- Read aggregate internal-storage capacity through StorageStats filesystem metadata.

The initial provider does not enumerate private files, read messages, access contacts, capture media, or change device settings.

## Required invariants
- Deny unknown actions.
- Never accept arbitrary shell text as a bridge action.
- Android runtime permission and app-op requirements remain authoritative.
- Remote transport may not silently approve a request.
- Do not log secrets, tokens, private paths, or returned private data.
- Provider failure must not trigger a more privileged fallback.
- Keep network listeners disabled until authentication, replay protection and explicit consent are implemented.

## Legacy code
The old Shizuku provider and Termux diagnostics are retained temporarily for reference, but are excluded from the active Gradle build and runtime. They are not supported execution paths for this product direction.
