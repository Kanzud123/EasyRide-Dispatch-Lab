# Architecture 2.1

## Page structure

`EasyRideWindow` owns authentication/workspace navigation. `AuthPanel` owns the setup and sign-in forms.
After successful authentication, a new `WorkspacePanel` displays a sidebar and a CardLayout containing:

- OverviewPage
- BookingPage
- MatchingPage
- TripsPage
- WalletPage
- FleetPage

Only one page is visible at a time. AppPage shares visual/control behavior; PageContext exposes navigation and asynchronous operations.
Pages depend on DispatchOperations rather than the raw RideService. Each workspace receives a wrapper bound to its own SessionHandle.
The UI never supplies SQL or mutates domain objects directly.

## Authentication boundary

`AuthService` uses `OperatorRepository` through `UnitOfWork`, `PasswordHasher` and `Clock`.
`Pbkdf2PasswordHasher` stores PBKDF2-HMAC-SHA256 verifiers with random 16-byte salts, 600,000 iterations and 256-bit output.
`LoginThrottle` delays further attempts for 30 seconds after five failures. Unknown accounts and incorrect passwords share an error message;
unknown accounts also perform password hashing using a dummy verifier. Caller-owned password arrays are cleared by the UI after use.

`SessionManager` issues a fresh in-memory handle after login. `AuthenticatedDispatch` checks that exact handle for every read,
mutation and export. Logout invalidates it; a subsequent login cannot revive it. A synchronized operation completes before logout returns.
This avoids a revoked session starting a later write. UI controls disable while requests run, and UiTasks ignores callbacks from a disposed screen.
Closing an authentication screen also invalidates its pending callbacks. No session or password is saved in preferences.

The raw RideService remains independently testable domain/application logic. It is deliberately not exposed by PageContext or any page constructor.
This is a local application boundary, not a server or protection against a machine owner modifying the program or database.

## Page links and state

BookingPage keeps its form while navigating within one login session. Previewing can pass the exact BookingRequest and result to MatchingPage.
The lab returns a selected strategy to the booking form. Booking rechecks availability/funds in a transaction and opens the new trip in TripsPage.
Mutations return a new DashboardSnapshot and refresh all page models. Wallet owns its own employee selector.
Changing a booking input invalidates its old quote. Changing the matching policy clears the old ranking.
Trip selection uses model/view row-index conversion; monetary and date cells use typed values for sorting.
Logout disposes the workspace, so forms/history are not retained for a later user session.

## Persistence and migration

Schema version 2 adds `operators` to the v2.0 schema. Its singleton primary-key constraint permits one dispatcher account per database.
Fields: username, display name, salt, password hash, iteration count and creation timestamp. Username comparison is case-insensitive.
Setup checks account absence inside a SQLite IMMEDIATE transaction; the database constraint additionally protects concurrent setup.
Version-1 data is preserved. Higher, unsupported schema versions are rejected. This is one additive migration, not a general migration framework.

Existing customer/driver/trip/ledger/event tables, foreign keys, partial active-trip unique indexes and one-payment-per-trip index remain.
Fare calculation still uses BigDecimal and balances use integer poisha. Completion commits balance, ledger, state and event together.

## Design principles

- SRP: credentials, session state, dispatch use cases, storage and individual pages have separate responsibilities.
- OCP: matching policies remain strategy implementations registered in Main. AuthenticatedDispatch wraps existing operations.
- LSP: both matching strategies maintain the same ranked-list contract, including the empty case.
- ISP: narrow repository interfaces and PasswordHasher/ReportWriter contracts isolate needed operations.
- DIP: business services depend on ports, and page classes depend on the authenticated DispatchOperations boundary.

All own main/test Java source still passes the compiler-AST no-conditional-statement/ternary/switch guard.
Predicate decisions and library internals remain, and this syntax constraint does not itself prove maintainability.

## Verification

88 cases include the previous domain/storage cases plus credential rules, salted hashing, login errors/throttling,
concurrent first setup, session revocation, stale sessions, export protection, old-schema migration and the linked Swing page flow.
The in-process Swing test creates an account, signs in, changes policy in Matching Lab, books, pays, exports, tops up,
cancels, signs out and signs in again. It also checks the workspace disappears on logout and one functional page is visible.
Desktop rendering requires a graphical session; that case explicitly skips on a headless machine.

No real payment, live map/GPS, server authentication, role-specific data ownership, cross-platform UI certification or load/security audit is claimed.
