# Local acceptance checklist 2.1

Use a new test database and your own test credentials. Record actual results on your presentation computer.

| Check | Expected |
|---|---|
| Fresh launch | First-run account page |
| Valid setup | Account saved, sign-in page opens |
| Restart after setup | Sign-in page, not public account creation |
| Bad password / unknown account | Same generic error; workspace remains closed |
| Five failures | 30-second process-local delay |
| Sign in | Overview and authenticated sidebar |
| Sidebar navigation | One separate page visible; no permanent booking form beside history |
| Compare drivers | Current booking request appears in Matching Lab |
| Change policy and return | Booking uses the selected policy; other fields remain |
| Change booking input | Prior fare preview clears |
| Book | History opens with the new trip selected |
| Complete | One debit, terminal state, driver release |
| Cancel before pickup | No debit, driver release |
| Top up | Wallet and Booking show updated balance |
| Register employee/driver | New record appears in relevant selectors/rankings |
| Receipt/CSV | Report saved; status bar contains path |
| Logout | Workspace removed, signed-out message shown |
| Login again | New session, saved data retained |
| v2.0 database copy | Additive schema upgrade preserves trips/balances/ledger |
| Source build | Maven/offline checks pass from project root |

The delivered automated UI test uses Swing components and render captures. It does not certify OS focus/keyboard behavior,
every monitor scaling setting, or IntelliJ's project-import wizard. Manual acceptance remains useful on the target machine.
