package ui;

import java.util.List;
import java.util.Optional;

public class Menu {
    private String menuTitle;
    private final List<MenuItem> items;

    public Menu() {
        items = new java.util.ArrayList<>();
    }

    public void setMenuTitle(String menuTitle) {
        this.menuTitle = menuTitle;
    }

    public void addItem(int id, String description, Runnable action) {
        items.add(new MenuItem(id, description, action, false));
    }

    public void addExitItem(int id, String description) {
        items.add(new MenuItem(id, description, () -> System.out.println("Goodbye!"), true));
    }

    public void print() {
        System.out.println(menuTitle);
        for (MenuItem item : items) {
            System.out.println(item.id() + ". " + item.description());
        }
        System.out.println();
    }

    public boolean run(int choice) {
        Optional<MenuItem> item = items.stream().filter(i -> i.id() == choice).findFirst();
        if (item.isEmpty()) {
            System.out.println("Invalid choice. Please try again.");
            return true;                     // invalid → keep running
        }
        item.get().action().run();
        return !item.get().exits();          // only the exit item stops the loop
    }
}
