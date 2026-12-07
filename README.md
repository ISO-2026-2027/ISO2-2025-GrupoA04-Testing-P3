# Project_3_Source – Greenhouse Irrigation Advisor

Production code (Step 1) of Problem 3 for the Software Engineering 2 testing assignment.
Given the soil moisture, the temperature, the rain forecast and the time of day, the
application recommends an irrigation action.

## Toolchain
Java 26.0.1 and Maven 3.10.1.

## Design
All classes are in the package `es.uclm.iso2.greenhouse`:

| Class | Responsibility |
|---|---|
| `GreenhouseConditions` | Holds the input data. Validates it in the constructor and only exposes getters. |
| `IrrigationRecommendation` | Enum with the possible results. |
| `IrrigationAdvisor` | Business logic: `recommend(GreenhouseConditions)` returns the recommendation. No input/output. |
| `GreenhouseApp` | Console interface: reads the input, calls the advisor and prints the result. No business rules. |

The current time is passed as input (`LocalTime`), so the result never depends on the system clock.

## Business rules
1. Moisture < 20 %, temperature > 25 °C, no rain → **Heavy Watering**
2. Moisture 20–40 %, temperature > 25 °C, no rain → **Light Watering**
3. Moisture < 40 % and rain forecast → **Do Not Water**
4. Moisture > 60 % and temperature < 5 °C → **Emergency Drainage**
5. Between 12:00 and 16:00, standard watering is postponed (**Postpone Watering**), unless moisture < 10 % → **Critical Watering**

## Assumptions
- The 20–40 % interval includes both limits; Heavy Watering is strictly below 20 %.
- Other comparisons are strict as written: > 25 °C, < 5 °C, < 40 %, > 60 %, < 10 %.
- Peak hours are from 12:00 (included) to 16:00 (not included): at 12:00 watering is postponed, at 16:00 it is not.
- "Rain within 24 hours" and "imminent rain" are the same input.
- Priority (first match wins): Emergency Drainage → Do Not Water → standard watering → No Action.
  Emergency Drainage (> 60 %) and Do Not Water (< 40 %) can never apply at the same time.
- Critical Watering is the exception to postponing a standard watering cycle, so it only applies when
  rules 1 or 2 would apply (hot and no rain). With rain forecast, Do Not Water has priority.
- If no rule applies, the result is **No Action**.
- Moisture must be between 0 and 100; temperature must be a number; time must use the HH:mm format.
  Invalid values throw `IllegalArgumentException` (or `NullPointerException` for a null time or null conditions).

## Build and run
```
mvn clean package
java -cp target/classes es.uclm.iso2.greenhouse.GreenhouseApp
```

Example session:
```
=== Greenhouse irrigation advisor ===
Soil moisture (%): 15
Temperature (°C): 30
Rain forecast in the next 24 hours (yes/no): no
Current time (HH:mm): 10:30
Recommendation: Heavy Watering
```

## Testing stage (Step 3)

Implemented by pair **P2** on the `hotfix` branch (branched from `develop`), from the test design
of pair **P1** in `docs/ISO2-2025-GrupoA04-Testing-P3.pdf` (see also
`docs/P3-pruebas-a-mano.txt`).

### Test suite

| Test class | Executions | Content |
|---|---|---|
| `IrrigationAdvisorTest` | 105 | 72 pairwise rows (P01–P72), 32 manual rows (M01–M34 without M13 and M24, already covered by P68 and P48) and the null input of the advisor. |
| `GreenhouseConditionsTest` | 12 | Constructor validations (NaN, infinities, moisture out of range, null time) and the getters. |
| `GreenhouseAppTest` | 10 | Console sessions C01–C10: valid recommendation, `YES` with spaces, invalid rain answer, invalid times, non numeric values and out of range moisture. |
| **Total** | **127** | All of them pass. |

The 127 executions match the count of the test design: 104 recommendations + 1 null input +
12 constructor/getter checks + 10 console checks.

### Coverage

`mvn clean verify` runs the tests, generates the reports and fails the build if the line coverage
of the bundle drops below 80 % (`jacoco:check`), as required by the assignment (ET.02.00, step 3).

| Class | Instructions | Branches | Lines |
|---|---|---|---|
| `GreenhouseApp` | 107/107 | 4/4 | 31/31 |
| `IrrigationAdvisor` | 88/88 | 24/24 | 21/21 |
| `GreenhouseConditions` | 54/54 | 8/8 | 14/14 |
| `IrrigationRecommendation` | 63/63 | – | 12/12 |
| **Total** | **312/312 (100 %)** | **36/36 (100 %)** | **78/78 (100 %)** |

The decision coverage and the MC/DC independence pairs of section 9 of the test design are
implemented in `IrrigationAdvisorTest` with the rows M01–M34.

### Reports

The generated reports are committed as evidence in `docs/reports/`:

- `docs/reports/surefire/` – Surefire summaries (`*.txt`) and JUnit XML reports (`*.xml`).
- `docs/reports/jacoco/index.html` – JaCoCo HTML report (open `index.html` in a browser);
  `docs/reports/jacoco/jacoco.csv` has the coverage of every class.

### Running the tests

```
mvn clean verify
```

The build needs a JDK 26 or later, because `pom.xml` sets `maven.compiler.release` to 26.
With an older JDK the same sources can be verified overriding the property, without touching the
`pom.xml`:

```
mvn clean verify -Dmaven.compiler.release=25
```

