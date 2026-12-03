# ai-service

Mikrotjänsten som låter appen föreslå recept med hjälp av en språkmodell.

Den tar emot ett önskemål, hämtar avtalslistan från **product-service**, skickar allt till
**OpenRouter** (som kör en gratis NVIDIA-modell) och returnerar antingen text eller ett
färdigt, validerat recept som JSON.

Tjänsten har **ingen databas**. Den sparar ingenting – recepten ägs av
meal-planning-service.

---

## Plats i systemet

```
                   ┌──────────────┐
   webbläsare ────▶│  frontend    │  :5173
                   └──────┬───────┘
                          │ POST /api/ai/chat          (JWT)
                          │ POST /api/recipes          (JWT, via meal-planning)
                          ▼
                   ┌──────────────┐        POST /api/ai/recipes
                   │ ai-service   │◀─────────────── meal-planning-service :8081
                   │   :8083      │
                   └──┬────────┬──┘
        GET /api/products      │
        (JWT vidarebefordras)  │ HTTPS + API-nyckel
                   │           ▼
        ┌──────────▼──────┐  ┌──────────────────┐
        │ product-service │  │   OpenRouter     │
        │     :8082       │  │ (Nemotron free)  │
        └─────────────────┘  └──────────────────┘
```

### Vem pratar med vem

| Riktning | Motpart | Anrop | Varför |
|---|---|---|---|
| **In** | frontend | `POST /api/ai/chat` | Användaren vill ha receptförslag i Inspiration |
| **In** | meal-planning-service | `POST /api/ai/recipes` | Backend behöver ett strukturerat recept |
| **In** | (vem som helst med token) | `GET /api/ai/contracts` | Visa vilken avtalslista AI:n ser |
| **Ut** | product-service | `GET /api/products` | Hämta avtalslistan (med användarens JWT) |
| **Ut** | OpenRouter | `POST /chat/completions` | Själva modellanropet |

**Viktigt om avtalslistan:** ai-service hämtar den **själv** från product-service vid varje
anrop. Den skickas inte med från frontend och lagras inte. Skulle listan ändras får AI:n
alltid den senaste.

**Varför JWT skickas vidare:** product-service kräver inloggning. ai-service skickar samma
token som anropet kom med, så behörigheten följer med hela kedjan och AI:n bara ser den
inloggades avtalslista.

---

## Endpoints

| Metod | Sökväg | Auth | Svar |
|---|---|---|---|
| `POST` | `/api/ai/chat` | JWT | `{ "response": "...", "model": "..." }` |
| `POST` | `/api/ai/recipes` | JWT | `Recipe` som JSON (eller fel) |
| `GET` | `/api/ai/contracts` | JWT | Lista med `Product` |
| `GET` | `/api/health` | ingen | `{ "status": "UP", "service": "ai-service" }` |
| `GET` | `/api/food/trivia`, `/api/food/jokes` | JWT | Matfakta från Spoonacular (kräver nyckel) |

### `POST /api/ai/chat`

Används av Inspiration-sidan. Svaret är text (AI:ns JSON som sträng), inte ett typat objekt.

```json
{
  "message": "Nötgryta\nKostpreferenser: glutenfri\nAntal portioner: 4\nSvarsspråk: svenska",
  "preferences": ["glutenfri"],
  "history": [{ "role": "user", "content": "..." }],
  "context": null
}
```

```json
{
  "response": "{\n  \"name\": \"Nötgryta\",\n  \"portions\": 4, … }",
  "model": "nvidia/nemotron-3.5-super-vl:free"
}
```

### `POST /api/ai/recipes`

Används av meal-planning-service när den behöver ett recept som går att spara.
Svaret är redan tolkat och validerat.

```json
{ "message": "Gryta\nKostpreferenser: vegansk\nAntal portioner: 4", "preferences": ["vegansk"] }
```

```json
{
  "name": "Grönsaksgryta",
  "portions": 4,
  "instructions": "1. Fräs grönsakerna. 2. Låt sjuda i 20 minuter.",
  "ingredients": [
    { "articleNumber": "AVT-0001", "articleName": "Morot", "amount": 0.4, "unit": "kg" }
  ]
}
```

### `GET /api/ai/contracts`

Ett demonstrations- och felsökningsverktyg: visar exakt vilken avtalslista AI:n får se.

---

## Kostpreferenser

Fältet `preferences` styr vilka produkter som skickas vidare till modellen.

- Tillåtna värden: `vegetarisk`, `vegansk`, `glutenfri`, `laktosfri` (okänt värde → `400 VALIDATION_FAILED`).
- `ProductFilter` tar bort produkter som inte passar valda preferenser **innan** listan
  läggs i prompten (reglerna finns i `docs/contracts/recipe.md`).
- Är listan tom efter filtrering svarar AI:n med sitt felformat – aldrig `409`, eftersom
  avtalslistan inte är tom, bara filtrerad.

---

## Konfiguration

Allt läses från miljövariabler. `application.yml` har standardvärden för lokal utveckling.

| Variabel | Standard | Beskrivning |
|---|---|---|
| `PORT` / `SERVER_PORT` | `8081` | Port. Docker Compose sätter `SERVER_PORT=8080` |
| `OPENROUTER_API_KEY` | – | **Krävs.** Nyckel från OpenRouter |
| `OPENROUTER_BASE_URL` | `https://openrouter.ai/api/v1` | OpenAI-kompatibel bas-URL |
| `OPENROUTER_MODEL` | `nvidia/nemotron-3.5-super-vl:free` | Modell |
| `OPENROUTER_MAX_TOKENS` | `4500` | Max antal tokens i svaret |
| `OPENROUTER_REFERER` | `http://localhost:5173` | Header som OpenRouter rekommenderar |
| `OPENROUTER_TITLE` | `Grupp4-AI-Service` | Header som OpenRouter rekommenderar |
| `PRODUCT_SERVICE_URL` | `http://localhost:8082` | Var avtalslistan hämtas (Docker: `http://product-service:8080`) |
| `PRODUCT_SERVICE_TIMEOUT_MS` | `3000` | Timeout mot product-service |
| `AI_MAX_PROMPT_BYTES` | `64000` | Gräns för underlaget innan anropet |
| `KEYCLOAK_ISSUER_URI` | `http://localhost:8084/realms/meal-planner` | Token-utgivare |
| `KEYCLOAK_JWK_SET_URI` | (samma värd, `/certs`) | Publika nycklar för validering |
| `SPOONACULAR_API_KEY` | tom | Används av `/api/food/*`, kan lämnas tom |

### Hemligheter

Nyckeln får aldrig ligga i git. Kedjan:

```
.env  →  ${OPENROUTER_API_KEY} i application.yml  →  Authorization: Bearer  →  OpenRouter
```

- **Lokalt:** kopiera `ai-service/.env.example` till `.env` och fyll i din nyckel.
  `.env` står i `.gitignore`.
- **Docker Compose:** läser `.env` i projektroten (`${OPENROUTER_API_KEY:?Set …}` gör att
  Compose vägrar starta om nyckeln saknas).
- **Produktion (Railway):** sätts som miljövariabel i plattformen.

**Om en nyckel läcker:** skapa en ny i OpenRouter, återkalla den gamla, uppdatera `.env` och
starta om. Att bara ta bort raden ur koden räcker inte – den finns kvar i git-historiken.

---

## Köra tjänsten

**Med Docker (rekommenderat):**

```bash
docker compose up -d --build ai-service
docker compose logs -f ai-service
```

Tjänsten nås på <http://localhost:8083/api/health>.

**Lokalt med Maven:**

```bash
cd ai-service
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
```

Startar på port 8081 (om `PORT` inte är satt).

**Krav:** Java 25. `mvn` måste köras med rätt `JAVA_HOME` – annars blir det
`Error: A JNI error has occurred`.

---

## Fel som tjänsten kan svara med

Enligt `docs/contracts/error.md`. Alla svar är `ProblemDetail` med ett `code`-fält.

| code | Status | När |
|---|---|---|
| `VALIDATION_FAILED` | 400 | Fält saknas eller är ogiltiga (`message` tom, okänd preferens) |
| `PRODUCT_LIST_REQUIRED` | 409 | Avtalslistan är tom – användaren måste ladda upp en |
| `AI_INVALID_RECIPE` | 422 | Modellens svar gick inte att tolka eller validera |
| `AI_INPUT_TOO_LARGE` | 422 | Avtalslistan + frågan överstiger 64 000 byte |
| `PRODUCT_SERVICE_ERROR` | 502 | product-service svarade med fel |
| `FOOD_CONTENT_UNAVAILABLE` | 502/503 | Spoonacular saknar nyckel eller svarade fel |
| `INTERNAL_ERROR` | 500 | Oväntat fel (loggas, aldrig ut till klienten) |
| `401` / `403` | – | Skickas av Spring Security före controllern, tom body |

---

## Regelboken

`src/main/resources/ai-behavior.txt` är systemprompten: formatet AI:n måste svara i och
reglerna den ska följa (bara avtalsprodukter, punkt som decimaltecken, ett recept per svar,
svarsspråk, error-format).

Den laddas vid start och kan ändras utan att kompilera om – bygg bara om imagen:

```bash
docker compose up -d --build ai-service
```

Saknas filen används en kort reservprompt i `AiService`, så tjänsten startar ändå.

---

## Tester

```bash
cd ai-service
mvn test
```

| Testfil | Vad den täcker |
|---|---|
| `AiControllerTest` | Endpointens svar, avtalslistan läggs i kontexten |
| `ProductServiceClientTest` | Hämtning, token-vidarebefordran, fel |
| `ProductFilterTest` / `ProductFilterCsvTest` | Filtrering på kostpreferenser |
| `RecipeValidatorTest` | Fältgränser, enheter, ogiltiga värden |
| `RecipeContentParserTest` | JSON, ```-block, error-format, listor |
| `SecurityConfigTest` | Att anrop utan token nekas |

Testerna mockar modellanropet – CI behöver ingen riktig API-nyckel och kostar ingenting.

---

## Felsökning

| Symptom | Trolig orsak |
|---|---|
| `401` från ai-service | Ingen/utgången token – kontrollera inloggning |
| `409 PRODUCT_LIST_REQUIRED` | Avtalslistan är tom – ladda upp en CSV i Avtalslista |
| `502 PRODUCT_SERVICE_ERROR` | product-service nere, eller fel image (saknar token-vidarebefordran) |
| `422 AI_INVALID_RECIPE` | Modellen svarade utanför formatet – läs `detail`, ofta modellens egen text |
| `422 AI_INPUT_TOO_LARGE` | Underlaget för stort – korta frågan |
| Tomt/konstigt svar | Byt modell med `OPENROUTER_MODEL` och testa igen |
| Ändringar syns inte | `docker compose up -d` bygger inte om – använd `--build` |
