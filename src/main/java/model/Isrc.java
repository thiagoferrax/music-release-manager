package model;

import java.util.Objects;

// US-21 immutable type
public final class Isrc {
    private final String code;

    private Isrc(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    public static Isrc of(String code) {
        validateIsrc(code);
        return new Isrc(code);
    }

    private static void validateIsrc(String code) {
        if (code == null || !code.matches("^[A-Z]{2}[A-Z0-9]{3}\\d{7}$")) {
            throw new IllegalArgumentException("Invalid ISRC code: " + code);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Isrc isrc = (Isrc) o;
        return Objects.equals(code, isrc.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
    }

    @Override
    public String toString() { return code; }
}
