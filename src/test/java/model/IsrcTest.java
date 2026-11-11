package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IsrcTest {
    @Test
    void testIsrcFormat() {
        Isrc isrc = Isrc.of("USRC17607839");
        assertEquals("USRC17607839", isrc.code());
    }

    @Test
    void rejectsInvalidCode() {
        assertThrows(IllegalArgumentException.class, () -> Isrc.of("bad"));
    }
}