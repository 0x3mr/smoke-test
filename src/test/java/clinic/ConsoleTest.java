package clinic;

import clinic.ui.ConsoleApplication;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleTest {
    private InputStream originalIn;
    private PrintStream originalOut;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @BeforeEach
    void captureConsole() {
        originalIn = System.in;
        originalOut = System.out;
        System.setOut(new PrintStream(output, true, UTF_8));
    }

    @AfterEach
    void restoreConsole() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private String runConsole(String input) {
        System.setIn(new ByteArrayInputStream(input.getBytes(UTF_8)));
        new ConsoleApplication().start();
        return output.toString(UTF_8).stripTrailing();
    }

    @Test
    void invalidMenuChoiceReportsErrorAndAllowsExit() {
        String text = runConsole("9\n0\n");
        assertTrue(text.contains("Invalid menu choice."), text);
        assertTrue(text.endsWith("Goodbye!"), text);
    }

    @Test
    void nonNumericPatientIdReportsErrorAndAllowsExit() {
        String text = runConsole("3\nabc\n0\n");
        assertTrue(text.contains("Patient ID: Error: For input string: \"abc\""), text);
        assertTrue(text.endsWith("Goodbye!"), text);
    }

    @Test
    void patientWithEmptyHistorySeesNoAppointments() {
        String text = runConsole("3\n42\n0\n");
        assertTrue(text.contains("No appointments found."), text);
        assertTrue(text.endsWith("Goodbye!"), text);
    }

    @Test
    void exitPrintsFarewellAndReturns() {
        String text = runConsole("0\n");
        assertTrue(text.endsWith("Choose: Goodbye!"), text);
    }
}
