package se.edugrade.aiservice.dto;

/**
 * DTO för AI-svarets innehåll.
 *
 * Gör att AI-svarets content kan tas ut som en vanlig sträng
 * och sedan skickas vidare till den tjänst som sparar meddelandet.
 */
public record NotificationRequest(
        String content
) {
}
