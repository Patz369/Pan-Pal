package se.edugrade.aiservice.service;

/**
 * Kastas när näringsvärden inte kan beräknas.
 */
public class NutritionCalculationException extends RuntimeException {

    public NutritionCalculationException(String message) {
        super(message);
    }
}
