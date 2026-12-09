# 2.1.0 — Authentication and separate pages

- Added first-run dispatcher account creation, salted PBKDF2 passwords and process-local login throttling.
- Added session-bound application operations, logout revocation and stale-session/export rejection.
- Replaced the monolithic dashboard with Overview, Booking, Matching Lab, Trips, Wallet and Fleet page classes.
- Linked booking requests, policy choices, trip selection and shared data refresh across pages.
- Added a schema-1-to-2 migration preserving prior trip and wallet data.
- Cleared stale fare/ranking previews and used typed table values for sorting.
- Expanded tests from 67 to 88, including authentication, migration and the new Swing flow.
- Updated run instructions and future feature priorities; kept v2.0 academic documents under docs/archive-v2.0.

# 2.0.0 — Dispatch Lab

The original demo was refactored into an application with immutable values, injectable ranking policies,
fare decorators, an explicit state-transition contract and transaction-scoped repository ports.

- Added SQLite persistence, unique active-trip constraints, exact-money wallet ledger and trip events.
- Made completion atomic and rejected repeated settlement and illegal lifecycle transitions.
- Added cancellation before pickup, driver reservation/release, customer/driver registration and top-ups.
- Added operator-entered route distance, two visible matching policies, fare breakdown and history search/filter.
- Added CSV exports, demo receipts, deterministic matching evaluation and responsive Swing workers.
- Added offline run/build artifacts and pinned Maven configuration.
- Expanded verification to 67 executed test cases, including two-connection races, rollback and Swing button flow.
- Added a compiler-AST check for the Java syntax restriction and a source dependency-boundary check.
- Removed machine-specific IntelliJ workspace metadata and generated class folders from delivery.

The original ZIP was not modified. This is a substantial refactor preserving its domain, fare policy and three-pattern intent;
it is not a drop-in API-compatible patch to the old package names.
