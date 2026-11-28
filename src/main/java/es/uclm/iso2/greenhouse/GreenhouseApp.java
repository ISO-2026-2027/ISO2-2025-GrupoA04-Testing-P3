package es.uclm.iso2.greenhouse;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Scanner;

/**
 * Console interface. It does not contain irrigation business rules.
 */
public final class GreenhouseApp {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    private GreenhouseApp() {
        // Utility class: no instances required.
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            try {
                System.out.println("=== Greenhouse irrigation advisor ===");
                System.out.print("Soil moisture (%): ");
                double moisture = Double.parseDouble(scanner.nextLine().trim());

                System.out.print("Temperature (°C): ");
                double temperature = Double.parseDouble(scanner.nextLine().trim());

                System.out.print("Rain forecast in the next 24 hours (yes/no): ");
                boolean rain = parseYesNo(scanner.nextLine());

                System.out.print("Current time (HH:mm): ");
                LocalTime time = LocalTime.parse(scanner.nextLine().trim(), FORMATTER);

                GreenhouseConditions conditions = new GreenhouseConditions(moisture, temperature, rain, time);
                IrrigationAdvisor advisor = new IrrigationAdvisor();
                IrrigationRecommendation recommendation = advisor.recommend(conditions);

                System.out.println("Recommendation: " + recommendation.getLabel());
            } catch (NumberFormatException exception) {
                System.out.println("Error: moisture and temperature must be numbers (use '.' for decimals).");
            } catch (DateTimeParseException exception) {
                System.out.println("Error: invalid time format. Use HH:mm.");
            } catch (IllegalArgumentException | NullPointerException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private static boolean parseYesNo(String answer) {
        String value = answer.trim().toLowerCase(Locale.ROOT);
        if (value.equals("yes")) {
            return true;
        }
        if (value.equals("no")) {
            return false;
        }
        throw new IllegalArgumentException("Rain forecast must be 'yes' or 'no'");
    }
}
