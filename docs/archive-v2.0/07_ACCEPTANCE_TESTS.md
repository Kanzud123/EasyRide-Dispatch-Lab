> Historical v2.0 document. For the current authentication and pages, read docs/START_HERE_BN.md and docs/ARCHITECTURE_2_1.md.

# Acceptance and verification checklist

The automated results for the delivered source are recorded in `evidence/VERIFICATION.md`.
This checklist is for the student's own machine before submission. It is not a claim that each native-UI step was manually executed here.

Use a fresh alternate database, four seeded drivers and customer C01 at BDT 500. Never use real financial data.

| ID | Action | Expected result |
|---|---|---|
| A01 | Extract into a fresh writable folder; launch with JDK 17 | Dashboard loads; 3 customers, 4 drivers, no trips |
| A02 | Preview TSC, Dhanmondi, 5 km, rain+promo | Fare lines 150, +50, -20; total 180 |
| A03 | Preview nearest then highest rating | D01 ~0.296 km then D02 ~2.529 km |
| A04 | Book C01 nearest | REQUESTED, ready drivers 3, balance 500 |
| A05 | Book C01 again | Rule error; still one active trip |
| A06 | Start, then complete | EN_ROUTE then COMPLETED; balance 320, one debit, drivers 4 |
| A07 | Try completion again through service/test | Rejected; balance stays 320 |
| A08 | New C01 booking then cancel before start | CANCELLED, balance unchanged, driver released |
| A09 | Try cancel after start | Button unavailable; service rejects action |
| A10 | C03/Rafi 10 BDT attempts 180 BDT booking | Insufficient funds, no trip or reservation |
| A11 | Top up Rafi 200 | Balance 210; one TOP_UP ledger row; booking succeeds |
| A12 | Invalid km, same stops, blank customer, invalid coordinates/rating | Clear error; no invalid saved data |
| A13 | Register customer/driver | Empty new wallet / available driver persist on restart |
| A14 | Filter completed; search customer; sort table and select trip | Correct rows/details/actions; no wrong trip action |
| A15 | Export history, requested/completed receipts | CSV quotes special text; receipt distinguishes quoted from charged |
| A16 | Close and reopen same database | History, active reservation, ledger and balance retained |
| A17 | Run Build-and-Test and Maven verify | All non-headless cases pass; desktop smoke runs on graphical session |
| A18 | Run MatchingExperiment twice | Same 20 fixture result rows; app database unaffected |
| A19 | Minimise/restore, resize, use small screen | Content remains usable with booking-panel scroll |
| A20 | Open in IntelliJ and run Main from source | Dependencies resolved; working directory is project root |

For each student-run check, record date, machine/JDK, actual result, pass/fail and evidence filename.
When a failure is fixed, rerun its affected cases and the relevant regression suite.

No production load, real GPS, gateway, auth/security assessment, multi-device use or accessibility certification has been performed.
