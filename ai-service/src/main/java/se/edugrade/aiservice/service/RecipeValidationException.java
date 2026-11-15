package se.edugrade.aiservice.service;

/**
 * Kastas när AI:ns recept saknar obligatoriska fält eller har ogiltiga värden.
 */
public class RecipeValidationException extends RuntimeException {

    public RecipeValidationException(String message) {
        super(message);
    }
}
