> Historical v2.0 document. For the current authentication and pages, read docs/START_HERE_BN.md and docs/ARCHITECTURE_2_1.md.

# EasyRide চালানোর ধাপে ধাপে নির্দেশনা

আপনার original EasyRide-এর ধারণা ধরে এই সংস্করণের নাম **EasyRide Dispatch Lab**। এটি Java 17 + Swing + SQLite + JUnit project। আপনার MIT/MSc course-এর ২০ নম্বরের coursework ও প্রায় ৬০ ঘণ্টার কাজ ধরে scope করেছি; প্রতিষ্ঠানের official rubric পাওয়া যায়নি। এটি কোনো বিশ্ববিদ্যালয়ের অনুমোদিত standard বা নিশ্চিত নম্বরের দাবি নয়।

## ১. প্রথমবার সবচেয়ে সহজে চালানো

1. ZIP-এ right-click → **Extract All** করুন। `EasyRide-Dispatch-Lab` folder খুলুন।
2. Folder-এর ভেতরে `pom.xml`, `src`, `lib`, `dist`, `Run-EasyRide.cmd` আছে কি দেখুন।
3. **JDK 17** ব্যবহার করুন। আপনার computer-এ পাওয়া installation ছিল `C:\Program Files\Java\jdk-17`। অন্য computer-এ path আলাদা হতে পারে।
4. `Run-EasyRide.cmd` double-click করুন। Dashboard খুলবে।
5. Source না বদলালে internet বা Maven ছাড়াই এই prebuilt version চলবে। শুধু Java এবং bundled libraries লাগবে।
6. প্রথমবার `data/easyride.db` তৈরি হবে। App বন্ধ করে আবার খুললেও trip ও wallet থাকবে।

ZIP viewer-এর ভেতর থেকে `.cmd` চালাবেন না। Project-টি writable folder-এ রাখুন। `dist` বা `lib` আলাদা সরাবেন না।

## ২. IntelliJ IDEA-তে project খোলা

1. IntelliJ → **File → Open**। Extract করা folder-এর `pom.xml` নির্বাচন করুন।
2. Maven project হিসেবে খুলুন। Trust prompt থাকলে নিজের এই project-ই খুলছেন নিশ্চিত করুন।
3. **File → Project Structure → Project SDK**-এ JDK 17 নির্বাচন করুন। Language level 17 রাখুন।
4. **Settings → Build, Execution, Deployment → Build Tools → Maven → Runner → JRE**-তেও Project JDK/17 রাখুন। Menu wording IDEA version অনুযায়ী সামান্য বদলাতে পারে।
5. Maven tool window → **Reload All Maven Projects**। প্রথম import-এ internet প্রয়োজন হতে পারে।
6. `src/main/java/easyride/Main.java` খুলুন। `main`-এর পাশে green run icon → **Run Main.main()**।
7. Run configuration-এর **Working directory** হবে extracted project root, অর্থাৎ যেখানে `pom.xml` আছে।
8. `.run/EasyRide.run.xml`-এর saved configuration দেখা গেলে সেটিও ব্যবহার করতে পারবেন। Module-name mismatch হলে Main.java থেকে নতুন configuration বানান।
9. Java পরিবর্তনের পরে Main থেকে run করলে IDEA compile করবে। `.cmd` launcher ব্যবহার করতে হলে আগে `Build-and-Test.cmd` দিয়ে `dist` JAR rebuild করুন।

এই environment-এ source Maven ও JDK দিয়ে build করা হয়েছে; IntelliJ-এর import wizard নিজে click করে যাচাই করা হয়নি।

## ৩. প্রথম demo — BDT ১৮০ trip

1. Customer: **Kanzud (BDT 500.00)**।
2. Pickup: **DU / TSC**; destination: **Dhanmondi 27**।
3. Route distance: **5.00**। এটি operator-entered estimate; map থেকে হিসাব করা নয়।
4. Matching policy: **Nearest pickup**। Rain ও Promo দুটো select করুন।
5. **Preview / rank** চাপুন। Fare হবে `5 × 30 + 50 − 20 = 180 BDT`।
6. Matching lab-এ Rakib/D01 প্রথম হবে; pickup straight-line distance প্রায় **0.296 km**।
7. Policy **Highest rating** করে আবার preview করুন। Sakib/D02 প্রথম হবে; rating **4.9**, pickup প্রায় **2.529 km**।
8. আবার **Nearest pickup** করুন; প্রয়োজন হলে preview করুন; **Book ride** চাপুন। Booking সব input ও availability নতুন করে যাচাই করবে।
9. Trips table-এ REQUESTED trip selected হবে। Drivers ready ৪ থেকে ৩ হবে; wallet এখনও ৫০০।
10. **Start pickup** → EN_ROUTE। তারপর **Complete / pay** → COMPLETED।
11. Wallet হবে **BDT 320.00**, demo revenue **BDT 180.00**, driver আবার available হবে।
12. Complete button disabled থাকবে; service-ও পুনরায় payment প্রত্যাখ্যান করে।
13. **Save receipt** → `exports/receipt-....txt`। **Export all CSV** → `exports/trips-....csv`। Dialog-এ পুরো path পাবেন।
14. App বন্ধ করে একই project folder থেকে আবার চালান; data অক্ষত থাকবে।

প্রথম demo আগে চালানো থাকলে balance ভিন্ন হবে। নতুন demo customer বানিয়ে ৫০০ top-up করুন অথবা নিচের আলাদা demo database ব্যবহার করুন।

## ৪. Cancellation ও validation demo

1. টাকা আছে এমন customer দিয়ে ride book করুন। Pickup শুরু করার আগে **Cancel request** চাপুন।
2. Status CANCELLED হবে, driver release হবে, wallet থেকে কিছু কাটবে না।
3. EN_ROUTE হওয়ার পরে cancellation সমর্থিত নয়—এটি এই project-এর ঘোষিত business rule।
4. Customer **Rafi (BDT 10.00)** দিয়ে ১৮০ টাকার booking চেষ্টা করুন। Insufficient balance দেখাবে; trip তৈরি হবে না।
5. Wallet ledger tab-এ যান, left panel-এ Rafi selected রাখুন, **Top up selected customer** দিয়ে ২০০ দিন। আবার booking করা যাবে।
6. একটি customer-এর active trip থাকা অবস্থায় আবার book করলে error হবে।
7. Distance `-1`, `0`, `abc`, `100.01` বা একই stop দিলে validation error দেখাবে।

Top-up ও payment পুরোপুরি simulation। কোনো bank, bKash/Nagad বা real money account যুক্ত নেই।

## ৫. Customer ও driver যোগ করা

**Wallet ledger → Register customer**: নাম লিখুন। নতুন wallet শূন্য দিয়ে শুরু হবে; top-up করুন। Ledger table-এ সব customer-এর entry আছে; top-up target left-side customer dropdown থেকে নেওয়া হয়।

**Fleet → Register driver**: নাম, rating ০–৫, latitude −৯০ থেকে ৯০, longitude −১৮০ থেকে ১৮০ দিন। Driver immediately available হবে। এই coordinates static fixture; trip শেষে GPS update হয় না।

User login বা role permission নেই। একটি local dispatcher/operator সব demo কাজ করেন।

## ৬. Test ও build

সহজ উপায়: **Build-and-Test.cmd** double-click করুন। Test সফল হলে `dist/easyride-dispatch-lab.jar` নতুন source দিয়ে তৈরি হবে।

PowerShell-এ explicit Java path:

```powershell
.\build.ps1 -JavaHome 'C:\Program Files\Java\jdk-17'
```

Maven installed থাকলে project root-এ:

```text
mvn clean verify
```

IntelliJ Maven tool window-এর Lifecycle থেকে **verify** চালানো যায়। Test class-এ green run icon-ও ব্যবহার করতে পারেন। `ArchitectureTest`-এর working directory project root হতে হবে।

এই delivery-তে **৬৭/৬৭ test পাস, ০ skipped**। এর মধ্যে parameterized test cases-ও গণনা করা হয়েছে; ৬৭টি আলাদা method নয়। Graphical session না থাকলে Swing smoke test explicitly skipped হতে পারে; অন্য tests headless চলবে।

## ৭. Experiment আবার চালানো

```powershell
java -cp "dist/easyride-dispatch-lab.jar;lib/*" easyride.evaluation.MatchingExperiment
```

`evaluation/matching-results.csv` নতুন করে তৈরি হবে। এটি fixed data দিয়ে ৫টি pickup × ২টি fleet scenario × ২টি policy = ২০টি result লেখে। আপনার `data/easyride.db` বদলায় না।

## ৮. আলাদা demo database ও backup

Default data path working directory-এর `data/easyride.db`। নতুন clean demo dataset চাইলে পুরোনো file মুছতে হবে না:

```powershell
java -Deasyride.db=data/presentation-demo.db -cp "dist/easyride-dispatch-lab.jar;lib/*" easyride.Main
```

একই filename আবার দিলে সেই saved data খুলবে। নতুন filename দিলে fresh seed তৈরি হবে। Backup করতে সব EasyRide window বন্ধ করুন, তারপর database file copy করুন। চালু database copy করা recommended নয়।

## ৯. সাধারণ সমস্যা

| সমস্যা | করণীয় |
|---|---|
| `UnsupportedClassVersionError` | Java 8/11 চালু আছে; JDK 17 বা newer নির্বাচন করুন। |
| `java is not recognized` | JDK install/select করে JAVA_HOME দিন অথবা IntelliJ Main থেকে run করুন। |
| `ClassNotFoundException: org.sqlite.JDBC` / no suitable driver | পুরো ZIP extract হয়েছে ও `lib/*.jar` একই folder tree-তে আছে নিশ্চিত করুন; launcher ব্যবহার করুন। |
| Maven dependencies লাল | Maven reload করুন; first import-এর network/proxy দেখুন। Demo চালাতে offline launcher ব্যবহার করতে পারেন। |
| Script execution blocked | IntelliJ/Maven দিয়ে build করুন; `.cmd` wrapper process-scoped policy ব্যবহার করে, organisation policy override করতে পারে না। |
| Database locked | একই database অন্য tool-এ edit হচ্ছে কি দেখুন; transaction শেষ হলে Refresh/retry করুন। |
| Permission denied on data/export | Project writable folder-এ extract করুন। |
| Source বদলালেও launcher-এ পুরোনো app | `Build-and-Test.cmd` দিয়ে dist rebuild করুন। |
| Small display-এ form নিচে দেখা যাচ্ছে না | Left booking panel scroll করুন; window maximise করুন। |
| Test-এ AST/compiler error | JRE নয়, full JDK ব্যবহার করুন এবং root working directory রাখুন। |

## ১০. কোন guide কখন পড়বেন

1. `02_REVIEW_AND_CHANGES_BN.md` — আপনার project-এর মান ও কী বদলেছে।
2. `03_ARCHITECTURE.md` — package flow, SOLID, transaction ও schema।
3. `04_PROJECT_REPORT.md` — English report foundation ও measured comparison।
4. `05_PRESENTATION_AND_VIVA_BN.md` — কেন project করবেন, demo narration, viva।
5. `06_60_HOUR_PLAN_BN.md` — ৬০ দিনের learning/customisation plan।
6. `07_ACCEPTANCE_TESTS.md` — আপনার computer-এ final manual checks।

নিজের নাম, ID, course title, supervisor/rubric অনুযায়ী report সাজাবেন। Code বুঝে এবং নিজের পরিবর্তন ব্যাখ্যা করতে পারার পর submission করবেন।
