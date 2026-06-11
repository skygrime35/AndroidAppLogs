# Architecture Design

This application implements **Hexagonal Architecture** conventions:

## 1. Domain Layer (`com.androidapplogs.domain`)
- **Entities:**
  - `LogEntry`: Plain data object representing a single log record.
  - `AppInfo`: Holds dynamic stats per application package.
- **Repository Interface:**
  - `LogRepository`: Contract for log insertion, retrieval, and settings storage.
- **Use Cases:**
  - `GetAppsUseCase`, `GetLogsForAppUseCase`, `PurgeOldLogsUseCase`, `SettingsUseCase`.
- *Constraints:* No Android dependencies. Highly testable.

## 2. Infrastructure Layer (`com.androidapplogs.data`)
- **Room SQLite Adapter:**
  - `LogEntryEntity` and `LogDao` handle DB serialization.
  - `RoomLogRepository` implements `LogRepository` using Room and `SharedPreferences`.
- **Log Harvesting Adapters:**
  - `LogcatReader`: Execs system logcat, parses lines.
  - `MockLogGenerator`: Yields fake logs for sandboxed environments.
  - `LogCollectorService`: Standard Android background Service hosting the loop.

## 3. Presentation Layer (`com.androidapplogs.presentation`)
- ViewModels and Activities. Styled with modern dark theme slate palettes.
