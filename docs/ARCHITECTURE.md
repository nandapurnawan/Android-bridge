# Architecture

## Product direction
Android Bridge is becoming a native Android agent. Runtime execution uses Android SDK APIs; Termux, Termux:API, Shizuku and rish are not required.

## Trust boundaries
- **Host app:** requests a capability. A requester label is not proof of authorization.
- **Bridge core:** validates typed requests, applies policy, obtains explicit consent and emits audit events.
- **Accessibility provider:** performs bounded UI gestures only while the device owner has enabled the service and an in-app control session is active.
- **Transport:** MCP or local HTTP carries requests but never grants permissions or starts a session.

## Request lifecycle
```text
Host -> Transport -> Typed BridgeRequest
                    -> SecurityPolicy
                    -> ConsentProvider (when required)
                    -> Native Provider
                    -> Verification
                    -> Sanitized Result + Audit Event
```

## Agent Control
The optional AccessibilityService supports a limited mouse-like control surface: visible cursor, tap, swipe and Back. It is inactive until the service is enabled in Android Settings and the user explicitly starts a session in the app. Every remote-originated gesture must pass the typed policy and an action-specific confirmation. Gesture coordinates and durations are validated against current display bounds.

The initial service implementation is a provider primitive, not a complete remote-control product. The app still needs a start/stop UI, session notification, BridgeCoordinator wiring, persistent audit storage, MCP transport and device testing.

## Required invariants
- Deny unknown actions.
- Never accept arbitrary shell text as a bridge action.
- Accessibility permission is not consent for an individual action.
- Remote transport may not silently approve a request or start a session.
- Do not log secrets, tokens, private paths, screen text or returned private data.
- Provider failure must not trigger a more privileged fallback.
- Stop gestures when the service is interrupted or the user ends the session.
