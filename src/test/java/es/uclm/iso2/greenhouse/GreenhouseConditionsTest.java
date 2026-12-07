package es.uclm.iso2.greenhouse;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the constructor, the validations and the getters of
 * {@link GreenhouseConditions}.
 *
 * <p>Implementation of the test design of pair P1
 * ({@code docs/P3-pruebas-a-mano.txt}, section 9 and the manual table):
 * 12 executions that cover the boundary values of the moisture, the invalid
 * numbers of the temperature and the null time.
 */
class GreenhouseConditionsTest {

    private static final LocalTime VALID_TIME = LocalTime.of(11, 59);

    // --- Moisture validation: isNaN(H) || H < 0 || H > 100 ---

    @Test
    @DisplayName("Moisture NaN is rejected")
    void moistureNaNIsRejected() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new GreenhouseConditions(Double.NaN, 26, false, VALID_TIME));

        assertEquals("Soil moisture must be between 0 and 100 %", exception.getMessage());
    }

    @Test
    @DisplayName("Moisture below 0 % is rejected")
    void moistureBelowRangeIsRejected() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new GreenhouseConditions(-0.01, 26, false, VALID_TIME));

        assertEquals("Soil moisture must be between 0 and 100 %", exception.getMessage());
    }

    @Test
    @DisplayName("Moisture above 100 % is rejected")
    void moistureAboveRangeIsRejected() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new GreenhouseConditions(100.01, 26, false, VALID_TIME));

        assertEquals("Soil moisture must be between 0 and 100 %", exception.getMessage());
    }

    @Test
    @DisplayName("Positive infinite moisture is rejected")
    void positiveInfiniteMoistureIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new GreenhouseConditions(Double.POSITIVE_INFINITY, 26, false, VALID_TIME));
    }

    @Test
    @DisplayName("Negative infinite moisture is rejected")
    void negativeInfiniteMoistureIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new GreenhouseConditions(Double.NEGATIVE_INFINITY, 26, false, VALID_TIME));
    }

    @Test
    @DisplayName("Moisture inside the range is accepted")
    void validMoistureIsAccepted() {
        assertDoesNotThrow(() -> new GreenhouseConditions(50, 26, false, VALID_TIME));
    }

    // --- Temperature validation: !isFinite(T) ---

    @Test
    @DisplayName("Temperature NaN is rejected")
    void temperatureNaNIsRejected() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new GreenhouseConditions(19, Double.NaN, false, VALID_TIME));

        assertEquals("Temperature must be a valid number", exception.getMessage());
    }

    @Test
    @DisplayName("Positive infinite temperature is rejected")
    void positiveInfiniteTemperatureIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new GreenhouseConditions(19, Double.POSITIVE_INFINITY, false, VALID_TIME));
    }

    @Test
    @DisplayName("Negative infinite temperature is rejected")
    void negativeInfiniteTemperatureIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new GreenhouseConditions(19, Double.NEGATIVE_INFINITY, false, VALID_TIME));
    }

    @Test
    @DisplayName("Finite temperature is accepted")
    void validTemperatureIsAccepted() {
        assertDoesNotThrow(() -> new GreenhouseConditions(19, 26, false, VALID_TIME));
    }

    // --- Time validation: requireNonNull(currentTime) ---

    @Test
    @DisplayName("A null time is rejected")
    void nullTimeIsRejected() {
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> new GreenhouseConditions(19, 26, false, null));

        assertEquals("Current time cannot be null", exception.getMessage());
    }

    // --- Getters ---

    @Test
    @DisplayName("The getters return the values given to the constructor")
    void gettersReturnTheStoredValues() {
        LocalTime time = LocalTime.of(7, 45);
        GreenhouseConditions conditions = new GreenhouseConditions(42.5, 18.75, true, time);

        assertEquals(42.5, conditions.getSoilMoisture());
        assertEquals(18.75, conditions.getTemperature());
        assertTrue(conditions.isRainForecast());
        assertEquals(time, conditions.getCurrentTime());
    }
}
