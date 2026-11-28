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

## Preparing for the testing stage
`pom.xml` already includes JUnit Jupiter (test scope), the Surefire plugin and the JaCoCo plugin.
The folder `src/test/java` is empty, so **no Surefire or JaCoCo reports have been generated yet**.
Once the tests are added, `mvn clean verify` creates `target/surefire-reports/` and `target/site/jacoco/index.html`.
