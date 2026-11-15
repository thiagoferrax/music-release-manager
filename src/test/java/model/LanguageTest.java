package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LanguageTest {
    @Test
    void testLanguageDisplayName() {
        assertEquals("Portuguese", Language.PT.displayName());
        assertEquals("French", Language.FR.displayName());
        assertEquals("Spanish", Language.ES.displayName());
        assertEquals("English", Language.EN.displayName());
    }
}