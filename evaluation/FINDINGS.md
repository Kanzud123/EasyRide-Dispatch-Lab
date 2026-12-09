# Controlled matching comparison

Five fixed Dhaka pickup coordinates, four static fictional/demo drivers, two availability scenarios and two policies.
Each row is one deterministic ranking result. The 20 rows are not independent real-world observations.
No randomization, latency measurement, traffic or satisfaction data is involved.

| Fleet scenario | Policy | Mean pickup km | Mean rating |
|---|---|---:|---:|
| All available | Nearest pickup | 0.620 | 4.72 |
| All available | Highest rating | 2.065 | 4.90 |
| D01 busy | Nearest pickup | 1.328 | 4.84 |
| D01 busy | Highest rating | 2.065 | 4.90 |

At TSC with all drivers available, nearest chooses D01 at 0.296032 km and rating 4.6;
highest rating chooses D02 at 2.528954 km and rating 4.9. The latter has a 2.232922 km longer straight-line pickup distance.
At Farmgate both choose D02. Once D01 is busy, both policies exclude it, and their TSC/Shahbag choices converge to D02.

These results demonstrate the intended policy trade-off and availability filtering. They do not establish which policy is
best for passengers, real travel time, fairness, safety, business viability or large fleets. A field study would require
real stakeholder requirements, ethical data collection, road/traffic data and a pre-specified evaluation method.

Reproduce from project root:

```text
java -cp "dist/easyride-dispatch-lab.jar;lib/*" easyride.evaluation.MatchingExperiment
```

The experiment has its own immutable fixture list and does not read or change the interactive app database.
If you change app seed data, update or deliberately retain the experiment fixtures and explain the choice.
