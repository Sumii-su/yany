# ADR-0008: Keep the native Android stack and use Apache-2.0

## Status

Accepted

Date: 2026-12-01

## Context

The project is a local-first Android application with a single developer and a
small Android client team. The current Kotlin, Compose, Hilt, Room, SQLCipher,
OkHttp, and Flow implementation already passes a substantial test suite.

RikkaHub and Chatbox are useful product references, but RikkaHub is AGPL-3.0 and
Chatbox is GPL-3.0. Direct code reuse would impose strong copyleft obligations on
言语 and any future hosted service.

## Decision

Keep the existing native stack:

- Kotlin and JVM 17;
- Jetpack Compose and Material 3;
- Hilt;
- Coroutines and Flow;
- Room with SQLCipher;
- Android Keystore for secrets;
- OkHttp and SSE;
- kotlinx.serialization;
- Coil for local image display;
- WorkManager for background maintenance and AlarmManager for explicit reminders.

The app remains a modular monolith. Package boundaries are enforced first; Gradle
modules are extracted only when they reduce real coupling or test cost.

Use Apache-2.0 for the client repository. Hosted services, trademarks, and
service-specific materials may remain separate. Do not copy AGPL/GPL source
unless the project deliberately adopts a compatible license.

## Consequences

### Positive

- Existing tested behavior and tooling are retained.
- The app stays native, small, and Android-specific.
- Apache-2.0 permits broad community use and later proprietary hosting.
- Local data remains under the user’s control.

### Negative

- A permissive license allows closed forks.
- The project remains responsible for Android permissions, recovery, and update
  quality.
- Custom agent and memory code must be maintained instead of delegated to a
  general framework.

### Neutral

- Koog, Navigation 3, DataStore migration, and deeper modularization remain
  future options if concrete requirements justify them.

## References

- [RikkaHub](https://github.com/rikkahub/rikkahub)
- [Chatbox](https://github.com/chatboxai/chatbox)
- [Now in Android](https://github.com/android/nowinandroid)
- [Google AI Edge Gallery](https://github.com/google-ai-edge/gallery)
- [Koog](https://github.com/JetBrains/koog)
- [LangChain4j](https://github.com/langchain4j/langchain4j)
