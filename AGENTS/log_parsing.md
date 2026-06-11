# Log Sourcing and Parsing

This application reads Android logs dynamically.

## 1. Threadtime Parsing Format
We stream logs via:
`logcat -v threadtime`

The format parsed is:
`06-11 07:08:02.123  1234  5678 D ActivityManager: message content`

Parsed fields:
- Date: `06-11` (Current year appended automatically)
- Time: `07:08:02.123`
- PID: `1234`
- Level: `D` (Debug)
- Tag: `ActivityManager`
- Message: `message content`

## 2. PID-to-Package Mapping
Since logs don't directly mention package names, we map PID to package:
- Query `ActivityManager.getRunningAppProcesses()` periodically (every 10s).
- Cache `proc.pid` -> `packageName` & `applicationLabel` maps.
- Match incoming PIDs to these cached package info items to identify the producing app.
