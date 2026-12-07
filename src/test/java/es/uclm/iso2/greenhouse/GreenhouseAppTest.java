package es.uclm.iso2.greenhouse;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the console interface {@link GreenhouseApp#main(String[])}.
 *
 * <p>Implementation of the test design of pair P1
 * ({@code docs/P3-pruebas-a-mano.txt}, manual table of invalid console inputs):
 * 10 executions that feed the four console prompts and check the message
 * printed by the application.
 */
class GreenhouseAppTest {

    private static final String HEADER = "=== Greenhouse irrigation advisor ===";
    private static final String INVALID_NUMBER =
            "Error: moisture and temperature must be numbers (use '.' for decimals).";
    private static final String INVALID_TIME = "Error: invalid time format. Use HH:mm.";

    @Test
    @DisplayName("C01: a hot and dry greenhouse asks for heavy watering")
    void c01ValidSessionPrintsTheRecommendation() {
        String output = runConsole("15", "30", "no", "10:30");

        assertTrue(output.contains(HEADER), output);
        assertTrue(output.contains("Recommendation: Heavy Watering"), output);
    }

    @Test
    @DisplayName("C02: YES with outer spaces is accepted and rain stops the watering")
    void c02YesWithSpacesIsAccepted() {
        String output = runConsole("19", "26", "  YES  ", "12:01");

        assertTrue(output.contains("Recommendation: Do Not Water"), output);
    }

    @Test
    @DisplayName("C03: an unknown rain answer is rejected")
    void c03UnknownRainAnswerIsRejected() {
        String output = runConsole("19", "26", "maybe", "11:59");

        assertTrue(output.contains("Error: Rain forecast must be 'yes' or 'no'"), output);
    }

    @Test
    @DisplayName("C04: the hour 24:00 is not a valid time")
    void c04Hour24IsRejected() {
        String output = runConsole("19", "26", "no", "24:00");

        assertTrue(output.contains(INVALID_TIME), output);
    }

    @Test
    @DisplayName("C05: the hour 9:30 is not a valid time")
    void c05HourWithoutLeadingZeroIsRejected() {
        String output = runConsole("19", "26", "no", "9:30");

        assertTrue(output.contains(INVALID_TIME), output);
    }

    @Test
    @DisplayName("C06: the minute 60 is not a valid time")
    void c06Minute60IsRejected() {
        String output = runConsole("19", "26", "no", "12:60");

        assertTrue(output.contains(INVALID_TIME), output);
    }

    @Test
    @DisplayName("C07: a non numeric moisture is rejected")
    void c07NonNumericMoistureIsRejected() {
        String output = runConsole("abc", "26", "no", "11:59");

        assertTrue(output.contains(INVALID_NUMBER), output);
    }

    @Test
    @DisplayName("C08: a non numeric temperature is rejected")
    void c08NonNumericTemperatureIsRejected() {
        String output = runConsole("19", "abc", "no", "11:59");

        assertTrue(output.contains(INVALID_NUMBER), output);
    }

    @Test
    @DisplayName("C09: a moisture below 0 % is rejected by the validation")
    void c09NegativeMoistureIsRejected() {
        String output = runConsole("-1", "26", "no", "11:59");

        assertTrue(output.contains("Error: Soil moisture must be between 0 and 100 %"), output);
    }

    @Test
    @DisplayName("C10: a NaN temperature is rejected by the validation")
    void c10NotANumberTemperatureIsRejected() {
        String output = runConsole("19", "NaN", "no", "11:59");

        assertTrue(output.contains("Error: Temperature must be a valid number"), output);
    }

    /**
     * Runs the console application with the given answers (one per prompt) and
     * returns everything the application printed on the standard output.
     */
    private String runConsole(String... answers) {
        String input = String.join(System.lineSeparator(), answers) + System.lineSeparator();
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
            GreenhouseApp.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        return captured.toString(StandardCharsets.UTF_8);
    }
}
