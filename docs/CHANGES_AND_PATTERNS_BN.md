# Notun poriborton ar design pattern (viva er jonno)

## Ki ki bodlalo
- Wallet / demo fund bad. Trip sheshe **Cash, bKash ba Upay** te payment.
- Duita role: **Rider** (book, start, pay, cancel) ar **Dispatcher** (history, rider ar driver add).
- Login page theke jekono somoy notun account khola jay. Upore role lekha thake.
- Distance system nijei hisab kore (duita stop er shoja-shuji durotto x 1.3). Eta road map na.
- Matching lab theke "Use policy in booking" ar "Edit journey" bad.
- Gari ar user er chobi (Java 2D diye aaka).

bKash / Upay gateway **simulation**: kono asol taka kate na. Asol payment er jonno merchant account ar API lagbe;
tokhon shudhu `BkashGateway` / `UpayGateway` bodlalei hobe.

## Pattern kothay ase
| Pattern | Class |
|---|---|
| Strategy | `PaymentMethod`, `DriverMatchingStrategy`, `AccessPolicy` |
| Template Method | `AbstractPayment.pay()` (final), subclass e `validate()` / `transfer()` |
| Adapter | `BkashPayment`, `UpayPayment` (gateway API -> `PaymentMethod`) |
| Decorator | `SurgeFareDecorator`, `DiscountFareDecorator` |
| Observer | `TripObserver`, `RideService.subscribe()`, header er "Trip update" |
| Iterator | `TripHistory implements Iterable<Trip>` |
| State | `TripState`, `TripLifecycle` |
| Protection Proxy | `AuthenticatedDispatch` (session ar role check) |

## SOLID
- S: `RideService` use case, `JdbcStore` database, UI shudhu dekhay.
- O: notun payment method = notun class + `Main` e ek line.
- L: jekono `PaymentMethod` / strategy bodle bosano jay.
- I: choto choto repository interface (`PaymentRepository`, `DriverRepository`...).
- D: `RideService` interface er upor nirbhor kore, SQLite er upor na.

`if`, `switch`, ternary nai — `ArchitectureTest` eta check kore.
