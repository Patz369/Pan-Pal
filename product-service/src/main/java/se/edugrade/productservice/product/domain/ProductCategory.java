package se.edugrade.productservice.product.domain;

public enum ProductCategory {

    NOTKOTT("Nötkött"),
    LAMM("Lamm"),
    KYCKLING("Kyckling"),
    FLASKKOTT("Fläskkött"),

    CHARK_OCH_FARDIG_PRODUKT("Chark och färdig produkt"),
    FARDIG_VEGETARISK_PRODUKT("Färdig vegetarisk produkt"),

    FISK_OCH_SKALDJUR("Fisk och skaldjur"),
    VEGETARISKT_PROTEIN("Vegetariskt protein"),
    BALJVAXTER("Baljväxter"),

    MEJERI("Mejeri"),
    MEJERI_STORHUSHALL("Mejeri storhushåll"),
    MEJERI_OCH_OST("Mejeri och ost"),
    MEJERI_OCH_ALTERNATIV("Mejeri och alternativ"),

    AGG("Ägg"),

    FARSKA_GRONSAKER("Färska grönsaker"),
    FARSKA_ORTER("Färska örter"),

    FRYSTA_GRONSAKER("Frysta grönsaker"),
    FRYSTA_ORTER("Frysta örter"),

    FARSK_FRUKT_OCH_BAR("Färsk frukt och bär"),
    FRYST_FRUKT_OCH_BAR("Fryst frukt och bär"),

    PASTA_GRYN_OCH_TORRVAROR("Pasta, gryn och torrvaror"),
    KONSERVER_OCH_BURKAR("Konserver och burkar"),
    KONSERVER_FRUKT_OCH_TILLBEHOR("Konserver, frukt och tillbehör"),

    BULJONG_OCH_FOND("Buljong och fond"),

    SASER_OCH_SMAKSATTARE("Såser och smaksättare"),
    SAS_OCH_TILLBEHOR("Sås och tillbehör"),

    OLJOR("Oljor"),

    VINAGER_OCH_SMAKSATTARE("Vinäger och smaksättare"),

    SYLT_OCH_TILLBEHOR("Sylt och tillbehör"),

    KRYDDOR_OCH_TORKADE_ORTER("Kryddor och torkade örter"),
    KRYDDOR_OCH_TILLBEHOR("Kryddor och tillbehör"),

    BAKNING_OCH_DRYCK("Bakning och dryck"),

    DRYCK("Dryck"),

    FORBRUKNINGSVAROR("Förbrukningsvaror"),

    BROD_OCH_TILLBEHOR("Bröd och tillbehör"),
    BROD_OCH_BAKEOFF("Bröd och bakeoff"),

    VILTKOTT("Viltkött"),

    OVRIGT("Övrigt");

    // Svenskt namn: samma text som i avtalslistans kolumn "Kategori"
    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ProductCategory from(String category) {

        if (category == null || category.isBlank()) {
            return OVRIGT;
        }

        String trimmed = category.trim();

        for (ProductCategory value : values()) {
            if (value.displayName.equals(trimmed)) {
                return value;
            }
        }

        //fallback case
        return OVRIGT;
    }
}