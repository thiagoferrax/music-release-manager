package service;

import model.*;

public final class ReleaseValidator {
    private ReleaseValidator() {
        // static utility class
    }

    public static void validateRelease(Release release) throws InvalidReleaseException {
        String problem = switch (release) {
            case Single s when s.trackCount() != 1      -> "a single needs exactly 1 track";
            case EP e when e.trackCount() < 2           -> "an EP needs at least 2 tracks";
            case Album a when a.trackCount() < 6        -> "an album needs at least 6 tracks";
            default -> null;
        };
        if (problem != null) throw new InvalidReleaseException(release.describe() + ": " + problem);
    }
}
