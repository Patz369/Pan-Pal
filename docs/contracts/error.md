# Kontrakt: Error

**Ägare:** alla tjänster, gemensamt kontrakt
**Exempel:** [error.json](error.json)
**Standard:** `ProblemDetail` enligt RFC 9457, plus vårt eget fält `code`

## Används av

| Tjänst | Roll |
|---|---|
| product-service | Skickar fel enligt kontraktet |
| ai-service | Skickar fel enligt kontraktet |
| meal-planning-service | Skickar fel enligt kontraktet |
| frontend | Läser `detail` och visar den för användaren. Väljer beteende utifrån `code`. |

## Fält

| Fält | Typ | Obligatoriskt | Regel |
|---|---|---|---|
| `type` | string | ja | `"about:blank"` |
| `title` | string | ja | Standardtexten för statuskoden, t.ex. `"Bad Gateway"`. Sätts av Spring. |
| `status` | number | ja | Samma som HTTP-statuskoden |
| `detail` | string | ja | Förklaring på svenska som kan visas för användaren. Aldrig stacktrace eller interna detaljer. |
| `code` | string | ja | En kod från felkatalogen nedan, `VERSALER_MED_UNDERSTRECK` |

## Felkoder

| code | Status | Tjänst | När |
|---|---|---|---|
| `VALIDATION_FAILED` | 400 | alla | Fält saknas eller är ogiltiga |
| `INVALID_JSON` | 400 | alla | Anropet går inte att läsa som JSON |
| `INVALID_PRODUCT_LIST` | 400 | product-service | Den uppladdade avtalslistan går inte att läsa |
| `PRODUCT_LIST_NOT_FOUND` | 404 | product-service | Avtalslistan saknas eller tillhör en annan användare |
| `WEEKLY_MENU_NOT_FOUND` | 404 | meal-planning-service | Matsedeln saknas eller tillhör en annan användare |
| `PRODUCT_LIST_REQUIRED` | 409 | ai-service, meal-planning-service | Receptgenerering, sparande eller näringsuppskattning kräver en uppladdad avtalslista och produktkatalogen är tom |
| `UNKNOWN_ARTICLE` | 422 | meal-planning-service | Artikeln finns inte i avtalslistan |
| `UNIT_MISMATCH` | 422 | meal-planning-service | Fel enhet för artikeln |
| `AI_INVALID_RECIPE` | 422 | ai-service | AI:ns svar är inget giltigt recept |
| `AI_INPUT_TOO_LARGE` | 422 | ai-service | Meddelandena, inklusive eventuell avtalslista, överstiger AI-tjänstens gräns för underlaget |
| `INVALID_PRODUCT_DATA` | 502 | meal-planning-service | Avtalslistan innehåller ogiltig data |
| `PRODUCT_SERVICE_ERROR` | 502 | meal-planning-service, ai-service | product-service svarade med fel |
| `FOOD_CONTENT_UNAVAILABLE` | 502 eller 503 | ai-service | Spoonacular gav ett fel eller ett ogiltigt svar, eller nyckeln saknas |
| `PRODUCT_SERVICE_UNAVAILABLE` | 503 | meal-planning-service | product-service gick inte att nå |
| `PRODUCT_SERVICE_TIMEOUT` | 504 | meal-planning-service | product-service svarade inte i tid |
| `INTERNAL_ERROR` | 500 | alla | Oväntat fel |

## Undantag: 401 och 403

401 och 403 skickas av Spring Security innan anropet når någon controller. De svarar med tom body och en `WWW-Authenticate`-header, enligt standarden för OAuth2. De följer därför inte det här kontraktet.

## Regler

- Inget fält är `null`.
- `Content-Type` är `application/problem+json`. Spring sätter den automatiskt för `ProblemDetail`.
- `code` är stabil och är det som frontend ska välja beteende utifrån. `detail` får formuleras om eller översättas, så ingen kod får jämföra med texten i `detail`.
- Vid `INTERNAL_ERROR` är `detail` en allmän text. Den riktiga orsaken loggas i tjänsten, men skickas aldrig till klienten.

## Ändra kontraktet

En ny felkod läggs till i katalogen i samma PR som koden som skickar den. Det bryter inget för mottagarna.

En ändring av ett fält, eller att en befintlig felkod döps om eller tas bort:
1. uppdaterar `error.json` och den här filen i samma PR, och
2. granskas av någon som äger en tjänst i tabellen "Används av".
