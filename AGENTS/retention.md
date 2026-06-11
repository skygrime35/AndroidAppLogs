# Log Retention & Configuration

This page details log storage limits and configurations.

## 1. History Purging
- **Default:** 30 days.
- **Rule:** Calculated as:
  `cutoff = currentTime - (retentionDays * 24 * 60 * 60 * 1000)`
- **Execution:** Runs in the background of `LogCollectorService` every 12 hours.

## 2. Configuration Settings
- **SharedPreferences:**
  - `retention_days` (Int): Days to keep logs (default 30).
  - `mock_mode` (Boolean): Enable mock generators (default true).
- **Mock Mode:**
  - Generates logs for 6 common packages (WhatsApp, Chrome, YouTube, etc.).
  - Useful for debugging inside sandboxed environments like Termux PRoot.
