package es.uclm.iso2.greenhouse;

/**
 * Possible results of the irrigation advisor.
 */
public enum IrrigationRecommendation {
    HEAVY_WATERING("Heavy Watering"),
    LIGHT_WATERING("Light Watering"),
    DO_NOT_WATER("Do Not Water"),
    EMERGENCY_DRAINAGE("Emergency Drainage"),
    CRITICAL_WATERING("Critical Watering"),
    POSTPONE_WATERING("Postpone Watering"),
    NO_ACTION("No Action");

    private final String label;

    IrrigationRecommendation(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
