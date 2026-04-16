# FieldForce 360

## 1. Project overview

**FieldForce 360** is an Android application for **enterprise facility maintenance**. It gives field staff a single place to view maintenance **tickets**, validate **on-site check-in** with GPS, review **dashboard metrics**, and open **reference manuals** in an embedded browser. Data is stored **locally** with Room, with **background sync** represented as a WorkManager job that marks tickets as synced after processing.

## 2. Key features

- **Task management (tickets)** — List and open tickets with title, description, location, coordinates, priority, and status; sample tickets are seeded when the local store is empty.
- **GPS-based check-in** — Check-in uses the device location and compares it to the ticket’s coordinates; success requires being within a defined distance threshold.
- **Offline-first storage (Room)** — Tickets are read and written through Room so the app remains usable without a network connection for local operations.
- **Background synchronization (WorkManager)** — After a successful check-in, a one-time worker can process unsynced tickets and mark them synced (simulated delays and logging in the current implementation).
- **Dashboard analytics** — Summary counts (total, completed, in progress) and a simple **status distribution** view (open, in progress, completed, other) derived from ticket data.
- **WebView manuals** — From ticket detail, users can open a **Maintenance manual** screen that loads a fixed sample URL in the system **WebView** (no third-party chart or browser SDKs for that flow).

## 3. Tech stack

- **Kotlin**
- **Jetpack Compose** with **Material 3**
- **Room** (local persistence)
- **WorkManager** (background sync job)
- **StateFlow** and **ViewModel** (reactive UI state)
- **Google Play Services Location** (Fused Location Provider for check-in)
- **Android WebView** (manuals screen)

Additional libraries in use include **Navigation Compose** for routing and **Lifecycle** integrations for Compose and ViewModels.

## 4. Architecture

The app follows an **MVVM-style** layering:

| Layer | Role |
|--------|------|
| **UI (Compose)** | Screens, navigation, and Material 3 components. Observes ViewModel state and sends user actions (navigation, refresh, check-in, open manual). |
| **ViewModel** | Holds UI-related state (e.g. ticket lists, detail, loading). Calls the repository for data and triggers side effects such as enqueueing sync work. |
| **Repository** | Single abstraction over `TicketDao`: maps entities to domain `Ticket` models and exposes suspend APIs for load, status update, and sample seeding. |
| **Room (database)** | `TicketEntity` table, DAO queries/updates, and `AppDatabase` instance used by the repository (and by the sync worker for direct DAO access in the current worker implementation). |
| **Worker** | `TicketSyncWorker` reads unsynced tickets from Room, applies a simple delay-per-ticket loop, and marks tickets synced. |

**UI → ViewModel → Repository → Room** is the main path for reading tickets, updating status from check-in, and UI updates. The **worker** participates in the **sync** path by talking to Room for unsynced rows and status flags.

## 5. App screens

- **Dashboard** — High-level ticket overview: aggregate stats, status distribution, and navigation into the ticket list.
- **Ticket list** — Scrollable list of tickets with loading and empty states; opens **Ticket detail** for a selected id.
- **Ticket detail** — Full ticket fields, **View manual** (WebView), **Check in** (location permission and distance check), device location section, and back navigation.
- **WebView (manuals)** — Full-screen WebView with a back action; loads the configured sample documentation URL.
- **Settings** — Placeholder for preferences and account-related options (copy indicates future expansion).

Bottom navigation switches among **Dashboard**, **Tickets**, and **Settings**; detail and WebView are stack destinations on top of that graph.

## 6. Data flow

Typical flow:

1. **User action** (e.g. open screen, pull refresh on resume, check in) hits a **ViewModel** method.
2. The **ViewModel** calls the **repository** on a coroutine (e.g. `viewModelScope`).
3. The **repository** invokes **Room** (`TicketDao`) suspend functions.
4. Results are mapped to **models** and exposed via **StateFlow** (or one-shot UI updates), so **Compose** recomposes.

Because persistence is **Room-first**, reads and writes succeed **offline** as long as no remote-only dependency is required; the sync worker represents upload/sync completion locally rather than calling a real remote API in the current codebase.

## 7. Synchronization logic

- **`isSynced` flag** — Each ticket carries an `isSynced` boolean on the entity (default **false** for new/sample data). **Status updates** (e.g. after check-in) set **`isSynced` to false** so the row is treated as needing sync again. **`markTicketAsSynced`** sets it to **true** after the worker processes a ticket.
- **WorkManager** — `TicketSyncWorker` loads **unsynced** tickets (`isSynced = 0`), iterates with short delays, logs, and calls **`markTicketAsSynced`** per id. Failures return **retry** from the worker.
- **Network constraint** — The **one-time work request** created after a successful check-in is built with a **connected network** requirement (`NetworkType.CONNECTED`) so the job is not scheduled without connectivity (actual HTTP upload is not implemented in the worker as shipped).

## 8. Location validation

Check-in obtains the **current device location** (via Play Services fused location APIs and a helper that falls back when needed). The app computes the **great-circle distance in meters** between the device position and the ticket’s stored latitude/longitude. If that distance is **within 100 meters**, check-in is treated as successful and the ticket status is updated accordingly; otherwise the user sees a distance failure message. Fine location permission is required for this path.

## 9. Testing

**Unit tests (JVM, JUnit 4)** cover:

- **Distance** — Same point, non-negative distances, and known segments with tolerances.
- **Repository** — Sample insert, counts, status update, and `isSynced` cleared on status change (using an in-memory fake DAO).
- **ViewModel** — `TicketViewModel` refresh behavior, `StateFlow` emissions, empty-database sample seeding (with a test **Main** dispatcher).
- **Analytics** — `computeTicketAnalytics` for empty lists, mixed statuses, and case-insensitive status handling.
- **Sync-oriented behavior** — Defaults for new tickets, status update clearing sync, and `markTicketAsSynced` (fake DAO / repository as appropriate).

**Manual testing** is still appropriate for **navigation** across tabs and stack routes, **UI** polish, **offline** scenarios (airplane mode with local reads/writes), and **real-device GPS** behavior for check-in.

## 10. Setup instructions

1. **Clone** the repository to your machine.
2. **Open** the project in **Android Studio** (a recent version compatible with the project’s Gradle and SDK settings).
3. **Sync Gradle** and install any prompted **SDK** or **build tools** dependencies.
4. **Run** the `app` configuration on an **emulator** or a **physical device** (API level per `minSdk` / `targetSdk` in the module).

Ensure **location** is granted on device when testing check-in, and **network** when testing sync enqueue conditions.

## 11. Future improvements

Possible next steps (not implemented today):

- **Real backend API** for authentication, ticket CRUD, and conflict resolution instead of local-only sync simulation.
- **Push notifications** for new or urgent assignments.
- **Role-based access control** for technicians vs supervisors vs read-only roles.
- Richer **sync** (partial failure handling, backoff policies, and observable sync state in the UI).
