# AGENTS.md

Welcome to the agentic development guide for AndroidAppLogs. This file serves as the main entry point for AI agents interacting with this codebase.

All detailed documentation is indexed in [AGENTS/INDEX.md](file:///data/data/com.termux/files/home/Projects/AndroidAppLogs/AGENTS/INDEX.md). Touching any module requires updating its corresponding documentation file and updating the index.

---

## Technical Specifications
- **Architecture:** Hexagonal Architecture (Domain layer decoupled from Android, Adapter layers for room db, logcat stream, views).
- **Core Stack:** Kotlin 1.9.23, Gradle 8.5 (Wrapper), AGP 8.2.0, Room DB, XML Layouts.
- **Constraints:** Max 400 lines per file (excluding generated code), 100% English.
- **Environment:** Termux PRoot Ubuntu (aarch64). Native `aapt2` is overridden in `gradle.properties`. JDK 17 is required to bypass a `jlink` platform validation error present when building with JDK 21.
- **Testing:** Local JUnit 5/JUnit 4 + Mockk unit tests for the domain layer (runnable via `./gradlew test`).

---

## Base Behavioral Conventions
*Distilled from forrestchang/andrej-karpathy-skills:*

### 1. Think Before Coding
**Don't assume. Don't hide confusion. Surface tradeoffs.**
- Before implementing, state your assumptions explicitly.
- If multiple interpretations exist, present them.
- If a simpler approach exists, say so.
- If something is unclear, stop and ask.

### 2. Simplicity First
**Minimum code that solves the problem. Nothing speculative.**
- No features beyond what was asked.
- No abstractions for single-use code.
- No speculative configurability.
- If you write 200 lines and it could be 50, rewrite it.

### 3. Surgical Changes
**Touch only what you must. Clean up only your own mess.**
- Match existing style, even if you would write it differently.
- Avoid cascading edits (changing unrelated files).
- Keep changes minimal and focused.

### 4. Goal-Driven Execution
**Step-by-step progress. Verify at each step.**
- Fix compiler/lint errors immediately.
- Write tests first where possible, and verify they pass.
- Verify each step works before proceeding.
