package model;

public sealed interface CatalogueItem extends Exportable permits Release, Track {
    String title();
}
