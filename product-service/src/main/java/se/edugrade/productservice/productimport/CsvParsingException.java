package se.edugrade.productservice.productimport;

public class CsvParsingException
        extends RuntimeException {

    public CsvParsingException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}
