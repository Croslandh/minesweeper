package com.example;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @Test
    void mainPrintsTheConsoleDemonstration() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        PrintStream capturedOut = new PrintStream(output);

        try {
            System.setOut(capturedOut);
            Main.main(new String[0]);
        } finally {
            System.setOut(originalOut);
            capturedOut.close();
        }

        String text = output.toString();
        assertTrue(text.contains("Minesweeper Console Demonstration"));
        assertTrue(text.contains("Switched mode to: FLAG"));
        assertTrue(text.contains("The clicked 3x3 area is protected from mines."));
        assertTrue(text.contains("Retrieved best time: 125 seconds"));
    }
}
