package ui;

public record MenuItem(int id, String description, Runnable action, boolean exits) {}
