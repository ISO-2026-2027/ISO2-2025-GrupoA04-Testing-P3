package es.uclm.iso2.greenhouse;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests of the console interface (TC-33 to TC-39).
 * The keyboard and the screen are replaced by text in memory.
 */
class GreenhouseAppTest {

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    @BeforeEach
    void redirectOutput() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreConsole() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    @ParameterizedTest(name = "{0}: input {1} -> prints ''{2}''")
    @CsvSource(delimiter = ';', value = {
            "TC-33; 15|30|no|10:30;    Recommendation: Heavy Watering",
            "TC-34; 30|20|YES|10:00;   Recommendation: Do Not Water",
            "TC-35; abc|30|no|10:30;   Error: moisture and temperature must be numbers",
            "TC-36; 15|30|maybe|10:30; Error: Rain forecast must be 'yes' or 'no'",
            "TC-37; 15|30|no|25:00;    Error: invalid time format",
            "TC-38; 101|30|no|10:30;   Error: Soil moisture must be between 0 and 100 %",
            "TC-39; 15|30|no|1:30;     Error: invalid time format"
    })
    void printsTheExpectedMessage(String id, String inputLines, String expectedText) {
        String keyboard = inputLines.replace('|', '\n') + "\n";
        System.setIn(new ByteArrayInputStream(keyboard.getBytes(StandardCharsets.UTF_8)));

        GreenhouseApp.main(new String[0]);

        String screen = output.toString(StandardCharsets.UTF_8);
        assertTrue(screen.contains(expectedText), id + " printed: " + screen);
    }
}
