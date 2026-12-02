# product-service

Tjänsten som äger **avtalslistan**: de produkter, priser, näringsvärden och allergenuppgifter som recepten i Pot Patrol bygger på. Varje användare har en egen avtalslista som laddas upp som CSV.

| | |
|---|---|
| Port lokalt | `8082` (i Docker internt `8080`) |
| Databas | MySQL, `product_db`, tabellen `product` |
| Kontrakt | [product.md](../docs/contracts/product.md), [error.md](../docs/contracts/error.md), [health.md](../docs/contracts/health.md) |
| Säkerhet | JWT från Keycloak, audience `product-service` |

## Innehåll

- [Arkitektur](#arkitektur)
- [API](#api)
- [Kommunikation med andra tjänster](#kommunikation-med-andra-tjänster)
- [Säkerhet](#säkerhet)
- [Import av avtalslistan](#import-av-avtalslistan)
- [Köra lokalt](#köra-lokalt)
- [Tester](#tester)
- [Kända avvikelser](#kända-avvikelser)

## Arkitektur

Koden är uppdelad efter ansvar under `se.edugrade.productservice`:

| Paket | Innehåll |
|---|---|
| `product.web` | `ProductController` (hämta och söka) och `ProductResource`, som är svarsformen enligt kontraktet |
| `product.application` | `ProductService`, sökning och mappning från entitet till `ProductResource` |
| `product.domain` | Entiteten `Product`, `ProductCategory`, `UnitType` och `NutritionEstimate` |
| `product.persistence` | `ProductRepository` (Spring Data JPA). Alla frågor filtrerar på ägaren. |
| `productimport` | `ProductImportController`, `ProductListImportService` (byter ut listan) och `ProductImportService` (läser och validerar CSV) |
| `config` | `SecurityConfig`: JWT, CORS och vilka endpoints som kräver inloggning |
| `exception` | `GlobalExceptionHandler`: alla fel som `ProblemDetail` med `code` |
| `health` | `HealthController` för Railways healthcheck |

Varje produkt sparas med `owner_subject`, alltså `sub` från användarens JWT. Det är så tjänsten håller isär användarnas listor.

## API

Alla svar följer kontrakten i `docs/contracts`. Fälten i en produkt beskrivs i [product.md](../docs/contracts/product.md) och upprepas inte här.

| Metod och sökväg | Inloggning | Svar |
|---|---|---|
| `GET /api/products` | krävs | `200` med användarens alla produkter som en lista av `Product`. Tom lista om ingen avtalslista är uppladdad. |
| `GET /api/products?search=<text>` | krävs | `200` med träffar. Ett exakt artikelnummer (skiftlägesokänsligt) ger den produkten, annars söks namn som innehåller texten. Tom söktext ger alla produkter. |
| `POST /api/products/import` | krävs | `200` med `{ "importedProducts": 395 }`. Tar emot en CSV som `multipart/form-data` i fältet `file` och ersätter användarens hela avtalslista. |
| `GET /api/health` | nej | `200` med `{ "status": "UP", "service": "product-service" }` |

### Fel

Alla fel är `ProblemDetail` (RFC 9457) med fältet `code`, enligt [error.md](../docs/contracts/error.md).

| Status | `code` | När |
|---|---|---|
| `400` | `INVALID_PRODUCT_LIST` | Den uppladdade filen gick inte att läsa. `detail` anger rad och orsak, t.ex. `Importen stoppades: rad 12 (AVT-0042): ogiltigt tal. Listan är oförändrad.` |
| `401` | – | Token saknas, har gått ut, har fel utfärdare eller fel audience |
| `500` | `INTERNAL_ERROR` | Oväntat fel. Detaljerna loggas, men visas inte för anroparen. |

## Kommunikation med andra tjänster

product-service anropar inga andra tjänster. Den anropas av frontend, ai-service och meal-planning-service. De två backendtjänsterna skickar vidare **användarens egen token**, så de ser samma avtalslista som användaren.

```mermaid
flowchart LR
    KC[Keycloak]
    FE[frontend]
    AI[ai-service]
    MP[meal-planning-service]
    PS[product-service]
    DB[(MySQL<br/>product_db)]

    KC -. JWT .-> FE
    FE -- "GET /api/products<br/>POST /api/products/import" --> PS
    FE -- "POST /api/ai/chat" --> AI
    FE -- "POST /api/recipes" --> MP
    AI -- "GET /api/products<br/>(användarens JWT)" --> PS
    MP -- "GET /api/products<br/>(användarens JWT)" --> PS
    PS --> DB
```

| Anropare | Endpoint | Använder |
|---|---|---|
| frontend | `GET /api/products`, `?search=`, `POST /api/products/import` | Produktlistan, sökningen och allergenerna i receptvyerna. Importen från sidan Avtalslista. |
| ai-service | `GET /api/products` | Artikelnummer, namn och enhet till AI-prompten. `productCategory`, `allergens` och namn för att filtrera bort produkter enligt kostpreferenser ([recipe.md](../docs/contracts/recipe.md#filtrering-av-avtalslistan)). |
| meal-planning-service | `GET /api/products` | Artikelnummer, namn, enhet, förpackningsmängd, pris och `nutritionEstimate`, för att verifiera och prissätta sparade recept och räkna näringsvärden |

Är avtalslistan tom svarar product-service med en tom lista. Det är ai-service och meal-planning-service som då svarar `409 PRODUCT_LIST_REQUIRED` till frontend.

Mellan backendtjänsterna används den interna adressen: `http://product-service:8080` i Docker och `http://${{product-service.RAILWAY_PRIVATE_DOMAIN}}:8080` på Railway.

## Säkerhet

- **Inloggning:** alla endpoints utom `/api/health` kräver en giltig JWT från Keycloak-realmen `meal-planner`. Signaturen kontrolleras mot Keycloaks publika nycklar (`KEYCLOAK_JWK_SET_URI`), och `iss` måste matcha `KEYCLOAK_ISSUER_URI` exakt.
- **Audience:** token måste innehålla `product-service` i `aud`. Ett token som bara är utfärdat för en annan tjänst nekas.
- **Ägare:** token måste ha ett `sub`. Användaren kan bara läsa, söka i och ersätta sin egen avtalslista.
- **Tillståndslöst:** ingen session eller cookie. CSRF-skyddet är avstängt, eftersom token alltid skickas i `Authorization`-headern.
- **CORS:** bara adresserna i `APP_CORS_ALLOWED_ORIGINS` får anropa från en webbläsare. Lokalt är det `http://localhost:5173`.

## Import av avtalslistan

Filen är en CSV med **semikolon** som avgränsare och en rubrikrad. Kolumnerna hittas på rubrik, så ordningen spelar ingen roll. Excels "CSV UTF-8" fungerar direkt, eftersom det osynliga BOM-tecknet först i filen tas bort.

| Kolumn | Krävs | Används till |
|---|---|---|
| `Artikelnummer` | ja | Unik nyckel. Rader utan artikelnummer, t.ex. kategorirubriker, hoppas över. |
| `Benämning` | ja | `articleName` |
| `Kategori` | ja | `productCategory`, måste matcha en kategori i `ProductCategory` |
| `Enhet` | ja | `unit`: `kg`, `L` eller `st` |
| `Total nettomängd` | ja | `unitQuantity`, förpackningens mängd i `Enhet` |
| `Pris per försäljningsenhet (kr)` | ja | `priceSEK` |
| `Näringsvärden (fiktiva uppskattningar)` | nej | `nutritionEstimate`, ett JSON-objekt |
| `Allergener (EU 14, utifrån projektets ingrediensdata)` | nej | `allergens` |

Övriga kolumner i avtalslistan, som förvaring och ursprungsland, läses inte.

**Hela filen kontrolleras innan något sparas.** Importen stoppas med `400 INVALID_PRODUCT_LIST` om:
- en obligatorisk kolumn saknas på en rad
- ett tal, en enhet eller en kategori är ogiltig
- samma artikelnummer finns två gånger (skiftlägesokänsligt)
- näringsvärdena inte är ett giltigt JSON-objekt
- filen är tom eller inte innehåller några produkter

Först när hela filen är giltig tas användarens gamla lista bort och den nya sparas, i samma transaktion. Ett fel lämnar alltså den gamla listan orörd.

Projektets exempellista ligger i `src/main/resources/avtalslista.csv`. Den laddas inte automatiskt, utan laddas upp via sidan Avtalslista i appen.

## Köra lokalt

### Med Docker Compose (rekommenderat)

Från projektets rot, med en `.env` som innehåller `PRODUCT_DB_PASSWORD` och `MYSQL_ROOT_PASSWORD` (se `.env.example`):

```bash
docker compose up -d --build keycloak product-service
docker compose logs -f product-service
```

Compose startar databasen `product-db` (port `3307`) automatiskt före tjänsten. Keycloak (port `8084`) behövs för att få en token. Tjänsten svarar på `http://localhost:8082`.

### I IntelliJ

Profilen `local` är standard. Den läser `.env` i projektets rot eller i `product-service/` och ansluter till `jdbc:mysql://localhost:3307/product_db` med användaren `product_user`. Starta databasen och Keycloak med Compose först:

```bash
docker compose up -d product-db keycloak
```

Kör sedan `ProductServiceApplication`.

### Miljövariabler

| Variabel | Lokalt | Railway |
|---|---|---|
| `PORT` | `8082` som standard | `8080` |
| `PRODUCT_DB_PASSWORD` | Lösenordet till `product_user`, i `.env` | – |
| `SPRING_DATASOURCE_URL`, `_USERNAME`, `_PASSWORD` | Sätts av Compose | Från MySQL-tjänsten, se [README_PROJECT.md](../README_PROJECT.md) |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` | `update` |
| `KEYCLOAK_ISSUER_URI` | `http://localhost:8084/realms/meal-planner` | `https://<keycloak-domän>/realms/meal-planner` |
| `KEYCLOAK_JWK_SET_URI` | `http://localhost:8084/realms/meal-planner/protocol/openid-connect/certs` | `https://<keycloak-domän>/realms/meal-planner/protocol/openid-connect/certs` |
| `APP_CORS_ALLOWED_ORIGINS` | `http://localhost:5173` som standard | `https://<frontend-domän>` |

Lösenord och nycklar läggs bara i `.env` (som git ignorerar) eller i Railways variabler, aldrig i koden eller i den här filen.

## Tester

Från en terminal, i mappen `product-service`:

```bash
./mvnw test
```

> **Obs:** kommandot körs utanför IntelliJ och kräver att en JDK (Java 25) är installerad på datorn och finns i `PATH` eller `JAVA_HOME`. Maven behöver inte installeras separat, eftersom `mvnw` (Maven Wrapper) laddar ner rätt Maven-version själv.
>
> Finns Java och Maven bara i IntelliJ kör du i stället testerna från Maven-fliken i högerkanten: **Maven → product-service → Lifecycle → test**.
>
> ![Maven-fliken i IntelliJ](../docs/images/maven_intellij.png)

| Testklass | Täcker |
|---|---|
| `ProductServiceApplicationTests` | Hela kedjan mot databas: användare kan bara läsa, söka i och ersätta sina egna produkter |
| `SecurityConfigTest` | Giltig token, saknad token, fel utfärdare, fel audience, utgången token, fel signatur och CORS |
| `ProductControllerTest` | Hämtning och sökning via HTTP, inklusive näringsvärden och allergenstatus i svaret |
| `ProductServiceTest` | Sökningen: exakt artikelnummer, namn som innehåller texten, tom söktext och inga träffar |
| `ProductImportControllerTest` | Importen via HTTP: lyckad import, ogiltig fil och anrop utan token |
| `ProductImportServiceTest` | CSV-läsningen: projektets avtalslista, äldre filer utan näringskolumner och ogiltiga näringsvärden |
| `ProductListImportServiceTest` | Att den gamla listan ligger kvar vid ogiltig fil, dubbla artikelnummer och tom fil |

`ProductServiceApplicationTests` behöver en MySQL-databas och körs därför fullt ut i CI. Lokalt kräver det att `product-db` är igång.

## Kända avvikelser

| Var | Avvikelse |
|---|---|
| [product.md](../docs/contracts/product.md), avsnittet Import | Kontraktet beskriver en gemensam avtalslista ("En uppladdad lista sparas i produktdatabasen"). Koden har en egen lista per användare, kopplad till `sub` i JWT:n. Kontraktet behöver uppdateras med ägarskapet. |
