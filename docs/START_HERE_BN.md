# EasyRide 2.1: Login এবং আলাদা linked pages

এই version-এ আপনার চাওয়া **login/logout এবং আলাদা Booking, Trips & History, Matching Lab, Wallet ও Fleet pages** যোগ হয়েছে।
Java/Swing ও IntelliJ workflow বজায় আছে। এটি একই application window-এর মধ্যে sidebar দিয়ে যুক্ত পৃথক pages; প্রতিটি page-এর আলাদা UI class আছে।

## ১. প্রথমবার চালানো

1. `EasyRide-Dispatch-Lab-2.1.0.zip` সম্পূর্ণ extract করুন।
2. JDK 17 নির্বাচন করুন। Extracted folder-এ `Run-EasyRide.cmd` double-click করুন।
3. **Create a new account** পেজে Rider, Driver বা Dispatcher বেছে নিজের নাম ও ইউজারনেম দিন। ড্রাইভারের জন্য শুরুর স্টপও নির্বাচন করুন।
4. Username: ৩–৪০টি letter/digit/dot/underscore/hyphen। Password বা passphrase: ১২–১২৮ characters।
5. Password আবার লিখে **Create account** চাপুন।
6. ড্রাইভার হলে **Driver sign in** ব্যবহার করুন। Rider ও Dispatcher লগইন করেন **Sign in** থেকে।

কোনো default username/password দেওয়া নেই। Screenshot বা test source-এর account শুধু test fixture। নিজের account তৈরি করবেন।
Dispatcher login account এবং Booking-এর employee/customer records আলাদা জিনিস।

## ২. Login ও logout

- পরেরবার app চালালে সরাসরি **Welcome back / Sign in** page পাবেন।
- Password input masked থাকে। Database-এ password-এর salted hash রাখা হয়, plaintext password নয়।
- পাঁচবার ভুল login হলে ৩০ সেকেন্ড অপেক্ষা করতে হবে।
- উপরের **Log out** চাপলে session বাতিল হবে এবং signed-out message-সহ login page ফিরে আসবে।
- আগের booking/history screen বন্ধ হবে। আবার login করলে নতুন session দিয়ে নতুন workspace খুলবে; saved database records থাকবে।
- চলমান save শেষ হওয়া পর্যন্ত navigation/logout controls disabled থাকে, যাতে মাঝপথে অস্পষ্ট ফল না হয়।

ড্রাইভার নিজের জন্য নির্ধারিত ট্রিপ দেখতে ও গ্রহণ করতে পারেন। যাত্রী নিজের ট্রিপ রিকোয়েস্ট করেন এবং যাত্রা শেষে পেমেন্ট করেন।

## ৩. Pages কীভাবে linked

| Page | কী করবেন | অন্য page-এর সঙ্গে যোগসূত্র |
|---|---|---|
| Overview | Ready drivers, active/completed trips, demo charges দেখবেন | Create a booking / Open trip history shortcut |
| Book a ride | Employee, route, km, policy ও fare options দেবেন | Compare drivers একই request নিয়ে Matching Lab খুলবে |
| Matching lab | Nearest এবং Highest rating তুলনা করবেন | Use policy in booking নির্বাচিত policy নিয়ে Booking-এ ফেরাবে |
| Trips & history | ড্রাইভার রিকোয়েস্ট গ্রহণ করেন। যাত্রী অপেক্ষার সময় বাতিল করতে পারেন অথবা যাত্রা শেষে পেমেন্ট করেন। | বুকিংয়ের পর ট্রিপটি এখানে খুলবে |
| Wallet & employees | Employee register ও demo credit top-up | Balance সব pages-এ update হবে; Book for this employee shortcut আছে |
| Fleet | ড্রাইভার নিবন্ধন ও লগইন তৈরি | লগইন আছে এবং ফ্রি আছেন এমন ড্রাইভার নতুন রিকোয়েস্ট পাবেন |

প্রতিটি page-এ প্রয়োজনীয় controls সেই page-এই আছে। যেমন wallet-এর employee selection করতে Booking page-এর ওপর নির্ভর করতে হয় না।

## ৪. রিকোয়েস্ট পাঠানো ও গ্রহণ করা

1. নতুন ড্রাইভারের জন্য **Driver sign in → Create driver account** খুলুন। নাম, ইউজারনেম, পাসওয়ার্ড ও শুরুর স্টপ দিয়ে অ্যাকাউন্ট তৈরি করুন।
2. ড্রাইভার আগে থেকেই ফ্লিটে থাকলে Dispatcher হিসেবে **Fleet** খুলে তাঁর সারিটি নির্বাচন করুন। ইউজারনেম ও পাসওয়ার্ড দিয়ে **Create driver login** চাপুন। এতে আগের ট্রিপও তাঁর অ্যাকাউন্টে দেখা যাবে।
3. Rider হিসেবে লগইন করে **Book a ride** থেকে পিকআপ ও গন্তব্য বেছে **Book ride** চাপুন। ট্রিপের অবস্থা হবে `REQUESTED`। এখানে নির্ধারিত ড্রাইভারের নামও দেখা যাবে।
4. সেই ড্রাইভারের অ্যাকাউন্টে **Driver sign in** দিয়ে ঢুকুন। **Trips & history** থেকে রিকোয়েস্টটি বেছে **Accept trip** চাপুন। ড্রাইভার পিকআপের পথে রওনা হলে ট্রিপের অবস্থা দেখাবে `EN_ROUTE`।
5. যাত্রা শেষে Rider অ্যাকাউন্ট থেকে **Complete / pay** চাপুন। একই ডেটাবেস দিয়ে দুটি উইন্ডো চালালে অন্য উইন্ডোর পরিবর্তন দেখতে **Refresh data** চাপুন।

## ৫. IntelliJ IDEA

1. Extracted folder-এর `pom.xml` Maven project হিসেবে খুলুন।
2. Project SDK এবং Maven Runner JRE হিসেবে JDK 17 দিন।
3. Maven reload করুন। প্রথম dependency import-এ internet লাগতে পারে।
4. `easyride.Main` থেকে run করুন। Working directory হবে যেখানে `pom.xml` আছে।
5. Source বদলে launcher দিয়ে চালাতে চাইলে আগে **Build-and-Test.cmd** run করুন।

```powershell
.\build.ps1 -JavaHome 'C:\Program Files\Java\jdk-17'
```

Source ও JAR দুটোই আছে। Offline build-এর libraries ZIP-এ রাখা আছে। IntelliJ-এর import wizard এই environment-এ click করে পরীক্ষা করা হয়নি; Maven এবং offline source build পরীক্ষা করা হয়েছে।

## ৬. আপনার পুরোনো saved data রাখা

1. পুরোনো EasyRide app বন্ধ করুন।
2. পুরোনো `data/easyride.db` file-এর backup রাখুন।
3. নতুন project folder-এর `data/` folder-এ সেই বন্ধ database-এর copy দিন।
4. নতুন app চালান। আগের trip, wallet ও ledger রেখে schema upgrade হবে।
5. আগের অ্যাকাউন্ট দিয়ে লগইন করুন। পুরোনো রিকোয়েস্টের ড্রাইভারের লগইন তৈরি করতে Dispatcher হিসেবে **Fleet** খুলুন।

এই delivery-তে আপনার ব্যক্তিগত database দেওয়া হয়নি। Migration test একটি version-1 fixture database দিয়ে করা হয়েছে। Upgrade করা database পুরোনো v2.0 দিয়ে খুলবেন না; পুরোনো version চালাতে backup copy ব্যবহার করুন।

আলাদা fresh practice database:

```powershell
java -Deasyride.db=data/practice.db -cp "dist/easyride-dispatch-lab.jar;lib/*" easyride.Main
```

## ৭. কী অপরিবর্তিত রাখা হয়েছে

Java 17, Swing, Strategy/Decorator/State, fare policy, trip rules, exact-money wallet, SQLite transactions, duplicate-booking/payment protection ও Java syntax guard।
নিজস্ব Java source-এ `if/else`, ternary ও switch নেই। Logical predicates, validation ও library decisions অবশ্যই আছে; syntax restriction-কে একা code quality-এর প্রমাণ বলা হচ্ছে না।

## ৮. নিজের computer-এ final check

- First-run account, wrong password, correct login এবং logout পরীক্ষা করুন।
- Booking থেকে Matching Lab ও আবার Booking-এ ফিরুন।
- Rider থেকে রিকোয়েস্ট পাঠিয়ে নির্ধারিত Driver অ্যাকাউন্ট থেকে গ্রহণ করুন।
- App বন্ধ করে আবার login করুন; history থাকে কি না দেখুন।
- ছোট screen-এ maximise করে controls readable কি না দেখুন।
- `Build-and-Test.cmd` দিয়ে টেস্ট চালান।

লগইন ও ট্রিপের তথ্য এই কম্পিউটারের SQLite ডেটাবেসে থাকে।
