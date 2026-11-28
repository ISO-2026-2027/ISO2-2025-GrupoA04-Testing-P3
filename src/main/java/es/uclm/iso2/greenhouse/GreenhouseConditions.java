package es.uclm.iso2.greenhouse;

import java.time.LocalTime;
import java.util.Objects;

/**
 * Represents the greenhouse conditions used to decide on irrigation.
 * The current time is part of the input, so the result never depends on the system clock.
 */
public final class GreenhouseConditions {
    private static final double MIN_MOISTURE = 0.0;
    private static final double MAX_MOISTURE = 100.0;

    private final double soilMoisture;
    private final double temperature;
    private final boolean rainForecast;
    private final LocalTime currentTime;

    public GreenhouseConditions(double soilMoisture, double temperature,
                                boolean rainForecast, LocalTime currentTime) {
        if (Double.isNaN(soilMoisture) || soilMoisture < MIN_MOISTURE || soilMoisture > MAX_MOISTURE) {
            throw new IllegalArgumentException("Soil moisture must be between 0 and 100 %");
        }
        if (!Double.isFinite(temperature)) {
            throw new IllegalArgumentException("Temperature must be a valid number");
        }
        this.soilMoisture = soilMoisture;
        this.temperature = temperature;
        this.rainForecast = rainForecast;
        this.currentTime = Objects.requireNonNull(currentTime, "Current time cannot be null");
    }

    public double getSoilMoisture() {
        return soilMoisture;
    }

    public double getTemperature() {
        return temperature;
    }

    public boolean isRainForecast() {
        return rainForecast;
    }

    public LocalTime getCurrentTime() {
        return currentTime;
    }
}
