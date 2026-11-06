package se.edugrade.productservice.product.domain;

public enum ProductCategory {

    NOTKOTT,
    LAMM,
    KYCKLING,
    FLASKKOTT,

    CHARK_OCH_FARDIG_PRODUKT,
    FARDIG_VEGETARISK_PRODUKT,

    FISK_OCH_SKALDJUR,
    VEGETARISKT_PROTEIN,
    BALJVAXTER,

    MEJERI,
    MEJERI_STORHUSHALL,
    MEJERI_OCH_OST,
    MEJERI_OCH_ALTERNATIV,

    AGG,

    FARSKA_GRONSAKER,
    FARSKA_ORTER,

    FRYSTA_GRONSAKER,
    FRYSTA_ORTER,

    FARSK_FRUKT_OCH_BAR,
    FRYST_FRUKT_OCH_BAR,

    PASTA_GRYN_OCH_TORRVAROR,
    KONSERVER_OCH_BURKAR,
    KONSERVER_FRUKT_OCH_TILLBEHOR,

    BULJONG_OCH_FOND,

    SASER_OCH_SMAKSATTARE,

    OLJOR,

    VINAGER_OCH_SMAKSATTARE,

    SYLT_OCH_TILLBEHOR,

    KRYDDOR_OCH_TORKADE_ORTER,
    KRYDDOR_OCH_TILLBEHOR,

    BAKNING_OCH_DRYCK,

    DRYCK,

    FORBRUKNINGSVAROR,

    BROD_OCH_TILLBEHOR,
    BROD_OCH_BAKEOFF,

    VILTKOTT,

    OVRIGT;

    public static ProductCategory from(String category) {

        if (category == null || category.isBlank()) {
            return OVRIGT;
        }

        return switch (category.trim()) {

            case "Nötkött" -> NOTKOTT;
            case "Lamm" -> LAMM;
            case "Kyckling" -> KYCKLING;
            case "Fläskkött" -> FLASKKOTT;

            case "Chark och färdig produkt" -> CHARK_OCH_FARDIG_PRODUKT;
            case "Färdig vegetarisk produkt" -> FARDIG_VEGETARISK_PRODUKT;

            case "Fisk och skaldjur" -> FISK_OCH_SKALDJUR;
            case "Vegetariskt protein" -> VEGETARISKT_PROTEIN;
            case "Baljväxter" -> BALJVAXTER;

            case "Mejeri" -> MEJERI;
            case "Mejeri storhushåll" -> MEJERI_STORHUSHALL;
            case "Mejeri och ost" -> MEJERI_OCH_OST;
            case "Mejeri och alternativ" -> MEJERI_OCH_ALTERNATIV;

            case "Ägg" -> AGG;

            case "Färska grönsaker" -> FARSKA_GRONSAKER;
            case "Färska örter" -> FARSKA_ORTER;

            case "Frysta grönsaker" -> FRYSTA_GRONSAKER;
            case "Frysta örter" -> FRYSTA_ORTER;

            case "Färsk frukt och bär" -> FARSK_FRUKT_OCH_BAR;
            case "Fryst frukt och bär" -> FRYST_FRUKT_OCH_BAR;

            case "Pasta, gryn och torrvaror" -> PASTA_GRYN_OCH_TORRVAROR;

            case "Konserver och burkar" -> KONSERVER_OCH_BURKAR;
            case "Konserver, frukt och tillbehör" -> KONSERVER_FRUKT_OCH_TILLBEHOR;

            case "Buljong och fond" -> BULJONG_OCH_FOND;

            case "Såser och smaksättare" -> SASER_OCH_SMAKSATTARE;

            case "Oljor" -> OLJOR;

            case "Vinäger och smaksättare" -> VINAGER_OCH_SMAKSATTARE;

            case "Sylt och tillbehör" -> SYLT_OCH_TILLBEHOR;

            case "Kryddor och torkade örter" -> KRYDDOR_OCH_TORKADE_ORTER;
            case "Kryddor och tillbehör" -> KRYDDOR_OCH_TILLBEHOR;

            case "Bakning och dryck" -> BAKNING_OCH_DRYCK;

            case "Dryck" -> DRYCK;

            case "Förbrukningsvaror" -> FORBRUKNINGSVAROR;

            case "Bröd och tillbehör" -> BROD_OCH_TILLBEHOR;
            case "Bröd och bakeoff" -> BROD_OCH_BAKEOFF;

            case "Viltkött" -> VILTKOTT;

            //fallback case
            default -> OVRIGT;
        };
    }
}