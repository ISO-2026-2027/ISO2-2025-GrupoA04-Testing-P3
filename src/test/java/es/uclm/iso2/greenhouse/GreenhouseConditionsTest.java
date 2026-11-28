package es.uclm.iso2.greenhouse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests of the input validation in the GreenhouseConditions constructor (TC-27 to TC-32).
 */
class GreenhouseConditionsTest {

    private static final LocalTime TEN = LocalTime.of(10, 0);

    @ParameterizedTest(name = "TC-27: invalid moisture {0}")
    @ValueSource(doubles = {-0.1, 100.1, Double.NaN})
    void tc27_invalidMoistureThrowsException(double moisture) {
        assertThrows(IllegalArgumentException.class,
                () -> new GreenhouseConditions(moisture, 20, false, TEN));
    }

    @ParameterizedTest(name = "TC-28: valid moisture limit {0}")
    @ValueSource(doubles = {0.0, 100.0})
    void tc28_moistureLimitsAreAccepted(double moisture) {
        GreenhouseConditions conditions = new GreenhouseConditions(moisture, 20, false, TEN);
        assertEquals(moisture, conditions.getSoilMoisture());
    }

    @ParameterizedTest(name = "TC-29: invalid temperature {0}")
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void tc29_invalidTemperatureThrowsException(double temperature) {
        assertThrows(IllegalArgumentException.class,
                () -> new GreenhouseConditions(30, temperature, false, TEN));
    }

    @Test
    void tc30_nullTimeThrowsException() {
        assertThrows(NullPointerException.class,
                () -> new GreenhouseConditions(30, 20, false, null));
    }

    @Test
    void tc31_gettersReturnTheValuesGiven() {
        GreenhouseConditions conditions = new GreenhouseConditions(35.5, -3, true, TEN);

        assertEquals(35.5, conditions.getSoilMoisture());
        assertEquals(-3, conditions.getTemperature());
        assertTrue(conditions.isRainForecast());
        assertEquals(TEN, conditions.getCurrentTime());
    }

    @Test
    void tc32_noRainIsStoredAsFalse() {
        assertFalse(new GreenhouseConditions(30, 20, false, TEN).isRainForecast());
    }
}
