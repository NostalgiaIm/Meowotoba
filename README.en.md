<div align="center">

<h1>Meowkotoba (喵言叶)</h1>

<p><strong>A cross-platform foundation for language learning</strong></p>

<p>
  Built with Kotlin Multiplatform, Compose, Kobweb, and Ktor.
  The project aims to connect mobile and web learning through accounts
  and synchronized personal study data.
</p>

<p>
  <a href="README.md">简体中文</a>
  ·
  <a href="README.en.md">English</a>
</p>

<p>
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Android" src="https://img.shields.io/badge/Android-Compose-3DDC84?logo=android&logoColor=white">
  <img alt="Web" src="https://img.shields.io/badge/Web-Kobweb-4285F4">
  <img alt="Server" src="https://img.shields.io/badge/Server-Ktor-087CFA">
  <img alt="Database" src="https://img.shields.io/badge/Database-PostgreSQL-4169E1?logo=postgresql&logoColor=white">
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/badge/License-Apache%202.0-blue.svg"></a>
</p>

</div>

> Meowkotoba is currently an **engineering skeleton**. This document distinguishes the code that exists today from product capabilities that remain planned. Sign-in, persistent data access, and real cross-platform synchronization are not implemented yet.

## Overview

**Meowkotoba (喵言叶)** is a cross-platform project for personal language learning. Its goal is to let learners use one account across mobile and web clients while keeping study activity, review progress, and statistics in sync.

The long-term direction is language-agnostic and may include vocabulary and flashcard review, lessons or exercises, study analytics, and a GitHub Contributions-style daily activity history. For now, the repository establishes extensible module boundaries; it is not yet a complete learning product.

## Goals and Current Status

| Capability | Status | Notes |
| --- | --- | --- |
| Android app | Entry-point skeleton | A Compose Activity exists; navigation, screens, and platform storage are not connected |
| Web app | Minimal buildable site | Uses Kobweb; the current page only verifies the application entry point |
| Shared models | Initial foundation | Learning events, review state, daily summaries, and sync DTOs are defined |
| Learning domain | Initial foundation | Includes an SRS scheduler and a basic test; the algorithm is an initial, replaceable MVP policy |
| Server | API skeleton | Ktor startup, JWT plugin, health check, and sync routes are present |
| Database | Schema and migration draft | PostgreSQL Compose configuration and initial Flyway SQL exist; the server does not connect to the database yet |
| Accounts and authentication | Not implemented | Register, login, refresh, and logout routes currently return placeholder responses |
| Cross-platform sync | Not implemented | Shared protocol and orchestration boundaries exist, but no persistent outbox or real repositories exist |
| Dashboard and streaks | Planned | Daily summary data is modeled; analytics services and UI are not implemented |

## Architecture

~~~text
┌────────────────────────────────────────────────────────────┐
│                         Clients                              │
│                                                            │
│  Android / Compose                 Web / Kobweb             │
│          └──────────────┬──────────────┘                   │
│                         │                                  │
│  core-data → core-domain → core-model                      │
│       ↑                                                    │
│   core-sync                                                 │
│                         │                                  │
└─────────────────────────┼──────────────────────────────────┘
                          │ HTTPS + JWT (target protocol)
┌─────────────────────────▼──────────────────────────────────┐
│                       Ktor Server                           │
│                  routes → service → repository              │
│                         │                                  │
│                       Exposed                              │
└─────────────────────────┼──────────────────────────────────┘
                          │
┌─────────────────────────▼──────────────────────────────────┐
│                      PostgreSQL                             │
│      users · learning_event · review_state · daily_summary  │
└────────────────────────────────────────────────────────────┘
~~~

The diagram describes the **intended responsibilities and data flow**, not a fully implemented system. The shared modules currently target JVM and JavaScript. The Android Compose app is a separate Android module and is not yet a compilation target of the shared modules.

### Dependency Direction

~~~text
androidApp / webApp
        │
        ├── core-data ──→ core-domain ──→ core-model
        │
        └── core-sync ──→ core-data abstractions

server ─────────────────→ core-model
~~~

- core-model contains data structures shared by clients and the server.
- core-domain contains testable learning rules without UI, HTTP, or database dependencies.
- core-data defines client repository boundaries; local caching and remote API implementations are platform-specific work.
- core-sync orchestrates synchronization through repository abstractions and does not directly handle HTTP or platform databases.
- server shares protocol models only; its routes, services, and persistence implementation evolve independently.

## Repository Layout

~~~text
meowkotoba/
├── shared/
│   ├── core-model/       # DTOs, learning events, review state, sync protocol
│   ├── core-domain/      # SRS scheduling and pure business rules
│   ├── core-data/        # Client repository interfaces
│   └── core-sync/        # Synchronization orchestration
├── androidApp/           # Android Compose application entry point
├── webApp/               # Kobweb + Compose HTML web application
├── server/               # Ktor API and server boundaries
│   └── src/main/resources/
│       ├── application.conf
│       └── db/migration/ # Flyway SQL migrations
├── docker-compose.yml    # Local PostgreSQL service
└── README.md             # Primary documentation in Simplified Chinese
~~~

## Technology Stack

| Layer | Selection | Purpose |
| --- | --- | --- |
| Shared language and domain | Kotlin Multiplatform | Shared DTOs, domain logic, and data interfaces |
| Android | Jetpack Compose | Native Android client UI |
| Web | Kobweb + Compose HTML | Kotlin/Compose-based web client |
| API server | Ktor | HTTP APIs, authentication, and sync endpoints |
| Persistence direction | Exposed + HikariCP | PostgreSQL access and connection pooling; not wired yet |
| Database and migrations | PostgreSQL + Flyway | Accounts, learning events, review state, and daily summaries |
| Serialization | kotlinx.serialization | Cross-platform DTOs and JSON protocol |

## Getting Started

### Requirements

- JDK 21
- Git
- Node.js is managed on demand by the Kotlin Gradle plugin
- Android Studio and Android SDK (only when building the Android app)
- Docker (only when running local PostgreSQL)

The repository includes the Gradle Wrapper: use gradlew.bat on Windows and ./gradlew on macOS/Linux.

### Build and Test

Build the shared modules, web application, and Ktor server:

~~~bash
./gradlew build
~~~

On Windows PowerShell:

~~~powershell
.\gradlew.bat build
~~~

After installing and configuring the Android SDK, opt into the Android module:

~~~bash
./gradlew -PincludeAndroid :androidApp:assembleDebug
~~~

### Run the Web App and Backend

Start the web app in one PowerShell terminal:

~~~powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location E:\Meowotoba
.\gradlew.bat :webApp:kobwebStop
.\gradlew.bat :webApp:kobwebStart
~~~

Open the web app at http://localhost:8081.

Then open another PowerShell terminal and start the backend:

~~~powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location E:\Meowotoba
.\gradlew.bat :server:run
~~~

The backend listens on port 8082 by default.

### Start PostgreSQL

~~~bash
docker compose up -d postgres
~~~

The credentials in the Compose file are for local development only. The server does not yet create a database connection or run Flyway migrations at startup. Do not use these defaults in production.

## Data and Synchronization Direction

The initial server migration defines four core data areas:

- users: account identity and password hash.
- learning_event: append-only learning events, deduplicated by user and client sequence.
- review_state: the current spaced-repetition state of each card.
- daily_learning_summary: per-user, per-day study time, completed cards, XP, and accuracy.

The planned synchronization protocol includes:

| Method | Endpoint | Intended responsibility |
| --- | --- | --- |
| POST | /api/v1/sync/push | Push locally queued events |
| GET | /api/v1/sync/pull?since={version} | Fetch review-state changes after a server version |
| GET | /api/v1/sync/bootstrap | Fetch initial account data after first sign-in |

The intended flow is to commit each client-side change together with a local outbox entry, then push events in order. The server will process events idempotently and update derived state and daily summaries; the client will then pull server changes. Conflict rules, version cursors, offline retries, and authentication details still need implementation and tests.

## Configuration and Security

- JWT and database connection settings can be overridden with environment variables in server/src/main/resources/application.conf.
- The JWT secret and database credentials in the repository are **development placeholders**.
- The example server allows CORS from any origin; production deployments must restrict allowed origins.
- Login routes, password hashing, refresh-token persistence, and revocation are not implemented.
- Before deployment, use dedicated secrets and database credentials supplied through a secrets manager.

## Development Conventions

Code layout and comments follow the project's CODE_STYLE_GUIDE.md: organize files by responsibility, document important dependencies, break complex flows into readable sections, explain design intent, and keep pure domain logic independently testable where practical.

When adding modules or cross-layer calls, update this README's module boundaries and status notes. Do not describe planned capabilities as shipped features.

## Suggested Implementation Order

1. Connect server configuration, the PostgreSQL connection pool, and Flyway startup migrations.
2. Implement the user repository, secure password handling, and the authentication lifecycle.
3. Implement transactional learning-event writes, idempotent sync processing, and daily-summary updates.
4. Add platform storage, Ktor Client, and an outbox for Android and web.
5. Build learning cards and exercises, review flows, analytics, and daily activity screens.
6. Add API integration, conflict-resolution, and offline-recovery tests before expanding Android targets.

## License

This project is licensed under the [Apache License 2.0](LICENSE).

You may use, reproduce, modify, and distribute the project in accordance with the license terms. When distributing modified files, retain the copyright, license, and attribution notices required by the license.
