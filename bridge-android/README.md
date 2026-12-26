# Android platform provider

This module implements a narrow, read-only Android-native provider for Jovi Agent / Android Bridge.

Supported actions:
- `READ_DEVICE_INFO`
- `READ_STORAGE_SUMMARY`
- `READ_BATTERY_STATUS`

It uses Android framework APIs directly. It does not require Termux:API, Shizuku, shell access, or special permissions for these read-only summaries.

Unsupported actions return a rejection. No arbitrary command execution is available.
