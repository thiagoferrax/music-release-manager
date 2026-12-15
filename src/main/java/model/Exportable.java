package model;

/**
 * US-06 interfaces.
 *
 */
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

    /**
     * US-18 / US-19 default / static interface methods.
     *
     * Escape a value for CSV output.
     * If the value contains a comma, double quote, or newline, it will be enclosed in double quotes,
     * and any double quotes within the value will be escaped by doubling them.
     *
     * @param value The string value to escape for CSV.
     * @return The escaped string suitable for CSV output.
     */
    static String csv(String value) {
        String result = value;
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            result = "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return result;
    }
}
