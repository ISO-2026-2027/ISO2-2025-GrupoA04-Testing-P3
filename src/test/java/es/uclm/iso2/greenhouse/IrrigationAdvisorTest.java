package es.uclm.iso2.greenhouse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests of the business rules (IrrigationAdvisor.recommend).
 * Each row of the CSV is one test case of the test design (TC-01 to TC-25).
 */
class IrrigationAdvisorTest {

    private final IrrigationAdvisor advisor = new IrrigationAdvisor();

    @ParameterizedTest(name = "{0}: moisture={1}, temp={2}, rain={3}, time={4} -> {5}")
    @CsvSource({
            // id,   moisture, temp, rain,  time,  expected
            "TC-01,  15,       30,   false, 10:00, HEAVY_WATERING",
            "TC-02,  19.9,     30,   false, 10:00, HEAVY_WATERING",
            "TC-03,  20,       30,   false, 10:00, LIGHT_WATERING",
            "TC-04,  40,       30,   false, 10:00, LIGHT_WATERING",
            "TC-05,  40.1,     30,   false, 10:00, NO_ACTION",
            "TC-06,  30,       25,   false, 10:00, NO_ACTION",
            "TC-07,  30,       25.1, false, 10:00, LIGHT_WATERING",
            "TC-08,  30,       20,   true,  10:00, DO_NOT_WATER",
            "TC-09,  39.9,     30,   true,  10:00, DO_NOT_WATER",
            "TC-10,  40,       30,   true,  10:00, NO_ACTION",
            "TC-11,  70,       2,    false, 10:00, EMERGENCY_DRAINAGE",
            "TC-12,  60,       2,    false, 10:00, NO_ACTION",
            "TC-13,  60.1,     4.9,  false, 10:00, EMERGENCY_DRAINAGE",
            "TC-14,  70,       5,    false, 10:00, NO_ACTION",
            "TC-15,  70,       2,    true,  13:00, EMERGENCY_DRAINAGE",
            "TC-16,  15,       30,   false, 11:59, HEAVY_WATERING",
            "TC-17,  15,       30,   false, 12:00, POSTPONE_WATERING",
            "TC-18,  30,       30,   false, 15:59, POSTPONE_WATERING",
            "TC-19,  15,       30,   false, 16:00, HEAVY_WATERING",
            "TC-20,  9.9,      30,   false, 13:00, CRITICAL_WATERING",
            "TC-21,  10,       30,   false, 13:00, POSTPONE_WATERING",
            "TC-22,  5,        30,   true,  13:00, DO_NOT_WATER",
            "TC-23,  5,        10,   false, 13:00, NO_ACTION",
            "TC-24,  0,        30,   false, 13:00, CRITICAL_WATERING",
            "TC-25,  50,       30,   false, 10:00, NO_ACTION"
    })
    void recommendsTheExpectedAction(String id, double moisture, double temperature,
                                     boolean rain, String time, IrrigationRecommendation expected) {
        GreenhouseConditions conditions =
                new GreenhouseConditions(moisture, temperature, rain, LocalTime.parse(time));

        assertEquals(expected, advisor.recommend(conditions), id);
    }

    @Test
    void tc26_nullConditionsThrowsException() {
        assertThrows(NullPointerException.class, () -> advisor.recommend(null));
    }
}
