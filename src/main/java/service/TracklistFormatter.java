package service;

import model.Release;
import model.Track;

import java.time.Duration;

public final class TracklistFormatter {
    private TracklistFormatter() {
        // static utility class
    }

    // US-13 String/StringBuilder
    public static String formatTracklist(Release release) {
        StringBuilder sb = new StringBuilder();
        int n = 1;
        for (Track t : release.getTracks()) {
            sb.append(n++).append(". ").append(t.title())
                    .append("  ").append(mmss(t.length())).append("\n");
        }
        return sb.append("Total: ").append(mmss(release.totalLength())).toString();
    }

    public static String mmss(Duration d) {
        return "%d:%02d".formatted(d.toMinutes(), d.toSecondsPart());
    }

    // US-04 var
    public static String summary(Release release) {
        var count = release.trackCount();
        var total = release.totalLength();
        return "%d tracks, %s".formatted(count, mmss(total));
    }
}
