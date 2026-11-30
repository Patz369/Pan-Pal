# Kontrakt: Matfakta och skämt

**Ägare:** ai-service

| Anrop | Hämtar från Spoonacular |
|---|---|
| `GET /api/food/trivia` | `/food/trivia/random` |
| `GET /api/food/jokes` | `/food/jokes/random` |

Båda anropen kräver inloggning. AI-tjänsten skickar `SPOONACULAR_API_KEY` till Spoonacular i headern `x-api-key`.

Ett lyckat svar har status `200`, headern `Cache-Control: no-store` och ett JSON-objekt med en icke-tom sträng i `text`. Frontend visar hela texten direkt och behåller Spoonaculars radbrytningar.

Saknad nyckel ger `503 FOOD_CONTENT_UNAVAILABLE`. Ett fel eller ett ogiltigt svar från Spoonacular ger `502 FOOD_CONTENT_UNAVAILABLE`. Se [felkontraktet](error.md).
