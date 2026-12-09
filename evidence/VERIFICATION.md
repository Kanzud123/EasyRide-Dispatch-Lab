# Verification of EasyRide 2.1.0

Verified 9 November 2026, Windows with JDK 17.0.12 and Maven 3.9.9.

- Maven offline verify: BUILD SUCCESS.
- 88 automated cases executed, 88 successful, no skipped cases or failures.
- Java AST guard: main and test sources contain no conditional statements, ternaries or switches.
- Core dependency-boundary guard includes the new authentication package.
- Credential tests cover salted hashing, wrong/unknown login, account persistence, password rules, throttling and concurrent setup.
- Session tests cover blocked reads/writes/exports, logout revocation, stale sessions and operations already in progress.
- Migration tests cover schema 1 to 2 preserving trips, money and ledger, and rejection of future schemas.
- In-process Swing test covers setup, wrong/correct login, one visible functional page, changed matching policy carried back to booking,
  payment, receipt, top-up, cancellation, logout, a removed workspace and subsequent login.
- PNG files capture real Swing components rendered in-process. They use fixed demo/test data, not real transactions.
- Fresh ZIP reproduction: PASS. Fresh extraction to a path containing spaces, offline compilation, 88/88 cases and JAR rebuild.

All displayed pages were visually inspected at the test screen size. Native OS keyboard/focus automation, IntelliJ's import wizard,
cross-platform GUI behavior, production load and penetration/security certification were not performed.
Raw XML system properties are omitted from the delivered summary. Tests use disposable temporary databases and do not touch the user's live data.
