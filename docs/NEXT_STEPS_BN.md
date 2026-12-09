# এরপর কোন update সবচেয়ে কাজে দেবে?

এই release-এ login/logout ও আলাদা linked pages যোগ হয়েছে। Company employee transport project হিসেবে এখন সবচেয়ে বেশি value দেবে নিচের কাজগুলো।

| Priority | পরের feature | বাস্তব সুবিধা | কী দিয়ে যাচাই করবেন |
|---|---|---|---|
| ১ | Employee ID এবং department | সাধারণ customer record-কে company employee profile-এ রূপ দেবে | Duplicate ID, missing department ও profile update tests |
| ২ | Employee / dispatcher / admin roles | Employee নিজের trip দেখবে; dispatcher allocation করবে; admin account manage করবে | অন্য employee-এর data access ও unauthorized action rejection tests |
| ৩ | Trip approval | Official travel request approve/reject করার company workflow | Pending, approved, rejected state transitions; unauthorized approval |
| ৪ | Monthly/department expense report | Finance team approved travel cost review করতে পারবে | Completed charges থেকে সঠিক totals, date/department filters |
| ৫ | Map with pickup/drop-off pins | Journey বোঝা ও location selection সহজ হবে | Coordinates, missing network ও route-provider failure handling |

আমার পরামর্শ: **Employee profile + roles + approval** আগে নিন। এগুলো project-এর corporate purpose সবচেয়ে পরিষ্কার করে। এরপর expense report; তারপর basic map।
Supervisor map-কে core requirement করলে priority বদলাতে পারেন।

## Map-এর scope আলাদা করে ঠিক করুন

প্রথম increment হতে পারে location pins এবং route view। Road-distance/ETA আলাদা integration; live moving-driver GPS আরও আলাদা কাজ।
API key, quota/cost, attribution ও internet failure বিবেচনা করুন। Maps না থাকলেও demo চালানোর fallback রাখুন।

## Login-এর পরের উন্নতি

এখন এক local dispatcher account। পরবর্তী increment-এ password change এবং admin-managed accounts যুক্ত করতে পারেন।
Multiple roles যোগ করলে শুধু buttons hide করলে হবে না; service/repository-তেও permission ও data ownership enforce করতে হবে।
Employee-রা নিজেদের device থেকে ব্যবহার করলে client/server API দরকার হবে; বর্তমান Swing desktop-কে তখন operator client হিসেবে রাখা যেতে পারে।

## MSc/CV-তে কী দেখাবেন

- একটি নির্দিষ্ট company workflow এবং তার requirements।
- Booking, matching, fare, approval/permission-এর মতো rules-এর পরিষ্কার design।
- Transaction ও database constraint দিয়ে data consistency।
- Authentication/authorization boundary এবং meaningful failure tests।
- নিজের design choice, extension example, test results, runnable package এবং demo।

শুধু feature বা class-এর সংখ্যা বাড়ানো standard হওয়ার মানদণ্ড নয়। একটি complete workflow সঠিকভাবে চলে এবং আপনি design ব্যাখ্যা করতে পারেন—এটাই শক্ত evidence।

## Scope ধরে রাখুন

এখনই microservices, Kubernetes, AI matching বা real payment gateway যোগ করার প্রয়োজন নেই। পরের একটি feature বেছে requirement, implementation,
failure cases ও testsসহ শেষ করুন। পুরোনো behavior ঠিক আছে কি না regression tests দিয়ে দেখুন।
