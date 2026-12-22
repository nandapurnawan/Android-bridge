# Architecture

## Trust boundaries
- **Host app:** requests a capability. A requester label is not proof of authorization.
- **Bridge core:** validates typed requests, applies policy, obtains consent and emits audit events.
- **Provider:** performs a narrowly scoped operation only after authorization.
- **Transport:** MCP or HTTP carries requests but never grants permissions.

## Request lifecycle
```text
Host -> Transport -> BridgeRequest
                    -> SecurityPolicy
                    -> ConsentProvider (when required)
                    -> Provider Executor
                    -> Sanitized Result + Audit Event
```

## Required invariants
- Deny unknown actions.
- Never accept arbitrary shell text as a bridge action.
- Shizuku availability is not user consent.
- Remote transport may not silently approve a request.
- Do not log secrets, tokens, private paths, or returned private data.
- Provider failure must not trigger a more privileged fallback.

Shizuku and Termux/rish are independent providers. Fallback is permitted only when another provider supports the same typed action and its permission requirements are met.
