# Use Firebase as the backend

- Status: accepted
- Date: 2026-08-23
- Project: LeoBank (Android, Jetpack Compose, MVVM + Clean Architecture)

## Context

LeoBank is an educational mobile banking app. It needs user sign-in (phone
number and Google account) and storage for cards, balances, and transactions.
Balances and transactions must update on screen in real time, and money
transfers must change balances correctly (no negative balance, no payments
from a blocked card). The project is built by a single developer with limited
time.

## Considered Options

1. **Firebase (Authentication + Cloud Firestore).** Ready-made auth (phone
   and Google), real-time updates, and atomic transaction support out of the
   box. Downside: vendor lock-in (dependency on Firebase), and sensitive
   business logic is not centralized on a custom server.
2. **Own backend (Spring Boot/Ktor + PostgreSQL).** Full control, server-side
   business logic, SQL, and direct management over schema, migrations, and
   backups. Downside: high operational overhead for hosting, security, API
   design, migrations, backups, and background jobs.
3. **Supabase (Postgres + Auth).** SQL database, ready-made authentication,
   and real-time capabilities. Downside: additional configuration overhead
   for Google sign-in and real-time flows on Android, plus ecosystem
   dependency.
4. **Local storage only (Room/DataStore).** Low latency and simple offline
   storage. Downside: no centralized authentication, no multi-device sync,
   and no shared data model suitable for a banking scenario.

## Decision Outcome

Chosen option: **Firebase Authentication + Cloud Firestore**, because:

- It delivers fast results without building a custom server or managing
  infrastructure.
- Phone and Google sign-in, real-time synchronization, and atomic update
  mechanisms are available out of the box.
- It allows a single developer on a tight timeline to focus on core product
  features rather than backend operations.

## Consequences

**Good:**

- No separate server, hosting, or operational maintenance required.
- Fast start with ready-made authentication and real-time synchronization.
- Enables steady progress with limited time and solo developer resources.

**Bad:**

- Vendor lock-in to the Firebase ecosystem; migrating later will require
  significant effort.
- Risk of keeping sensitive and complex business logic on the client rather
  than on a centralized server.
- Security rules and platform constraints offer less flexibility than a
  custom backend.