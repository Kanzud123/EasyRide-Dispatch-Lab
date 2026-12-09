> Historical v2.0 document. For the current authentication and pages, read docs/START_HERE_BN.md and docs/ARCHITECTURE_2_1.md.

# Original EasyRide review ও পরিবর্তনের পূর্ণ বিবরণ

## আপনার original project কতটা standard?

এটি **ভালো OOP/design-pattern prototype**, beginner-to-intermediate Java coursework পর্যায়ের। Strategy, Decorator, State আলাদা package-এ রাখা এবং তিনটি JUnit happy-path test থাকা ভালো দিক। Java 17, Maven ও Swing-ও একটি ছোট academic project-এর জন্য যথেষ্ট উপযুক্ত technology।

তবে শুধু original ZIP দেখে এটিকে complete MSc coursework implementation বলা কঠিন। Domain feature ও design intention আছে, কিন্তু operational correctness, persistence এবং failure-case verification অসম্পূর্ণ। **Pattern আছে মানেই SOLID পুরোপুরি মানা হয়েছে—এমন বলা যাবে না।**

Official marking rubric ছাড়া নির্ভরযোগ্য `X/20` দেওয়া সম্ভব নয়। একটি সাধারণ ২০ নম্বরের project rubric ধরে original-কে আনুমানিক **৮–১১/২০ readiness** ভাবতে পারেন; এটি আমার code-review estimate, শিক্ষকের দেওয়া বা নিশ্চিত নম্বর নয়। Updated version complete coursework demo-র জন্য অনেক বেশি প্রস্তুত। Viva, report, originality/customisation ও teacher-এর rubric-ই final mark নির্ধারণ করবে। এটি MSc thesis-level novelty বা production-ready service দাবি করছে না।

## Original source থেকে নির্দিষ্ট finding

| Finding | Original code evidence | প্রভাব |
|---|---|---|
| No-if goal পূরণ হয়নি | `NearestDriverStrategy.java`: ২টি, `HighestRatedDriverStrategy.java`: ২টি, `EasyRideDashboard.java`: ৫টি `if` | মোট ৯টি conditional statement |
| UI-তে business orchestration | Dashboard সরাসরি concrete strategy/decorator/trip বানায় | UI বদল ও business rule বদল একসঙ্গে জড়িয়ে যায় |
| Insufficient balance check নেই | Customer-এর `deductBalance` method থাকলেও dashboard workflow-এ call নেই | “Total Paid” দেখালেও টাকা বাস্তবে deduct হয় না |
| Driver reserve/release নেই | `setAvailable` আছে কিন্তু booking/finish path-এ ব্যবহৃত নয় | একই driver-কে একাধিক active ride দেওয়া সম্ভব |
| Matching ব্যর্থ হলেও trip চলতে পারে | Null matched-driver হলেও next button enable হয় | driver ছাড়া যাত্রা এগোতে পারে |
| Fixed trip ID | প্রতিটি request `T-200` | identity/history conflict |
| Distance fixed | Dashboard-এ `5.0` hard-coded | user scenario বদলাতে পারে না |
| Arbitrary trip mutation | Public status/fare setters ও backward transition | invalid transition ঠেকানো কঠিন |
| Money `double` | Fare ও wallet floating point | monetary rounding policy অস্পষ্ট |
| Persistence নেই | List ও currentTrip memory-তে | restart-এ সব data হারায় |
| Limited tests | Matching, fare, lifecycle—৩টি happy-path test | failure, race, rollback, payment untested |
| Packaging noise | `.idea/workspace.xml` ও `target/*.class` ZIP-এ | অন্য machine-এ unnecessary local state যায় |

## কী রাখা হয়েছে

- EasyRide-এর ride-dispatch ধারণা, Java 17, IntelliJ/Maven এবং Swing।
- Nearest ও Highest-rated matching policy।
- BDT ৩০/km, rain +৫০, promo সর্বোচ্চ −২০ fare formula।
- Strategy + Decorator + State-এর শিক্ষামূলক উদ্দেশ্য।
- Kanzud/Rakib/Sakib নামের demo continuity; সব data এখানে fixture হিসেবে ব্যবহৃত।

## কী update করা হয়েছে

| Area | Updated implementation |
|---|---|
| Packaging | `easyride.*` namespace, Maven version 2.0.0, portable launcher ও offline build |
| Layering | `ui → application → port`; `storage` port implement করে; `Main` dependency assemble করে |
| Domain | Immutable records; status enum; money integer poisha; coordinates ও input validation |
| Matching | Stream sorting, Haversine pickup distance, availability filter, documented tie-breaking |
| Fare | Immutable breakdown; explicit surcharge-before-discount order; effective discount cap |
| Lifecycle | Only REQUESTED→EN_ROUTE→COMPLETED বা REQUESTED→CANCELLED; terminal state immutable |
| Booking | Unique ID; sufficient balance; customer/driver active-trip uniqueness; transactional reservation |
| Payment | Completion-এ wallet debit + ledger + state + event একই transaction-এ |
| Persistence | SQLite tables, foreign keys, CHECK constraints, partial unique indexes |
| UI | Booking form, policy ranking, trip history/search/filter, state-aware buttons, wallet/fleet tabs |
| New records | Customer ও driver register; demo wallet top-up |
| Export | CSV full history, text receipt; quote বনাম actual demo charge পৃথক |
| Responsiveness | SwingWorker দিয়ে JDBC ও report-writing off the event-dispatch thread |
| Tests | Fare/input/state/matching/integration/race/rollback/export/architecture/Swing flow |
| Evidence | ২০-row repeatable policy comparison, test reports, rendered Swing captures |
| Learning support | Bangla step guide, ৬০-hour plan, presentation/viva, English project report |

## SOLID নিয়ে সৎ মূল্যায়ন

Single responsibility ও dependency inversion সবচেয়ে বেশি উন্নত হয়েছে। OCP-এর জন্য নতুন matching policy interface implement করে composition root-এ register করবেন; booking service-এর conditional chain বদলাবেন না। নতুন fare option-এর জন্য decorator ও registry entry লাগবে। **OCP মানে একটি file-ও কখনো edit করা লাগবে না—এটি নয়।**

Repository interfaces ছোট ভাগে রাখা হয়েছে; transaction callback-এ `Store` এগুলোর aggregate। সহজ coursework scope-এর জন্য একটি application service ও একটি dashboard আছে। আরও বড় production system হলে UI panels/use cases আলাদা করা এবং migrations, pagination, permissions যোগ করা লাগবে। কোনো design-কে perfect বা formally proven SOLID বলা হচ্ছে না।

## ২০ নম্বরের জন্য proposed assessment map

এটি আপনার teacher-এর rubric নয়; project coverage নিজেরা যাচাই করার একটি প্রস্তাব।

| Category | Proposed weight | কী দেখাবেন |
|---|---:|---|
| Problem, scope, justification | ২ | Closed fleet, policy transparency, সীমাবদ্ধতা |
| OOP, SOLID, patterns | ৫ | ৩ pattern, dependency direction, extension example |
| Functional completeness | ৫ | Book/start/complete/cancel, wallet, history, registration |
| Data consistency | ৩ | SQLite, uniqueness, one charge, rollback |
| Testing ও evaluation | ৩ | ৬৭ test, deterministic comparison, negative cases |
| Report ও presentation | ২ | Run instructions, demo, diagrams, honest claims |
| মোট | ২০ | |

## এখনই scope-এর বাইরে রাখুন

Android/iOS app, live maps, payment gateway, microservices, ML, Kubernetes বা production login stack যোগ করার দরকার নেই। প্রায় ৬০ ঘণ্টায় existing design বুঝে, কয়েকটি justified improvement করে, tests ও report দিয়ে শেষ করা ভালো। বড় feature যোগ করার আগে core demo নির্ভরযোগ্য করুন।
