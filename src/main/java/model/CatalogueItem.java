package model;

public sealed interface CatalogueItem extends Exportable permits Track {
    String title();
}
