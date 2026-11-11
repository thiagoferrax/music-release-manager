package ui;

import service.Catalogue;
import model.Release;
import model.Track;

import java.util.Scanner;

public class ConsoleUI {
    private static final String MENU = """
        === Music Release Manager ===
        1. List catalogue
        2. Add track
        3. Search tracks (title / language / language + genre)
        4. Filter & sort tracks
        5. Create release (Single / EP / Album)
        6. Add tracks to a release
        7. Show tracklist & summary
        8. Submit release
        9. Show distribution fees
        10. Classify tempo (BPM)
        11. Export catalogue (CSV)
        0. Exit
        """;

    private Scanner in;
    private Catalogue catalogue;

    public void run() {
        in = new Scanner(System.in);
        catalogue = new Catalogue();
        boolean running = true;
        while (running) {
            System.out.println(MENU);
            int choice = readChoice();
            switch (choice) {
                case 1:
                    listCatalogue();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    public void listCatalogue() {
        System.out.println("\n--- Tracks ---");
        if (catalogue.getTracks().isEmpty()) {
            System.out.println("(no tracks)");
        }
        for (Track track : catalogue.getTracks()) {
            System.out.printf("%-25s %5s  %-2s  %-10s %3d bpm  %s%n",
                    track.title(), track.getDuration(), track.language(), track.genre(), track.bpm(), track.isrc());
        }

        System.out.println("\n--- Releases ---");
        for (Release release : catalogue.getReleases()) {
            System.out.println(release.describe());   // each type prints itself differently (US-07)
        }
    }

    private int readChoice () {
        System.out.println("Enter your choice: ");
        try {
            String line = in.nextLine().trim();
            return line.isEmpty() ? -1 : Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid number.");
            return -1;
        }
    }
}
