package model;

// US-11 enums
public enum Language {
    EN("English"),
    PT("Portuguese"),
    FR("French"),
    ES("Spanish");
    final private String displayName;
    Language(String language) {
        this.displayName = language;
    }

    public String displayName() {
        return displayName;
    }
}