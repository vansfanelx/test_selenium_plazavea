package com.app.lab;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AppTest {

    @Test
    @DisplayName("App can be instantiated")
    void testAppInstantiation() {
        // Arrange / Act
        App app = new App();

        // Assert
        assertNotNull(app);
    }

    @Test
    @DisplayName("main() prints 'Hello World!'")
    void testMainPrintsHelloWorld() {
        // Arrange
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            // Act
            App.main(new String[]{});
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        // Assert
        String output = outContent.toString().trim();
        assertEquals("Hello World!", output);
    }
}
