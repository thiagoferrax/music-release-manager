package service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TempoClassifierTest {
    @Test
    void testClassifyTempo() {
        assertEquals("Slow", TempoClassifier.classifyTempo(60));
        assertEquals("Walking pace", TempoClassifier.classifyTempo(100));
        assertEquals("Fast", TempoClassifier.classifyTempo(140));
        assertEquals("Unknown", TempoClassifier.classifyTempo(0));
        assertEquals("Very slow", TempoClassifier.classifyTempo(59));
        assertEquals("Slow", TempoClassifier.classifyTempo(60));
        assertEquals("Very fast", TempoClassifier.classifyTempo(199));
        assertEquals("Extremely fast", TempoClassifier.classifyTempo(200));
    }

}