package es.uclm.iso2.greenhouse;

import java.time.LocalTime;
import java.util.Objects;

/**
 * Decides the irrigation recommendation for some greenhouse conditions.
 *
 * Assumptions:
 * - Rules are checked in this order (first match wins):
 *   1. Emergency Drainage, 2. Do Not Water, 3. standard watering
 *   (Heavy/Light, postponed or Critical during peak hours), 4. No Action.
 * - Heavy Watering: moisture below 20 %. Light Watering: 20 % to 40 %, both included.
 * - Peak solar hours start at 12:00 (included) and end at 16:00 (not included).
 * - Critical Watering only replaces a standard watering cycle during peak hours,
 *   so the rain restriction has priority over it.
 */
public final class IrrigationAdvisor {
    private static final double HEAVY_WATERING_MOISTURE = 20.0;
    private static final double LIGHT_WATERING_MAX_MOISTURE = 40.0;
    private static final double RAIN_MOISTURE_LIMIT = 40.0;
    private static final double DRAINAGE_MOISTURE = 60.0;
    private static final double CRITICAL_MOISTURE = 10.0;
    private static final double HOT_TEMPERATURE = 25.0;
    private static final double FREEZING_TEMPERATURE = 5.0;
    private static final LocalTime PEAK_START = LocalTime.of(12, 0);
    private static final LocalTime PEAK_END = LocalTime.of(16, 0);

    public IrrigationRecommendation recommend(GreenhouseConditions conditions) {
        Objects.requireNonNull(conditions, "Greenhouse conditions cannot be null");

        double moisture = conditions.getSoilMoisture();
        double temperature = conditions.getTemperature();
        boolean rain = conditions.isRainForecast();

        // Rule 4: waterlogged soil and freezing temperature
        if (moisture > DRAINAGE_MOISTURE && temperature < FREEZING_TEMPERATURE) {
            return IrrigationRecommendation.EMERGENCY_DRAINAGE;
        }

        // Rule 3: dry soil but rain is coming
        if (moisture < RAIN_MOISTURE_LIMIT && rain) {
            return IrrigationRecommendation.DO_NOT_WATER;
        }

        // Rules 1 and 2: standard watering (hot, no rain, moisture up to 40 %)
        if (temperature > HOT_TEMPERATURE && !rain && moisture <= LIGHT_WATERING_MAX_MOISTURE) {
            // Rule 5: peak solar hours
            if (isPeakHour(conditions.getCurrentTime())) {
                return moisture < CRITICAL_MOISTURE
                        ? IrrigationRecommendation.CRITICAL_WATERING
                        : IrrigationRecommendation.POSTPONE_WATERING;
            }
            return moisture < HEAVY_WATERING_MOISTURE
                    ? IrrigationRecommendation.HEAVY_WATERING
                    : IrrigationRecommendation.LIGHT_WATERING;
        }

        return IrrigationRecommendation.NO_ACTION;
    }

    private boolean isPeakHour(LocalTime time) {
        return !time.isBefore(PEAK_START) && time.isBefore(PEAK_END);
    }
}
