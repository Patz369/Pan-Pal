# meal-planning-service

Tjänsten som **orkestrerar måltidsplaneringen**: den verifierar och prissätter recept mot användarens avtalslista i product-service, räknar ut näringsvärden och sparar recept och veckomenyer per användare. Den kan också hämta receptförslag från ai-service.

| | |
|---|---|
| Port lokalt | `8081` (i Docker internt `8080`) |
| Databas | MySQL, `meal_planning_db` |
| Kontrakt | [recipe.md](../docs/contracts/recipe.md), [weekly-menu.md](../docs/contracts/weekly-menu.md), [nutrition-estimate.md](../docs/contracts/nutrition-estimate.md), [error.md](../docs/contracts/error.md), [health.md](../docs/contracts/health.md) |
| Säkerhet | JWT från Keycloak, audience `meal-planning-service` |

## Innehåll

- [Arkitektur](#arkitektur)
- [API](#api)
- [Kommunikation med andra tjänster](#kommunikation-med-andra-tjänster)
- [Säkerhet](#säkerhet)
- [Köra lokalt](#köra-lokalt)
- [Tester](#tester)
- [Kända avvikelser](#kända-avvikelser)

## Arkitektur

Koden är uppdelad efter ansvar under `se.edugrade.mealplanningservice`:

| Paket | Innehåll |
|---|---|
| `controller` | `RecipeController` (spara, lista, söka, ändra, ta bort), `RecipeSuggestionController`, `RecipeNutritionController` och `WeeklyMenuController` |
| `service` | `RecipeService` (verifierar och prissätter recept), `RecipeSuggestionService`, `RecipeNutritionService` och `WeeklyMenuService` |
| `client` | `ProductServiceClient` och `AiServiceClient`. Skickar vidare användarens JWT. |
| `model` | Entiteterna `Recipe`, `RecipeIngredient`, `WeeklyMenu`, `MealSlot` och enumerna `RecipeStatus`, `MenuTheme` |
| `repository` | `RecipeRepository` och `WeeklyMenuRepository` (Spring Data JPA) |
| `dto` | Request- och svarsobjekt enligt kontrakten |
| `config` | `SecurityConfig` (JWT, CORS) och `ProductServiceConfig` (adress och timeout) |
| `exception` | `GlobalExceptionHandler`: alla fel som `ProblemDetail` med `code` |
| `health` | `HealthController` för Railways healthcheck |

Recept och veckomenyer sparas med `createdBy`, alltså användaren från JWT:n. Det är så tjänsten håller isär användarnas data.

## API

Alla svar följer kontrakten i `docs/contracts`. Fälten beskrivs där och upprepas inte här.

| Metod och sökväg | Inloggning | Svar |
|---|---|---|
| `POST /api/recipes` | krävs | `201` med det sparade receptet. Namn, enhet och pris hämtas från avtalslistan. Kostnad räknas på exakt använd mängd. |
| `GET /api/recipes` | krävs | `200` med användarens sparade recept |
| `GET /api/recipes?search=<text>` | krävs | `200` med recept vars namn innehåller texten (skiftlägesokänsligt). Tom söktext ger alla. |
| `PUT /api/recipes/{id}` | krävs | `200` med det ändrade receptet |
| `DELETE /api/recipes/{id}` | krävs | `204` |
| `POST /api/recipes/suggest` | krävs | `200` med ett receptförslag från ai-service |
| `POST /api/recipes/nutrition-estimate` | krävs | `200` med uppskattade näringsvärden per portion, se [nutrition-estimate.md](../docs/contracts/nutrition-estimate.md) |
| `POST /api/weekly-menus` | krävs | `201` med den sparade veckomenyn |
| `GET /api/weekly-menus` | krävs | `200` med användarens veckomenyer, senaste vecka först |
| `GET /api/weekly-menus/{id}` | krävs | `200` med veckomenyn |
| `PUT /api/weekly-menus/{id}` | krävs | `200` med den uppdaterade veckomenyn |
| `DELETE /api/weekly-menus/{id}` | krävs | `204`. Sparade recept ligger kvar. |
| `GET /api/health` | nej | `200` med `{ "status": "UP", "service": "meal-planning-service" }` |

### Fel

Alla fel är `ProblemDetail` (RFC 9457) med fältet `code`, enligt [error.md](../docs/contracts/error.md).

| Status | `code` | När |
|---|---|---|
| `400` | `VALIDATION_FAILED` | Ett eller flera fält i anropet är ogiltiga |
| `400` | `INVALID_JSON` | Anropet går inte att läsa som JSON |
| `401` | – | Token saknas, har gått ut, har fel utfärdare eller fel audience |
| `404` | `RECIPE_NOT_FOUND` | Receptet finns inte eller tillhör en annan användare |
| `404` | `WEEKLY_MENU_NOT_FOUND` | Veckomenyn finns inte eller tillhör en annan användare |
| `409` | `PRODUCT_LIST_REQUIRED` | Användaren har ingen avtalslista uppladdad |
| `422` | `UNKNOWN_ARTICLE` | En ingrediens finns inte i avtalslistan |
| `422` | `UNIT_MISMATCH` | Ingrediensens enhet matchar inte produktens |
| `502` | `PRODUCT_SERVICE_ERROR`, `INVALID_PRODUCT_DATA` | product-service svarade med fel eller oväntad data |
| `503` | `PRODUCT_SERVICE_UNAVAILABLE` | product-service går inte att nå |
| `504` | `PRODUCT_SERVICE_TIMEOUT` | product-service svarade inte i tid |
| `500` | `INTERNAL_ERROR` | Oväntat fel. Detaljerna loggas, men visas inte för anroparen. |

## Kommunikation med andra tjänster

meal-planning-service anropas av frontend och anropar product-service och ai-service. Den skickar vidare **användarens egen token**, så den ser samma avtalslista som användaren.

```mermaid
flowchart LR
  KC[Keycloak]
  FE[frontend]
  MP[meal-planning-service]
  PS[product-service]
  AI[ai-service]
  DB[(MySQL<br/>meal_planning_db)]

  KC -. JWT .-> FE
  FE -- "/api/recipes<br/>/api/weekly-menus" --> MP
  MP -- "GET /api/products<br/>(användarens JWT)" --> PS
  MP -- "POST /api/ai/recipes<br/>(användarens JWT)" --> AI
  MP --> DB
```

| Anropar | Endpoint | Använder |
|---|---|---|
| product-service | `GET /api/products` | Artikelnummer, namn, enhet, förpackningsmängd, pris och näringsvärden för att verifiera och prissätta recept och räkna näringsvärden |
| ai-service | `POST /api/ai/recipes` | Receptförslag via `POST /api/recipes/suggest` |

Mellan backendtjänsterna används den interna adressen: `http://product-service:8080` och `http://ai-service:8080` i Docker, och `http://${{<tjänst>.RAILWAY_PRIVATE_DOMAIN}}:8080` på Railway.

## Säkerhet

- **Inloggning:** alla endpoints utom `/api/health` kräver en giltig JWT från Keycloak-realmen `meal-planner`. Signaturen kontrolleras mot `KEYCLOAK_JWK_SET_URI`, och `iss` måste matcha `KEYCLOAK_ISSUER_URI`.
- **Audience:** token måste innehålla `meal-planning-service` i `aud`.
- **Ägare:** användaren kan bara läsa, söka i, ändra och ta bort sina egna recept och veckomenyer. En veckomeny kan bara länka till användarens egna sparade recept.
- **CORS:** bara adresserna i `APP_CORS_ALLOWED_ORIGINS` får anropa från en webbläsare. Lokalt är det `http://localhost:5173`.

## Köra lokalt

### Med Docker Compose (rekommenderat)

Från projektets rot, med en `.env` som innehåller `MEAL_PLANNING_DB_PASSWORD` och `MYSQL_ROOT_PASSWORD` (se `.env.example`):

```bash
docker compose up -d --build keycloak product-service ai-service meal-planning-service
docker compose logs -f meal-planning-service
```

Compose startar databaserna automatiskt före tjänsterna. Tjänsten svarar på `http://localhost:8081`. Kontrollera med `http://localhost:8081/api/health`.

### I IntelliJ

Tjänsten läser `.env` i projektets rot eller i `meal-planning-service/` och ansluter till `jdbc:mysql://localhost:3308/meal_planning_db` med användaren `meal_planning_user`. Starta databasen och de andra tjänsterna med Compose först:

```bash
docker compose up -d --build meal-planning-db keycloak product-service ai-service
```

Sätt `PORT=8081` i körkonfigurationen (Environment variables), eftersom frontend anropar tjänsten på port `8081`. Kör sedan `MealPlanningServiceApplication`.

### Miljövariabler

| Variabel | Lokalt | Railway |
|---|---|---|
| `PORT` | `8080` som standard, sätt `8081` i IntelliJ | `8080` |
| `MEAL_PLANNING_DB_PASSWORD` | Lösenordet till `meal_planning_user`, i `.env` | – |
| `SPRING_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | Sätts av Compose | Från MySQL-tjänsten, se [README_PROJECT.md](../README_PROJECT.md) |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` | `update` |
| `PRODUCT_SERVICE_URL` | `http://localhost:8082` som standard | `http://${{product-service.RAILWAY_PRIVATE_DOMAIN}}:8080` |
| `PRODUCT_SERVICE_TIMEOUT_MS` | `3000` som standard | `3000` som standard |
| `AI_BASEURL` | `http://localhost:8083` som standard | `http://${{ai-service.RAILWAY_PRIVATE_DOMAIN}}:8080` |
| `KEYCLOAK_ISSUER_URI` | `http://localhost:8084/realms/meal-planner` | `https://<keycloak-domän>/realms/meal-planner` |
| `KEYCLOAK_JWK_SET_URI` | `http://localhost:8084/realms/meal-planner/protocol/openid-connect/certs` | `https://<keycloak-domän>/realms/meal-planner/protocol/openid-connect/certs` |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:5173` som standard | `https://<frontend-domän>` |

> **Obs:** variabeln heter `AI_BASEURL` utan understreck mellan BASE och URL. Koden läser `ai.base-url`, och `AI_BASE_URL` skulle inte fungera.

Lösenord och nycklar läggs bara i `.env` (som git ignorerar) eller i Railways variabler, aldrig i koden eller i den här filen.

## Tester

Från projektets rot:

```bash
docker compose up -d meal-planning-db
cd meal-planning-service
./mvnw test
```

> **Obs:** kommandot kräver en JDK (Java 25) i `PATH` eller `JAVA_HOME`. På Windows används `.\mvnw.cmd test`. Finns Java bara i IntelliJ kör du testerna från Maven-fliken: **Maven → meal-planning-service → Lifecycle → test**.
>
> ![Maven-fliken i IntelliJ](../docs/images/maven_intellij.png)

| Testklass | Täcker |
|---|---|
| `MealPlanningServiceApplicationTests` | Att applikationen startar mot databasen |
| `SecurityConfigTest` | Giltig token, saknad token, fel utfärdare, fel audience, utgången token, fel signatur och CORS |
| `RecipeControllerTest` | Spara, lista, söka, ändra och ta bort recept via HTTP, att bara egna recept visas, `401` utan inloggning och CORS |
| `RecipeNutritionControllerTest` | Näringsberäkning för kg, liter och styck, delvisa och saknade värden, saknad avtalslista och felkoder |
| `WeeklyMenuControllerIntegrationTest` | Skapa, ändra och läsa veckomenyer med teman och måltidsrutor, mot en H2-databas. Andra användares menyer och recept nekas. |
| `RecipeServiceTest` | Verifiering och prissättning mot avtalslistan: okänd artikel, fel enhet, saknat pris, product-service nere. Hämta, söka, ändra och ta bort. |
| `RecipeSuggestionServiceTest` | Att kostpreferenser valideras och skickas till ai-service |
| `RecipeRepositoryTest` | Att ingredienser sparas och tas bort med receptet, att bara sparade recept hämtas och att sökningen inte hittar andras recept |
| `ProductServiceClientTest` | Hämtning av avtalslistan och att fel, avbrott och timeout blir rätt felkod |
| `AiServiceClientTest` | Att receptförslaget tas emot, att preferenser och användarens token skickas med och att fel från ai-service ger ett undantag |
| `RecipeTest`, `RecipeIngredientTest` | Kostnad totalt och per portion, avrundning och ogiltiga värden |

`MealPlanningServiceApplicationTests` behöver MySQL och körs fullt ut i CI. Lokalt kräver det att `meal-planning-db` är igång. Övriga tester använder mockar eller H2.

## Kända avvikelser

| Var | Avvikelse |
|---|---|
| `SaveRecipeRequest` | Godkänner `amount` = 0 och en tom `ingredients`-lista. [recipe.md](../docs/contracts/recipe.md) kräver mer än 0 och minst en ingrediens. Avvikelsen står även i kontraktet. |
| `POST /api/recipes/suggest` | Används inte av frontend idag. Frontend hämtar recept direkt från ai-service (`POST /api/ai/chat`). |
