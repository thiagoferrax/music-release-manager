package model;

// US-06 interfaces
public interface Exportable {
    String exportLine();

    default String toCsv() {
        String line = exportLine();
        Exportable.checkFields(line);
        return line;
    }

    private static void checkFields(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalStateException("Nothing to export");
        }
    }


    static String header() {
        return "title,length_seconds,language,genre,bpm,isrc";
    }

    // US-18 / US-19 default / static interface methods
    static String csv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
