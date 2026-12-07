package es.uclm.iso2.greenhouse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests of the business rules of {@link IrrigationAdvisor#recommend(GreenhouseConditions)}.
 *
 * <p>Implementation of the test design of pair P1
 * ({@code docs/P3-pruebas-a-mano.txt}, sections 6, 7, 8 and 9 of ET.02.01):
 *
 * <ul>
 *   <li>72 pairwise rows (P01-P72) that cover every pair of values of the four
 *       columns (moisture, temperature, rain, time).</li>
 *   <li>32 manual rows (M01-M34 without M13 and M24) for boundary values,
 *       decision coverage and MC/DC independence pairs.</li>
 *   <li>1 test for the null input of the advisor.</li>
 * </ul>
 *
 * <p>Total: 105 executions. M13 and M24 are not repeated because they are
 * already covered by P68 and P48 respectively.
 */
class IrrigationAdvisorTest {

    private final IrrigationAdvisor advisor = new IrrigationAdvisor();

    @ParameterizedTest(name = "{0}: moisture={1} %, temperature={2} C, rain={3}, time={4} -> {5}")
    @CsvSource({
            // Pairwise table (P01-P72): every pair of values of two columns is covered.
            "P01, 9, 4, false, 11:59, NO_ACTION",
            "P08, 10, 5, true, 12:01, DO_NOT_WATER",
            "P15, 11, 6, false, 16:00, NO_ACTION",
            "P22, 19, 24, true, 11:59, DO_NOT_WATER",
            "P29, 20, 25, false, 12:01, NO_ACTION",
            "P36, 21, 26, true, 16:00, DO_NOT_WATER",
            "P38, 39, 5, false, 12:00, NO_ACTION",
            "P45, 40, 6, true, 15:59, NO_ACTION",
            "P52, 41, 24, false, 16:01, NO_ACTION",
            "P59, 59, 25, true, 12:00, NO_ACTION",
            "P66, 60, 26, false, 15:59, NO_ACTION",
            "P67, 61, 4, true, 16:01, EMERGENCY_DRAINAGE",
            "P02, 9, 5, true, 12:00, DO_NOT_WATER",
            "P03, 9, 6, false, 12:01, NO_ACTION",
            "P04, 9, 24, true, 15:59, DO_NOT_WATER",
            "P05, 9, 25, false, 16:00, NO_ACTION",
            "P06, 9, 26, true, 16:01, DO_NOT_WATER",
            "P07, 10, 4, false, 12:00, NO_ACTION",
            "P09, 10, 6, false, 15:59, NO_ACTION",
            "P10, 10, 24, true, 16:00, DO_NOT_WATER",
            "P11, 10, 25, false, 16:01, NO_ACTION",
            "P12, 10, 26, true, 11:59, DO_NOT_WATER",
            "P13, 11, 4, false, 12:01, NO_ACTION",
            "P14, 11, 5, true, 15:59, DO_NOT_WATER",
            "P16, 11, 24, true, 16:01, DO_NOT_WATER",
            "P17, 11, 25, false, 11:59, NO_ACTION",
            "P18, 11, 26, true, 12:00, DO_NOT_WATER",
            "P19, 19, 4, false, 15:59, NO_ACTION",
            "P20, 19, 5, true, 16:00, DO_NOT_WATER",
            "P21, 19, 6, false, 16:01, NO_ACTION",
            "P23, 19, 25, false, 12:00, NO_ACTION",
            "P24, 19, 26, true, 12:01, DO_NOT_WATER",
            "P25, 20, 4, false, 16:00, NO_ACTION",
            "P26, 20, 5, true, 16:01, DO_NOT_WATER",
            "P27, 20, 6, false, 11:59, NO_ACTION",
            "P28, 20, 24, true, 12:00, DO_NOT_WATER",
            "P30, 20, 26, true, 15:59, DO_NOT_WATER",
            "P31, 21, 4, false, 16:01, NO_ACTION",
            "P32, 21, 5, true, 11:59, DO_NOT_WATER",
            "P33, 21, 6, false, 12:00, NO_ACTION",
            "P34, 21, 24, true, 12:01, DO_NOT_WATER",
            "P35, 21, 25, false, 15:59, NO_ACTION",
            "P37, 39, 4, true, 11:59, DO_NOT_WATER",
            "P39, 39, 6, true, 12:01, DO_NOT_WATER",
            "P40, 39, 24, false, 15:59, NO_ACTION",
            "P41, 39, 25, true, 16:00, DO_NOT_WATER",
            "P42, 39, 26, false, 16:01, LIGHT_WATERING",
            "P43, 40, 4, true, 12:00, NO_ACTION",
            "P44, 40, 5, false, 12:01, NO_ACTION",
            "P46, 40, 24, false, 16:00, NO_ACTION",
            "P47, 40, 25, true, 16:01, NO_ACTION",
            "P48, 40, 26, false, 11:59, LIGHT_WATERING",
            "P49, 41, 4, true, 12:01, NO_ACTION",
            "P50, 41, 5, false, 15:59, NO_ACTION",
            "P51, 41, 6, true, 16:00, NO_ACTION",
            "P53, 41, 25, true, 11:59, NO_ACTION",
            "P54, 41, 26, false, 12:00, NO_ACTION",
            "P55, 59, 4, true, 15:59, NO_ACTION",
            "P56, 59, 5, false, 16:00, NO_ACTION",
            "P57, 59, 6, true, 16:01, NO_ACTION",
            "P58, 59, 24, false, 11:59, NO_ACTION",
            "P60, 59, 26, false, 12:01, NO_ACTION",
            "P61, 60, 4, true, 16:00, NO_ACTION",
            "P62, 60, 5, false, 16:01, NO_ACTION",
            "P63, 60, 6, true, 11:59, NO_ACTION",
            "P64, 60, 24, false, 12:00, NO_ACTION",
            "P65, 60, 25, true, 12:01, NO_ACTION",
            "P68, 61, 5, false, 11:59, NO_ACTION",
            "P69, 61, 6, true, 12:00, NO_ACTION",
            "P70, 61, 24, false, 12:01, NO_ACTION",
            "P71, 61, 25, true, 15:59, NO_ACTION",
            "P72, 61, 26, false, 16:00, NO_ACTION",
            // Manual table (M01-M34): boundary values, decision coverage and MC/DC pairs.
            "M01, 19, 26, false, 11:59, HEAVY_WATERING",
            "M02, 21, 26, false, 11:59, LIGHT_WATERING",
            "M03, 19, 25, false, 11:59, NO_ACTION",
            "M04, 19, 26, true, 11:59, DO_NOT_WATER",
            "M05, 39, 26, false, 11:59, LIGHT_WATERING",
            "M06, 41, 26, false, 11:59, NO_ACTION",
            "M07, 21, 25, false, 11:59, NO_ACTION",
            "M08, 21, 26, true, 11:59, DO_NOT_WATER",
            "M09, 39, 26, true, 11:59, DO_NOT_WATER",
            "M10, 41, 26, true, 11:59, NO_ACTION",
            "M11, 61, 4, false, 11:59, EMERGENCY_DRAINAGE",
            "M12, 60, 4, false, 11:59, NO_ACTION",
            "M14, 19, 26, false, 12:01, POSTPONE_WATERING",
            "M15, 19, 26, false, 15:59, POSTPONE_WATERING",
            "M16, 19, 26, false, 16:01, HEAVY_WATERING",
            "M17, 9, 26, false, 12:01, CRITICAL_WATERING",
            "M18, 10, 26, false, 12:01, POSTPONE_WATERING",
            "M19, 9, 26, false, 11:59, HEAVY_WATERING",
            "M20, 9, 26, true, 12:01, DO_NOT_WATER",
            "M21, 19, 26, false, 12:00, POSTPONE_WATERING",
            "M22, 19, 26, false, 16:00, HEAVY_WATERING",
            "M23, 20, 26, false, 11:59, LIGHT_WATERING",
            "M25, 31, 26, false, 12:01, POSTPONE_WATERING",
            "M26, 61, 4, true, 12:01, EMERGENCY_DRAINAGE",
            "M27, 21, 26, false, 12:01, POSTPONE_WATERING",
            "M28, 39, 26, true, 12:01, DO_NOT_WATER",
            "M29, 9, 25, false, 12:01, NO_ACTION",
            "M30, 40, 26, true, 11:59, NO_ACTION",
            "M31, 41, 26, false, 12:01, NO_ACTION",
            "M32, 40, 25, false, 11:59, NO_ACTION",
            "M33, 0, 26, false, 11:59, HEAVY_WATERING",
            "M34, 100, 25, false, 11:59, NO_ACTION"
    })
    void recommendsTheExpectedAction(String id, double moisture, double temperature,
                                     boolean rain, String time, IrrigationRecommendation expected) {
        GreenhouseConditions conditions =
                new GreenhouseConditions(moisture, temperature, rain, LocalTime.parse(time));

        assertEquals(expected, advisor.recommend(conditions), id);
    }

    @Test
    void nullConditionsThrowNullPointerException() {
        NullPointerException exception =
                assertThrows(NullPointerException.class, () -> advisor.recommend(null));

        assertEquals("Greenhouse conditions cannot be null", exception.getMessage());
    }
}
