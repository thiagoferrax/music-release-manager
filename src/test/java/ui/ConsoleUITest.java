package ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleUITest {
    private InputStream originalIn;
    private PrintStream originalOut;
    private ByteArrayOutputStream output;

    @BeforeEach
    void redirectConsole() {
        originalIn = System.in;
        originalOut = System.out;
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreConsole() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    /** Types the given lines into the menu and returns everything the app printed. */
    private String runWithInput(String... lines) {
        String input = String.join("\n", lines) + "\n";
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        new ConsoleUI().run();   // run() creates its Scanner from System.in
        return output.toString(StandardCharsets.UTF_8);
    }

    private static int count(String text, String word) {
        return text.split(word, -1).length - 1;
    }

    @Test
    void invalidInputPrintsOneErrorMessage() {   // US-10
        String printed = runWithInput("x", "0");

        assertEquals(1, count(printed, "Invalid"),
                "Typing a letter should print exactly one error message, but got:\n" + printed);
    }

    @Test
    void keepsRunningAfterInvalidChoice() {      // US-10
        String printed = runWithInput("x", "1", "0");

        assertTrue(printed.contains("--- Tracks ---"), "Option 1 should still run after an invalid choice");
        assertTrue(printed.contains("Goodbye!"), "Option 0 should exit");
        assertTrue(printed.contains("Jasmim"), "Option 1 should list the tracks");
    }
}
