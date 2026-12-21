# Use Firebase as the backend

- Status: accepted
- Date: 2026-08-23
- Project: LeoBank (Android, Jetpack Compose, MVVM + Clean Architecture)

## Context

LeoBank is an educational mobile banking app. It needs user sign-in (phone number and Google account) and storage for cards, balances and transactions. Balances and transactions must update on screen in real time, and money transfers must change the balance correctly (no negative balance, no payments from a blocked card). I am building the project alone with limited time, so there are not enough resources to write and operate a separate server.

## Considered Options

1. **Firebase (Authentication + Cloud Firestore).** No server to write; real-time updates and Google sign-in work out of the box. Downside: dependency on Firebase, and business logic stays in the app.
2. **Own backend (Spring Boot/Ktor + PostgreSQL).** Full control and business logic on the server. Downside: a lot of work for the server, hosting, security and real-time updates, and I have little experience in this area.
3. **Supabase (Postgres + Auth).** SQL and ready-made authentication. Downside: setting up Google sign-in on Android and real-time updates takes more work, and I have no experience with it.
4. **Local storage only (Room/DataStore).** Very simple. Downside: no real sign-in and no multi-device support, so it does not fit a banking scenario.

## Decision Outcome

Chosen option: **Firebase Authentication + Cloud Firestore**, because:

- It gives quick results without writing a server, which is the best fit for a single developer on a short timeline.
- `addSnapshotListener` keeps card balances and transactions updated in real time.
- `runTransaction` makes balance changes atomic (the blocked-card and sufficient-funds checks are inside the transaction).
- It works directly with Google sign-in, and Firestore's local cache helps when the network is weak.

Firebase is used mainly in the `data` layer (repository implementations); the `domain` layer does not depend on it.

## Consequences

**Good:**

- No separate server or hosting to maintain.
- Real-time updates and atomic balance changes are available out of the box.
- Thanks to the repository interfaces, the backend can be replaced later.

**Bad:**

- Dependency on Firebase; moving to another backend means rewriting the `data` layer.
- Business logic runs in the app. In a real bank this must live on the server. Firestore security rules are not stored in the repository.
- When the phone lookup finds nothing, it reads the whole `users` collection, which will become expensive and slow as the number of users grows.
- `ProfileViewModel` uses `FirebaseAuth` directly, which partially breaks the layer separation.
