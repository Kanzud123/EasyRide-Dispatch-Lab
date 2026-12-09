> Historical v2.0 document. For the current authentication and pages, read docs/START_HERE_BN.md and docs/ARCHITECTURE_2_1.md.

# ৬০ দিন × প্রায় ১ ঘণ্টার বাস্তব plan

এই ZIP-এ complete reference implementation আছে। নিচের ৬০ ঘণ্টা আপনার **বোঝা, নিজের justified পরিবর্তন, পরীক্ষা, report ও presentation প্রস্তুতির পরিকল্পনা**—এই code তৈরি করতে ঠিক ৬০ ঘণ্টা লেগেছে এমন দাবি নয়। নতুন করে সব feature লিখতে কত সময় লাগবে তা আপনার অভিজ্ঞতার ওপর নির্ভর করবে।

প্রতিদিন: ১০ মিনিট আগের কাজ review, ৪০ মিনিট focused work, ১০ মিনিট notes ও Git commit। বড় feature যোগ না করে দিনে একটি observable outcome রাখুন। প্রথম ৮ সপ্তাহ × ৭ দিন = ৫৬ ঘণ্টা; শেষ ৪ দিন buffer = মোট ৬০ ঘণ্টা।

| দিন | Focus | ১ ঘণ্টার কাজ / deliverable |
|---:|---|---|
| 1 | Scope ও baseline | Original app চালান; limitations লিখুন |
| 2 | Scope ও baseline | সব original class-এর responsibility লিখুন |
| 3 | Scope ও baseline | Course rubric সংগ্রহ/নিজের objective লিখুন |
| 4 | Scope ও baseline | Updated app-এ complete demo চালান |
| 5 | Scope ও baseline | Java record, enum ও Optional revise করুন |
| 6 | Scope ও baseline | Maven/JDK/working directory বুঝুন |
| 7 | Scope ও baseline | ২ মিনিটে project purpose বলুন |
| 8 | Domain ও policy | Money ও poisha calculation trace করুন |
| 9 | Domain ও policy | GeoPoint ও Haversine example হাতে মিলান |
| 10 | Domain ও policy | Nearest strategy ও tie-break trace করুন |
| 11 | Domain ও policy | Highest-rating strategy compare করুন |
| 12 | Domain ও policy | Base fare ও decorator order বুঝুন |
| 13 | Domain ও policy | Promo cap ও invalid input tests পড়ুন |
| 14 | Domain ও policy | নিজে ৩টি নতুন scenario চালিয়ে notes নিন |
| 15 | Lifecycle ও service | Requested/EnRoute/Terminal states আঁকুন |
| 16 | Lifecycle ও service | ১২টি state-action combination লিখুন |
| 17 | Lifecycle ও service | RideService.book line-by-line trace করুন |
| 18 | Lifecycle ও service | START ও CANCEL flow explain করুন |
| 19 | Lifecycle ও service | COMPLETE ও ledger flow trace করুন |
| 20 | Lifecycle ও service | Customer/driver registration validate করুন |
| 21 | Lifecycle ও service | একটি invalid-transition test নিজে লিখে run করুন |
| 22 | Database ও integrity | Schema tables ও foreign keys আঁকুন |
| 23 | Database ও integrity | Integer balance ও signed ledger বুঝুন |
| 24 | Database ও integrity | Partial unique index demo বুঝুন |
| 25 | Database ও integrity | IMMEDIATE transaction ও busy timeout পড়ুন |
| 26 | Database ও integrity | Rollback test breakpoint দিয়ে trace করুন |
| 27 | Database ও integrity | Restart persistence verify করুন |
| 28 | Database ও integrity | Two-connection race tests explain করুন |
| 29 | UI ও নিজের change | Swing EDT ও SwingWorker flow পড়ুন |
| 30 | UI ও নিজের change | Selection/render/history flow বুঝুন |
| 31 | UI ও নিজের change | Search/filter/sort/receipt demo চালান |
| 32 | UI ও নিজের change | একটি ছোট নিজের improvement-এর requirement লিখুন |
| 33 | UI ও নিজের change | Improvement implement করুন (১ম অংশ) |
| 34 | UI ও নিজের change | Improvement implement করুন (২য় অংশ) |
| 35 | UI ও নিজের change | নতুন behavior-এর meaningful tests যোগ করুন |
| 36 | Testing ও evaluation | সব tests run; case categories লিখুন |
| 37 | Testing ও evaluation | AST guard positive-control test বুঝুন |
| 38 | Testing ও evaluation | Boundary/empty/no-driver scenarios চালান |
| 39 | Testing ও evaluation | Policy experiment ২০ rows regenerate করুন |
| 40 | Testing ও evaluation | Distance ও rating means verify করুন |
| 41 | Testing ও evaluation | নিজের change-এর before/after ফল লিখুন |
| 42 | Testing ও evaluation | Evidence captures ও test summary update করুন |
| 43 | Report ও presentation | Report introduction/objectives নিজের ভাষায় লিখুন |
| 44 | Report ও presentation | Requirements/scope/limitations final করুন |
| 45 | Report ও presentation | Architecture ও database diagram explain করুন |
| 46 | Report ও presentation | Results discussion ও threats to validity লিখুন |
| 47 | Report ও presentation | ৮-slide presentation নিজে সাজান |
| 48 | Report ও presentation | Demo script ৭ মিনিটে rehearse করুন |
| 49 | Report ও presentation | Viva questions বন্ধুর সঙ্গে practice করুন |
| 50 | Verification ও delivery | Fresh folder-এ ZIP extract/run test করুন |
| 51 | Verification ও delivery | IntelliJ import ও source run করুন |
| 52 | Verification ও delivery | Complete/cancel/restart manual acceptance করুন |
| 53 | Verification ও delivery | Report grammar, labels ও formulas review করুন |
| 54 | Verification ও delivery | নিজের contribution ও attribution স্পষ্ট করুন |
| 55 | Verification ও delivery | Final build/test, clean package তৈরি করুন |
| 56 | Verification ও delivery | Full mock presentation ও প্রশ্নোত্তর দিন |
| 57 | Buffer | সবচেয়ে জরুরি remaining bug fix ও targeted retest |
| 58 | Buffer | Backup machine/USB-তে offline demo প্রস্তুত |
| 59 | Buffer | Viva-র দুর্বল topic revise; code না দেখে architecture বলুন |
| 60 | Buffer | Final submission package ও backup যাচাই; rest/rehearsal |

## আটটি checkpoint

দিন ৭: purpose ও scope পরিষ্কার। দিন ১৪: fare/matching explain করতে পারেন। দিন ২১: lifecycle trace পারেন। দিন ২৮: transaction explain পারেন। দিন ৩৫: নিজের ছোট change ও test আছে। দিন ৪২: measured evaluation আছে। দিন ৪৯: report/slides draft আছে। দিন ৫৬: clean package verified।

## Scope control

সবচেয়ে ভালো optional change: **maximum pickup radius filter**, কারণ একই strategy interface ও no-driver case কাজে লাগবে। Radius-এর invalid value, exact boundary, empty result ও policy-ranking interaction test করুন। শুধু feature count বাড়াতে login/payment/maps যোগ করবেন না।

সময় কমে গেলে নিজের extra feature বাদ দিয়ে core understanding, run reliability ও report শেষ করুন। শিক্ষক নতুন requirement দিলে আগে existing priority থেকে কী বাদ দেবেন তা ঠিক করুন।
