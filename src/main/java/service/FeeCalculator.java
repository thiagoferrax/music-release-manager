package service;

import model.Album;
import model.EP;
import model.Release;
import model.Single;

public final class FeeCalculator {
    private FeeCalculator() {
        // static utility class
    }

    public static double feeFor(Release release) {
        return switch (release) {
            case Single s ->    0.99;
            case EP e     ->    2.99;
            case Album a  ->    9.99;   // no default needed: Release is sealed
        };
    }
}
