package ar.edu.utn.frc.tup.p3;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnsiColorsTest {

    @Test
    void allConstantsStartWithEscapeByte() {
        String[] constants = {
                AnsiColors.RESET,
                AnsiColors.RED,
                AnsiColors.GREEN,
                AnsiColors.BLUE,
                AnsiColors.CYAN,
                AnsiColors.YELLOW,
                AnsiColors.WHITE_BOLD
        };
        for (String code : constants) {
            assertTrue(code.startsWith("\u001B["), "Expected ESC[ prefix, got: " + code);
        }
    }

    @Test
    void expectedAnsiCodes() {
        assertEquals("\u001B[0m", AnsiColors.RESET);
        assertEquals("\u001B[31m", AnsiColors.RED);
        assertEquals("\u001B[32m", AnsiColors.GREEN);
        assertEquals("\u001B[34m", AnsiColors.BLUE);
        assertEquals("\u001B[36m", AnsiColors.CYAN);
        assertEquals("\u001B[33m", AnsiColors.YELLOW);
        assertEquals("\u001B[1;37m", AnsiColors.WHITE_BOLD);
    }
}
