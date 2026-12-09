# EasyRide Dispatch Lab 2.1.0

Java 17 desktop coursework for corporate employee transport with local Rider, Driver and Dispatcher accounts.

**Bangla guide: open `START_HERE_BN.html` or `docs/START_HERE_BN.md`.**

## Run offline

1. Extract the complete ZIP into a writable folder.
2. Use JDK 17 or newer. Java 17 is the tested baseline.
3. Run `Run-EasyRide.cmd`.
4. On a fresh database, choose an account type, username and a password/passphrase of 12–128 characters.
5. Sign in with that account. Drivers use **Driver sign in**.

## Request and accept a ride

1. A new driver chooses **Create new account → Driver**, selects a starting stop and creates a login. For a driver already listed in the fleet, a dispatcher selects the existing driver under **Fleet** and uses **Create driver login**. This links any earlier requests assigned to that driver.
2. The rider signs in and selects **Book a ride → Book ride**. Matching chooses a free driver with a login. The request stays **REQUESTED** and the rider can cancel while waiting.
3. The assigned driver uses **Driver sign in**, selects the request in **Trips & history** and presses **Accept trip**. This records the acceptance and changes the status to **EN_ROUTE** as the driver heads to pickup.
4. The rider selects **Complete / pay** at the end of the journey. When using two app windows with the same database, **Refresh data** shows changes from the other window.

The launcher looks for JAVA_HOME, a standard Windows JDK 17 location, then Java on PATH.
Runtime dependencies are included in `lib/`; test libraries are in `test-lib/`.

## Connected pages

- **Overview:** fleet/trip metrics, recent trips and navigation shortcuts.
- **Book a ride:** employee, route, fare options and a fare preview.
- **Matching lab:** compare driver rankings for the same booking request.
- **Trips & history:** the newly requested trip opens selected. Drivers accept their assigned requests and riders can cancel pending requests or complete and pay for an en-route trip.
- **Riders:** register rider accounts and review their travel history.
- **Fleet:** driver registration, availability and login setup for existing drivers.

A sidebar switches complete page panels using Swing CardLayout. Each page has its own Java class.
Data updates refresh the other pages. Logging out revokes that specific session and removes the workspace from the UI.

## IntelliJ and source build

Open `pom.xml` as a Maven project, choose Project SDK/JRE 17 and run `easyride.Main`.
Set the working directory to the extracted project root. Maven's first import may need internet.

```powershell
.\build.ps1 -JavaHome 'C:\Program Files\Java\jdk-17'
```

`Build-and-Test.cmd` runs the same offline source build. Rebuild after source edits before using the launcher.
Maven users can run `mvn clean verify` or `mvn exec:java`.
The tests cover driver sign-in, trip ownership, concurrent acceptance and cancellation, older databases and the Swing booking-to-payment flow.

## Authentication scope

Each driver account is linked to one fleet profile. A driver's trip list and acceptance action are scoped to that profile. Passwords use PBKDF2-HMAC-SHA256, a unique 16-byte salt and 600,000 iterations.
Stored verification compares hashes using MessageDigest.isEqual. Five failed attempts cause a 30-second delay in the current process.
Every UI-facing data operation, including export, passes through a session-checked service wrapper. A later login does not revive an old session.

This is application access control for a local desktop project. SQLite data is not encrypted, and a user who controls the OS/database/source
is outside this access boundary. The app has no email password recovery.
Use your own credentials and protect the local database file. Do not confuse fixture customer names with login accounts.

## Existing v2.0 data

Close the old application and back up its `data/easyride.db`. Copy that closed database into this extracted edition's `data/` folder.
On startup, earlier schemas upgrade to version 4. Existing accounts, assigned drivers, trips and payment records keep their IDs. Create a dispatcher account if one has not been set up. Keep the backup for use with older releases.

For a fresh practice database without altering your normal data:

```powershell
java -Deasyride.db=data/practice.db -cp "dist/easyride-dispatch-lab.jar;lib/*" easyride.Main
```

## Boundaries and learning material

The app records demo payments. It estimates route distance from the selected stops. Driver positions and ratings are local demo data. New driver profiles start with a rating of zero.
Core Strategy, Decorator and State behavior, exact-money arithmetic, SQLite transactions and the Java syntax check are retained.
All own Java source (including tests) avoids conditional statements, ternaries and switches; library internals, SQL and scripts are outside that rule.

Current docs are in `docs/`. Earlier report/presentation/study-plan material is clearly labelled in `docs/archive-v2.0/`.
Third-party licenses remain in `licenses/` with `THIRD_PARTY_NOTICES.md`; no new external dependency was needed for authentication.
