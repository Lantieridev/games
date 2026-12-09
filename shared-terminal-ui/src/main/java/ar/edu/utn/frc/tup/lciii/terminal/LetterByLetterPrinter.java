package ar.edu.utn.frc.tup.lciii.terminal;

import java.io.PrintStream;

/**
 * Utility class for printing messages character-by-character with optional ANSI colors.
 */
public final class LetterByLetterPrinter {

    // ANSI Color Constants
    public static final String RESET = "\u001B[0m";
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    public static final String BOLD = "\u001B[1m";

    private static final long CHAR_DELAY_MS = 8L;
    private static final Sleeper DEFAULT_SLEEPER = Thread::sleep;

    public static boolean DISABLE_COLORS = false;

    @FunctionalInterface
    public interface Sleeper {
        void sleep(long millis) throws InterruptedException;
    }

    private LetterByLetterPrinter() {
    }

    public static void println(String text) {
        println(text, RESET);
    }

    public static void println(String text, String color) {
        println(text, color, System.out, DEFAULT_SLEEPER);
    }

    public static void print(String text, String color) {
        print(text, color, System.out, DEFAULT_SLEEPER);
    }

    static void println(String text, String color, PrintStream out, Sleeper sleeper) {
        write(text, color, out, sleeper, true);
    }

    static void print(String text, String color, PrintStream out, Sleeper sleeper) {
        write(text, color, out, sleeper, false);
    }

    private static void write(String text, String color, PrintStream out, Sleeper sleeper, boolean newline) {
        try {
            if (!DISABLE_COLORS) {
                out.print(color);
            }
            for (int i = 0; i < text.length(); i++) {
                out.print(text.charAt(i));
                sleeper.sleep(CHAR_DELAY_MS);
            }
            String suffix = DISABLE_COLORS ? "" : RESET;
            if (newline) {
                out.println(suffix);
            } else {
                out.print(suffix);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        }
    }
}
