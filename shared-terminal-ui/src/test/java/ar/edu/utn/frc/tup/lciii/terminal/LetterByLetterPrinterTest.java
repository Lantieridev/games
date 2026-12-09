package ar.edu.utn.frc.tup.lciii.terminal;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LetterByLetterPrinterTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream capturedOut;

    @BeforeEach
    void setUp() {
        originalOut = System.out;
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));
        LetterByLetterPrinter.DISABLE_COLORS = false;
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        LetterByLetterPrinter.DISABLE_COLORS = false;
    }

    @Test
    void printlnWithDefaultColorWritesResetWrappedText() {
        LetterByLetterPrinter.DISABLE_COLORS = true;
        LetterByLetterPrinter.println("Hi");
        assertEquals("Hi" + System.lineSeparator(), capturedOut.toString());
    }

    @Test
    void printlnWithColorUsesAnsiAndSleepsPerCharacter() {
        List<Long> delays = new ArrayList<>();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        LetterByLetterPrinter.println("AB", LetterByLetterPrinter.GREEN, new PrintStream(out), delays::add);

        assertEquals(
                LetterByLetterPrinter.GREEN + "AB" + LetterByLetterPrinter.RESET + System.lineSeparator(),
                out.toString()
        );
        assertEquals(List.of(8L, 8L), delays);
    }

    @Test
    void printWithColorUsesAnsiWithoutNewlineAndSleepsPerCharacter() {
        List<Long> delays = new ArrayList<>();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        LetterByLetterPrinter.print("XYZ", LetterByLetterPrinter.CYAN, new PrintStream(out), delays::add);

        assertEquals(
                LetterByLetterPrinter.CYAN + "XYZ" + LetterByLetterPrinter.RESET,
                out.toString()
        );
        assertEquals(List.of(8L, 8L, 8L), delays);
    }

    @Test
    void printWithoutColorsOmitsAnsiCodes() {
        LetterByLetterPrinter.DISABLE_COLORS = true;
        List<Long> delays = new ArrayList<>();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        LetterByLetterPrinter.print("OK", LetterByLetterPrinter.RED, new PrintStream(out), delays::add);

        assertEquals("OK", out.toString());
        assertEquals(List.of(8L, 8L), delays);
    }

    @Test
    void staticPrintAndPrintlnDelegateToSystemOut() {
        LetterByLetterPrinter.DISABLE_COLORS = true;
        LetterByLetterPrinter.print("A", LetterByLetterPrinter.BOLD);
        LetterByLetterPrinter.println("B", LetterByLetterPrinter.YELLOW);

        assertEquals("AB" + System.lineSeparator(), capturedOut.toString());
    }

    @Test
    void sleeperExceptionIsHandledWithoutThrowing() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        LetterByLetterPrinter.Sleeper failingSleeper = millis -> {
            throw new InterruptedException("interrupted");
        };

        LetterByLetterPrinter.println("A", LetterByLetterPrinter.BLUE, new PrintStream(out), failingSleeper);

        assertTrue(out.toString().startsWith(LetterByLetterPrinter.BLUE + "A"));
        assertTrue(Thread.interrupted());
    }
}
