package service;

public final class TempoClassifier {

    private TempoClassifier() {
        // static utility class
    }

    public static String classifyTempo(int bpm) {
        return switch (bpm) {
            case int b when b <= 0  -> "Unknown";        // Track(title) defaults bpm to 0
            case int b when b < 60  -> "Very slow";      // Largo
            case int b when b < 76  -> "Slow";           // Adagio
            case int b when b < 108 -> "Walking pace";   // Andante
            case int b when b < 120 -> "Moderate";       // Moderato
            case int b when b < 168 -> "Fast";           // Allegro
            case int b when b < 200 -> "Very fast";      // Presto
            case int b              -> "Extremely fast"; // Prestissimo
        };
    }
}
