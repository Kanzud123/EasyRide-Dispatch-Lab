> Historical v2.0 document. For the current authentication and pages, read docs/START_HERE_BN.md and docs/ARCHITECTURE_2_1.md.

# Presentation ও viva guide

## এত ride-sharing app থাকতে আপনার project কেন?

আপনার সবচেয়ে শক্ত যুক্তি হলো: **আপনি একটি closed campus/office fleet-এর dispatch rules কীভাবে বদলানো, বোঝানো ও যাচাই করা যায়—তার local prototype বানাচ্ছেন।** Existing ride-sharing platform-এর সঙ্গে বাজার দখলের প্রতিযোগিতা এই coursework-এর উদ্দেশ্য নয়।

একটি hypothetical university/office transport desk-এর প্রয়োজন ধরুন: অল্পসংখ্যক পরিচিত driver, সীমিত service area, operator-entered distance, institution-controlled fare policy এবং trip record। এই requirement stakeholder interview দিয়ে এখনও validate করা হয়নি—তাই এটিকে proposed use case বলবেন।

আপনার implementation এই যুক্তিকে চারভাবে সমর্থন করে:

1. **Policy control:** একই fleet-এ nearest বা highest rating নির্বাচন করা যায়; ranking ও tie-break ব্যাখ্যা করা যায়।
2. **Fare transparency:** base, rain ও promo আলাদা line-এ দেখা যায়। শিক্ষক calculation নিজে যাচাই করতে পারেন।
3. **Rule correctness:** driver reserve, one active trip, completion-এ একবার charge, cancellation-এ zero charge—tests ও database constraints আছে।
4. **Reproducible teaching/evaluation:** local fixture data, offline runtime, controlled experiment ও inspectable source আছে।

Uber/Pathao বা কোনো specific service-এ এই feature নেই, তারা insecure, অথবা আপনার app তাদের চেয়ে দ্রুত/সস্তা—এমন evidence-free দাবি করবেন না। আপনার contribution হলো **একটি ছোট domain-এর modular, transparent ও testable implementation**, নতুন ride-sharing business model বা novel matching algorithm নয়।

## ৬০–৯০ সেকেন্ডের opening script

“আমার project-এর নাম EasyRide Dispatch Lab। এটি campus বা office-এর ছোট fleet-এর জন্য একটি Java-based dispatch simulator। আমার আগের project-এ Strategy, Decorator ও State pattern ছিল, কিন্তু booking consistency, payment এবং persistence অসম্পূর্ণ ছিল। এই version-এ আমি UI থেকে business rules আলাদা করেছি, SQLite transaction দিয়ে trip ও wallet একসঙ্গে save করছি, এবং একই driver বা customer-এর একাধিক active trip বন্ধ করেছি।

আমার academic লক্ষ্য শুধু ride booking screen বানানো নয়। একই dataset-এ nearest ও highest-rated policy কী ধরনের trade-off তৈরি করে তা দেখানো, fare-এর প্রতিটি অংশ ব্যাখ্যা করা, এবং invalid state বা duplicate payment ঠেকানো। এটি local academic prototype; live GPS বা real payment নেই। Automated tests, controlled comparison এবং source walkthrough দিয়ে আমি design decisions যাচাই করব।”

## ৮টি slide-এর content outline

| Slide | কী থাকবে | কী বলবেন |
|---|---|---|
| ১. Title ও objective | Project name, নিজের নাম/ID, course | Closed-fleet simulator, ২০-mark scope |
| ২. Problem ও scope | Operator, controlled policies, audit/history | Hypothetical stakeholder; no market claim |
| ৩. Original limitations | ৯টি if, no actual wallet debit, no persistence | Specific before/after evidence |
| ৪. Architecture | Layer diagram + তিন pattern | UI→service→ports, JDBC adapter |
| ৫. Functional demo | Book/start/complete/cancel | ৫০০→৩২০ wallet, driver release |
| ৬. Consistency ও tests | Transaction, unique indexes, ৬৭ tests | Race/rollback test explain করুন |
| ৭. Policy comparison | TSC example + measured CSV | Distance–rating trade-off; no ETA claim |
| ৮. Limits ও next steps | Static GPS, no real money/login | নিজের শেখা, justified next feature |

এটি slide-content outline; আলাদা PowerPoint file অন্তর্ভুক্ত নয়। Report-এর diagram ও evidence PNG নিজের slide-এ ব্যবহার করতে পারেন।

## ৫–৭ মিনিটের live demo

1. ৩০ সেকেন্ড: screen-এ customer balance ও four drivers দেখান।
2. ১ মিনিট: TSC, ৫ km, rain+promo → ১৮০; nearest বনাম rating preview দেখান।
3. ১ মিনিট: Book → REQUESTED, driver count ৩, wallet অপরিবর্তিত। Start → Complete।
4. ৪৫ সেকেন্ড: wallet ৩২০, revenue ১৮০, completion আর করা যাচ্ছে না। Receipt খুলে fare ও charged amount দেখান।
5. ৪৫ সেকেন্ড: দ্বিতীয় request cancel; wallet একই থাকে।
6. ৩০ সেকেন্ড: Rafi-র insufficient funds case অথবা same-customer double booking দেখান।
7. ৩০ সেকেন্ড: restart persistence অথবা saved test evidence দেখান।
8. ১ মিনিট: `RideService.complete`, strategy class এবং AST test দেখিয়ে code ব্যাখ্যা করুন।

সময় কম হলে customer/driver registration ও সব ৬৭ test live rerun না করে saved summary দেখান; প্রশ্ন এলে চালান। Demo-র আগে আলাদা fresh database ব্যবহার করুন।

## Viva: সংক্ষিপ্ত ও সৎ উত্তর

| প্রশ্ন | উত্তর |
|---|---|
| কেন Java/Swing? | আগের codebase Java; desktop coursework offline demo, dependency কম, business design-এ সময় দেওয়া যায়। |
| SOLID কি শুধু pattern use করলেই হয়? | না। Responsibility, contracts ও dependency direction দিয়ে বিচার করতে হয়; আমাদের tests কিছু boundary verify করে। |
| if বাদ দিলে সিদ্ধান্ত নেন কীভাবে? | Strategy dispatch, state transition maps, predicates, comparators ও validation guards। Library-এর ভেতরে branch থাকতে পারে। |
| Optional দিয়ে if লুকানো হলো না? | Decisions আছে; assignment-এর syntax restriction মানা হয়েছে। Maintainability আসে policy separation থেকে, শব্দ বাদ দেওয়া থেকে নয়। |
| State pattern কেন enum-এর সঙ্গে? | Enum persisted identity; state object legal behavior দেয়। Database থেকে enum load করে corresponding behavior ব্যবহার করি। |
| কেন Cancel after pickup নেই? | Scope-এর ঘোষিত rule; real service হলে cancellation/emergency policy আলাদা design করতে হবে। |
| double দিয়ে fare নয় কেন? | Binary floating-point money-এর জন্য অসুবিধাজনক; wallet integer poisha, route fare BigDecimal rounding। |
| Fare decorator order বদলালে? | Result বদলাতে পারে; তাই rain-before-promo order enum registry-তে নির্ধারিত এবং tested। |
| Availability boolean save করেন না কেন? | Active trips থেকে derive করলে reserve flag আর trip state আলাদা হয়ে drift করে না। |
| দুটি booking একসঙ্গে হলে? | SQLite IMMEDIATE transaction serializes writes; partial unique indexes একই driver/customer reserve হতে দেয় না। Local two-connection test আছে। |
| Duplicate payment আটকায় কী? | Legal state check, transaction, unique trip-payment index; repeated/concurrent completion tests। |
| UI button disabled হলেই safe? | না। Service state check ও database integrity final enforcement। |
| Transaction-এ failure হলে? | Wallet, ledger, trip state ও event rollback; duplicate-ledger injection test দিয়ে যাচাই করেছি। |
| কেন SQLite, MySQL নয়? | Local single-operator coursework-এ server setup লাগে না; SQL/ACID demonstrate করা যায়। Multi-user server হলে design revisit করব। |
| Nearest algorithm optimal? | Available fixture list-এর মধ্যে minimum straight-line pickup distance নির্বাচন করে। Road time, fairness বা real traffic optimality দাবি করি না। |
| Rating বেশি মানে service নিশ্চিত ভালো? | না। এখানে fixed input rating; real-world validity বা satisfaction measure করা হয়নি। |
| নতুন strategy কীভাবে যোগ করবেন? | Interface implement, tests add, Main registry-তে register; service/UI policy names dynamic। |
| Tests কি bug-free প্রমাণ করে? | না। Tested cases-এর confidence দেয়; OS-level mouse automation ও IntelliJ import wizard যাচাই হয়নি। |
| ৬৭ tests মানে ৬৭ methods? | না; parameterized invocations-সহ ৬৭ executed cases। |
| আপনার novelty কী? | নতুন algorithm নয়; constrained Java design, explainable policy comparison ও transactional workflow integration। |
| সবচেয়ে গুরুত্বপূর্ণ limitation? | Local simulation; static locations, manual route km, demo wallet, no authentication বা real dispatch। |

## নিজের contribution তৈরি করুন

Provided version বুঝে নিজের একটি scoped change বেছে নিন: যেমন max pickup radius policy, একটি অতিরিক্ত stop group, অথবা monthly report filter। Requirement, design impact, tests এবং result নিজের ভাষায় লিখুন। বাস্তবে না করা কাজ বা না নেওয়া interview নিজের contribution হিসেবে লিখবেন না।
