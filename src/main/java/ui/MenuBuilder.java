package ui;

public final class MenuBuilder {
    private final Menu menu;

    private MenuBuilder() {
        menu = new Menu();
    }

    public static MenuBuilder newBuilder() {
        return new MenuBuilder();
    }

    public MenuBuilder addItem(int id, String description, Runnable action) {
        menu.addItem(id, description, action);
        return this;
    }

    public MenuBuilder addExitItem(int id, String description) {
        menu.addExitItem(id, description);
        return this;
    }

    public MenuBuilder addMenuTitle(String s) {
        menu.setMenuTitle(s);
        return this;
    }

    public Menu build() {
        return menu;
    }
}
