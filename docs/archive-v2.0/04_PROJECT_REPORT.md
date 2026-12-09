> Historical v2.0 document. For the current authentication and pages, read docs/START_HERE_BN.md and docs/ARCHITECTURE_2_1.md.

# EasyRide Dispatch Lab
## A policy-driven, transactional dispatch simulator for a small institutional fleet

**Coursework report foundation — replace identity/course fields and adapt to your actual rubric.**

Student: [Your name] · Student ID: [Your ID] · Programme/course: [Your actual MIT/MSc course] · Supervisor: [Name]

## Abstract

EasyRide Dispatch Lab is a local Java 17 desktop simulator for dispatching a small campus or office fleet.
The project extends an existing Swing design-pattern prototype with explainable matching, composable fares,
an explicit trip lifecycle, exact-money wallet accounting and SQLite persistence. Strategy, Decorator and State
separate variable behavior from use-case orchestration. Transactional writes, unique active-trip constraints and
payment records protect consistency under repeated and competing local actions. Verification combines 67 automated
test cases with a deterministic 20-row comparison of nearest-pickup and highest-rating policies. The implementation
is an academic simulator rather than a live transport service; no real GPS, banking, routing or authenticated users are involved.

## Problem and motivation

A small institutional transport desk is a proposed context where an operator might manage known drivers, inspect fare
rules and compare dispatch policies. The need is a hypothesis for this coursework, not a result of stakeholder interviews.
Commercial ride-sharing services establish that ride requests are a familiar domain, but they do not eliminate the educational
value of implementing and evaluating a transparent dispatch workflow. No claim is made about deficiencies in any particular vendor.

The original EasyRide project already separated three design patterns, but the dashboard owned business orchestration,
wallet debit was not connected to completion, driver availability was not maintained, trip IDs were fixed and data was not persisted.
The update addresses these concrete implementation gaps within a bounded project scope.

## Objectives and acceptance criteria

1. Apply alternative ranking strategies to the same available fleet with deterministic results.
2. Display auditable fare line items while preserving the original rate and adjustments.
3. Enforce valid state transitions, at most one active trip per customer/driver and one settlement per completed trip.
4. Persist trips, balances and events across restarts; roll back partial failures.
5. Keep use-case code independent of JDBC/Swing and satisfy the Java syntax restriction through an automated guard.
6. Deliver a reproducible build, usable local demo, tests, evaluation and documented limitations.

## Method and implementation

The application uses Java 17 records/enums, Swing, JDBC, SQLite and JUnit 5. `Main` assembles dependencies explicitly.
The UI invokes `RideService` on worker threads. The service depends on transaction and repository ports; the JDBC adapter
implements those ports. Money is stored as integer poisha and fare calculations use BigDecimal rounding.

Nearest-pickup ranking sorts by Haversine distance, then descending rating, then stable ID. Highest-rating ranking sorts
by descending rating, distance and ID. Both filter busy drivers. The route distance charged to the passenger is a separate
operator-entered estimate, not a computed route. The distinction between pickup distance and trip distance is visible in the UI.

Decorators apply a BDT 50 rain surcharge and then a promo discount capped at BDT 20/current subtotal. State objects expose
legal actions through immutable transition maps. A request can start or cancel; an en-route trip can complete; terminal trips
reject further actions. Database operations use IMMEDIATE transactions, active-trip uniqueness indexes and a unique payment
record per trip. Payment, balance change, state transition and trip event commit together.

The project intentionally avoids Java conditional statements, ternaries and switches. This syntactic requirement does not imply
absence of logical decisions or prove SOLID compliance; the architectural separation is the substantive design contribution.
See `03_ARCHITECTURE.md` for diagrams, schema, contracts and design trade-offs.

## Verification

The delivered build executed 67 test cases with no failures/errors/skips in a graphical Windows session with JDK 17.0.12.
Parameterized invocations are included in the count. Tests cover valid/invalid state transitions, fare bounds, money/coordinate
validation, deterministic ranking, empty fleets, booking constraints, restart persistence, transaction rollback, duplicate-ledger
failure, two-connection booking/payment races, CSV escaping and receipt correctness. An AST test verifies the source restriction
and a positive control validates the guard itself. A component-level Swing test exercises preview, booking, start, payment and
cancellation using Swing button actions on the event-dispatch thread.

Rendered Swing captures were inspected for layout. Native OS mouse/keyboard automation could not be completed because the
desktop automation helper reported a cursor-manager error. IntelliJ's import wizard was not directly tested. Maven and the
offline JDK build both validate the source; the student should run the provided manual checklist on the presentation computer.

## Controlled policy evaluation

The fixed experiment uses five pickup locations, four driver fixtures, two availability scenarios and two policies.
The 20 rows record chosen driver, distance, rating and candidate count. Averages are descriptive summaries of fixtures,
not population estimates or evidence of service quality.

| Fleet scenario | Policy | Mean pickup km | Mean rating |
|---|---|---:|---:|
| All available | Nearest pickup | 0.620 | 4.72 |
| All available | Highest rating | 2.065 | 4.90 |
| D01 busy | Nearest pickup | 1.328 | 4.84 |
| D01 busy | Highest rating | 2.065 | 4.90 |

At TSC with the full fleet, nearest selects D01 (0.296 km, rating 4.6), while highest rating selects D02
(2.529 km, rating 4.9). This shows the intended distance–rating trade-off. At Farmgate, the policies select the same driver.
With D01 busy, both exclude it and choose D02 at TSC. Raw results and reproduction instructions are in `evaluation/`.

## Limitations and threats to validity

The proposed institutional use case has not been validated by interviews. Ratings and coordinates are static fixtures;
road routing, traffic, fairness and passenger satisfaction are not measured. Driver positions do not update after trips.
Manual route distance can be entered inaccurately. The application has no authentication, role authorization, real money,
driver acceptance flow, location streaming, mobile application or emergency/cancellation-after-pickup process.
History is loaded in memory and tests cover only small local data and two competing connections. No production load/security
audit, hardware crash test, distributed scenario or cross-platform GUI acceptance has been conducted. The policy comparison
demonstrates behavior but has no algorithmic novelty or statistical generalization.

## Schedule and contribution statement

The accompanying 60-hour plan allocates 56 daily sessions across eight weeks and four buffer days to understanding,
customisation, testing, evaluation, report preparation and rehearsal. The supplied implementation is a reference baseline.
Before submission, record which parts you wrote/changed, explain any assistance according to your course's rules, and add only
observations you actually made. Do not present a generated fixture experiment as field research.

## Future work

A sensible next increment is a maximum pickup-radius policy with boundary/no-candidate tests. Further work could introduce
database migrations, pagination, configurable fare policies and a second adapter/UI. Live transport deployment would require
a substantially different security, operational, payment and location-data design.

## Technical references

- Oracle Java 17 API: https://docs.oracle.com/en/java/javase/17/docs/api/
- SQLite transactions: https://www.sqlite.org/lang_transaction.html
- SQLite partial indexes: https://www.sqlite.org/partialindex.html
- Xerial SQLite JDBC: https://github.com/xerial/sqlite-jdbc
- JUnit 5 User Guide: https://junit.org/junit5/docs/5.10.3/user-guide/
- Maven Getting Started: https://maven.apache.org/guides/getting-started/
- Gamma, Helm, Johnson, Vlissides. *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley, 1994.

References identify technologies/design vocabulary; they are not market-research evidence.
