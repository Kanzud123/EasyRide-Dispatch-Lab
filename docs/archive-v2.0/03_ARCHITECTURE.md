> Historical v2.0 document. For the current authentication and pages, read docs/START_HERE_BN.md and docs/ARCHITECTURE_2_1.md.

# Architecture and design decisions

## Dependency direction

```mermaid
flowchart LR
  UI[Swing UI] --> APP[RideService use cases]
  APP --> PORT[UnitOfWork + repository ports]
  JDBC[SQLite JDBC adapter] --> PORT
  APP --> CORE[Domain / Matching / Fare / State]
  MAIN[Main composition root] --> UI
  MAIN --> JDBC
  MAIN --> APP
```

![Architecture](images/architecture.svg)

Source lives under `src/main/java/easyride/`. `domain`, `matching`, `fare`, `state`, `port` and `application`
do not import Swing or JDBC. `ArchitectureTest` verifies this source-level boundary and parses all project Java
syntax to reject conditional statements, ternaries, switch statements and switch expressions.

This is a deliberately small ports-and-adapters arrangement, not a framework or distributed system.
No dependency-injection container is needed. `Main` is the composition root.

## Read the code in this order

1. `Main.java`: constructs SQLite adapter, policies, clock, IDs and dashboard.
2. `domain/Money.java`, `GeoPoint.java`, `Trip.java`: immutable values and exact money.
3. `matching/DriverMatchingStrategy.java` and its two implementations.
4. `fare/FareCalculator.java`, the base calculator, decorators and `FarePolicy`.
5. `state/TripLifecycle.java`, `TripState` and state implementations.
6. `application/RideService.java`: booking, start, cancellation, payment and registration.
7. `port/*.java`: contracts the use cases need.
8. `storage/SqliteDatabase.java`, `Schema.java`, `JdbcStore.java`: transactions and SQL.
9. `ui/EasyRideDashboard.java`, `UiTasks.java`: event handlers, rendering and worker boundary.
10. Tests: follow a service integration test and a Swing component-flow test.

## Pattern responsibilities

| Pattern | Classes | Reason |
|---|---|---|
| Strategy | `DriverMatchingStrategy`, `NearestDriverStrategy`, `HighestRatedDriverStrategy` | Interchange ranking policy without changing booking workflow |
| Decorator | `FareCalculator`, `SurgeFareDecorator`, `DiscountFareDecorator` | Compose optional fare adjustments while retaining line items |
| State | `TripState`, `RequestedState`, `EnRouteState`, `TerminalState`, `TripLifecycle` | Each state exposes only its valid actions |
| Repository ports | `CustomerRepository`, `DriverRepository`, `TripRepository`, `LedgerRepository` | Separate SQL from application rules |
| Unit of Work | `UnitOfWork`, `SqliteDatabase` | One atomic transaction for each use case |

The State implementation is a compact hybrid of state objects and immutable transition tables.
Completed and cancelled trips share the terminal behavior because both reject every further action.
There is no public mutable `setCurrentState` operation in the application-facing domain model.

## SOLID mapping and limits

- **S:** Fare calculation, ranking, transition legality, persistence and view rendering have distinct reasons to change.
- **O:** A third ranking strategy implements the contract and is registered in `Main`; the service remains unchanged.
  A fare option still requires its decorator and an explicit registry entry in `FareOption`.
- **L:** Both strategies accept an available/busy driver list and return a deterministic ranked list, including an empty result.
  They do not throw merely because no driver is available. Contract examples are tested; this is not formal verification.
- **I:** Customer, driver, trip and ledger persistence operations have separate interfaces. `Store` groups them within a transaction.
- **D:** `RideService` depends on `UnitOfWork`, policy interfaces, `Clock` and an ID supplier, not JDBC/Swing.

The dashboard still groups several view panels, and the use-case service is intentionally cohesive rather than split into
one class per button. That is a size trade-off for coursework. A second UI or larger workflow would justify more separation.

## No conditional-statement constraint

Production and test Java source contain no `if`/`else` statements, ternary expressions or switches.
The AST guard checks syntax nodes, so words inside comments, SQL, test fixture strings and methods named `ifPresent`
do not count as violations. The guard has a positive control proving it detects forbidden syntax.

There are still logical predicates, loops, short-circuit boolean expressions, exception handling, optional operations,
comparators and decisions inside standard libraries. `Checks.require` centralizes validation using an Optional filter.
This is an explicit academic syntax constraint, not a performance/security technique or proof of SOLID.
For ordinary production code, a short guard clause can be clearer; avoiding it here serves the original coursework target.

## Booking sequence

```mermaid
sequenceDiagram
  participant U as Swing worker
  participant A as RideService
  participant D as SQLite transaction
  U->>A: book(request)
  A->>D: BEGIN IMMEDIATE
  A->>D: Load customer, active trips, available drivers
  A->>A: Validate funds; calculate fare; rank drivers
  A->>D: Insert REQUESTED trip + BOOK event
  D-->>A: COMMIT
  A-->>U: Immutable trip result
```

The preview is not a reservation. Booking re-runs matching and fare calculation against the transaction's current state.
Exactly one active trip per customer prevents another in-app booking from spending the same expected funds.
No withdrawal feature exists. Funds are checked again at completion; the booking-time check is not represented as a real escrow.

## Lifecycle

```mermaid
stateDiagram-v2
  [*] --> REQUESTED: book + reserve
  REQUESTED --> EN_ROUTE: START
  REQUESTED --> CANCELLED: CANCEL / release, no debit
  EN_ROUTE --> COMPLETED: COMPLETE / debit once, release
  CANCELLED --> [*]
  COMPLETED --> [*]
```

This simulator rejects cancellation after pickup. In a real transport service, cancellation/emergency policies would require
more states and product decisions. No backward trip transition is provided.

## Database model

```mermaid
erDiagram
  CUSTOMERS ||--o{ TRIPS : requests
  DRIVERS ||--o{ TRIPS : serves
  CUSTOMERS ||--o{ LEDGER : owns
  TRIPS |o--o{ LEDGER : payment
  TRIPS ||--o{ TRIP_EVENTS : records
```

| Table | Key data | Integrity |
|---|---|---|
| customers | ID, name, balance in poisha | Non-negative balance |
| drivers | ID, name, rating, latitude, longitude | Rating/coordinate CHECK ranges |
| trips | Customer/driver IDs, stop coordinates, distance, policy, fare breakdown, status, timestamps | Foreign keys; status/fare checks |
| ledger | Customer, optional trip ID, signed delta, balance-after, type, timestamp | One TRIP_PAYMENT per trip |
| trip_events | Monotonic sequence, trip, action, resulting status, timestamp | Trip foreign key |

Partial unique indexes on `trips(customer_id)` and `trips(driver_id)` apply only to REQUESTED/EN_ROUTE rows.
Availability is computed from active trips, so a separate mutable availability flag cannot become stale after restart.
Historical customer/driver names are joined from the current records; name editing is not implemented in this version.
Schema version 1 is stored in `PRAGMA user_version`; future schema migration is not implemented.

## Atomic settlement

`complete` validates the current state, reloads the customer, verifies funds, updates the wallet, inserts a payment ledger row,
changes trip status and appends an event before committing. An exception rolls all of these back. Repeated completion fails
state validation; a unique payment index provides additional defense. Tests inject a duplicate ledger ID after a wallet write
and verify that balance, trip state and event history stay unchanged.

Each operation opens a short-lived JDBC connection with foreign keys enabled, a 5-second busy timeout and IMMEDIATE
transaction mode. This serializes competing local write reservations. The two-connection tests cover duplicate booking and
completion, but do not establish throughput, crash-recovery durability beyond SQLite, or distributed transaction guarantees.

## Fare and geography

- Route fare = operator-entered route km × BDT 30, rounded half-up to one poisha.
- Input route km is 0.1–100 with at most two decimals in a booking request.
- Rain adds BDT 50; promo deducts min(BDT 20, current subtotal). Decorator order is stable.
- Wallet storage and ledger deltas use integer poisha; distance math uses `BigDecimal` for fares.
- Matching uses the Haversine great-circle pickup distance with Earth radius 6371.0088 km.
- Haversine is not road routing. Traffic, driver speed, arrival time and the destination do not influence driver selection.
- Driver positions and ratings are static demo data; completing a trip does not simulate movement.

## UI and export boundary

`UiTasks` performs JDBC/filesystem operations on SwingWorker threads; view updates return to the event-dispatch thread.
Buttons disable during work and lifecycle actions enable from the selected trip's allowed-action set. Business rules remain
enforced in the service even if a stale UI tries an invalid action. History is loaded in memory, acceptable for small fixtures;
pagination is future work.

Exports use new random filenames and UTF-8. CSV cells are quoted, quotes escaped, and formula-leading text neutralized.
Receipts show both the quoted amount and the amount actually charged to the demo wallet. They are not real tax/payment receipts.
