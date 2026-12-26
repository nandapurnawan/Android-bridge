# Jovi Agent Accessibility Controller

Accessibility is an optional Android capability, not an always-on background feature.

## User control
- The service is declared with Android's `BIND_ACCESSIBILITY_SERVICE` permission.
- Android does not enable it automatically. The device owner must enable it in Settings > Accessibility.
- The app must show whether the service is connected and provide a shortcut to system settings.
- The user can disable the service at any time from Android settings.

## Current bounded actions
The service accepts typed bridge actions only:
- Click a uniquely matching view by resource ID.
- Scroll a uniquely matching scrollable view forward or backward.
- Enter up to 500 characters into an enabled, editable, non-password field.

Every action must pass through `BridgeCoordinator`; the security policy requires explicit user confirmation. The demo's current consent provider rejects confirmation-required actions, so UI actions remain fail-closed until a proper confirmation screen is implemented.

## Explicit exclusions
- No arbitrary shell or JavaScript execution.
- No global coordinate tapping or gesture injection.
- No lock-screen interaction.
- No Android permission-dialog interaction or bypass.
- No password-field text entry.
- No action if a target ID matches zero or multiple views.

## Integration status
This is the service and typed-action foundation. A visible consent UI, active-window target picker, instrumentation tests, and real-device verification remain required before calling UI control production-ready.
