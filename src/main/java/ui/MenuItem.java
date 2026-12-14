package ui;

// US-20 records
public record MenuItem(int id, String description, Runnable action, boolean exits) {}
