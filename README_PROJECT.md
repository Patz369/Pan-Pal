# Måltidsplaneraren

Måltidsplaneraren består av en React-frontend och tre Spring Boot-tjänster för produkter, måltidsplanering och AI. Med Docker Compose kan du bygga och starta dem tillsammans med deras två MySQL-databaser och en lokal Keycloak-miljö. Den här guiden beskriver hur du kommer igång och löser vanliga problem vid lokal körning.

## Innan du börjar

Du behöver Git och Docker Desktop med Docker Compose. Docker Desktop ska vara igång och använda Linux-containrar. Java, Maven och Node.js finns i Docker-imagerna och behöver inte installeras separat för den här körningen.

Öppna en terminal i **repots rot**, där `compose.yaml` ligger. Kommandona nedan är skrivna för PowerShell. Kontrollera att Docker är tillgängligt med:

```powershell
docker --version
docker compose version
```

## Förbered din lokala konfiguration

Alla variabler för lokal körning och driftsättning finns i [överlämningens miljövariabeltabeller](docs/overlamning.md#miljövariabler-och-hemligheter).

Lösenord och API-nycklar läses från `.env` i repots rot. Skapa filen från mallen om du inte redan har en:

```powershell
Copy-Item .env.example .env
```

Om `.env` redan finns, komplettera den i stället för att kopiera över den. Öppna filen och kontrollera följande värden:

| Variabel | Vad den används till |
| --- | --- |
| `PRODUCT_DB_PASSWORD` | Lösenord för `product_user` i produktdatabasen |
| `MEAL_PLANNING_DB_PASSWORD` | Lösenord för `meal_planning_user` i måltidsdatabasen |
| `MYSQL_ROOT_PASSWORD` | Root-lösenord för båda MySQL-containrarna |
| `OPENROUTER_API_KEY` | API-nyckel för riktiga anrop från AI-tjänsten |
| `SPOONACULAR_API_KEY` | Valfri nyckel som ai-service använder för matfakta och skämt i sidopanelen |
| `KEYCLOAK_ADMIN_PASSWORD` | Lokalt adminlösenord för Keycloak; standard `local-admin-password` om variabeln saknas |

Rotens `.env.example` innehåller de fyra obligatoriska variablerna och ett exempel på Keycloaks adminlösenord. Övriga AI-inställningar, som modell och max antal svarstokens, använder standardvärden från `ai-service/src/main/resources/application.yml`. Frontendens backend-adresser anges direkt i `compose.yaml`.

Compose skickar bara vidare de variabler som anges under respektive tjänsts `environment`. Rotens `.env` skickas alltså inte automatiskt till alla containrar. `.env` ignoreras av Git och ska inte committas; `.env.example` är en mall utan riktiga hemligheter. Lägg aldrig hemligheter i `VITE_`-variabler, eftersom de är tillgängliga i webbläsaren.

Exempelvärdena för databaserna kan användas för lokal utveckling. För AI-anrop behöver du en giltig OpenRouter-nyckel. Fråga den som arbetar med AI-delen om gruppens upplägg för nycklar.

Vill du bara kontrollera att systemet startar kan du tillfälligt använda:

```dotenv
OPENROUTER_API_KEY=local-placeholder
```

Med platshållaren startar AI-tjänsten, men riktiga AI-anrop fungerar inte.

### Frontendens anslutning till backend

I Compose ligger AI-tjänsten på port **8083** och produkttjänsten på **8082**. Frontend får adresserna som build-argument, som redan finns under `frontend` i `compose.yaml`:

```yaml
    build:
      context: ./frontend
      args:
        VITE_AI_SERVICE_URL: http://localhost:8083
        VITE_PRODUCT_SERVICE_URL: http://localhost:8082
```

Adresserna bakas in när frontend byggs, eftersom den serveras som färdiga filer av nginx. Ändras en adress måste frontend byggas om med `docker compose up --build -d frontend`.

Adresserna använder `localhost` eftersom anropet görs av webbläsaren på din dator. Backendtjänster som anropar varandra inne i Docker använder i stället tjänstenamn och intern port, exempelvis `http://product-service:8080`.

## Bygg och starta systemet

Kör från repots rot:

```powershell
docker compose config --quiet
docker compose up --build -d
```

Första kommandot kontrollerar konfigurationen och att obligatoriska variabler finns. Det andra bygger imagerna och startar containrarna i bakgrunden. Första körningen kan ta några minuter eftersom Docker behöver ladda ned imager och projektens beroenden.

Kontrollera sedan statusen:

```powershell
docker compose ps -a
```

De två MySQL-databaserna ska visa `healthy` och de fyra applikationscontainrarna samt Keycloak ska vara `Up`. Vänta även på att Keycloaks discovery-endpoint svarar innan inloggning testas. Om en tjänst visar `Exited` har den stannat; läs dess loggar enligt felsökningsavsnittet. Texten `Started` från uppstarten betyder bara att containern startades, inte att applikationen fortsatte fungera.

Öppna [Måltidsplaneraren](http://localhost:5173) i webbläsaren. Frontend körs redan i Docker, så du behöver inte samtidigt starta den med `npm run dev`.

På en ny installation, öppna **Produktlista** och ladda upp din avtalslista som CSV innan du börjar skapa recept. Den uppladdade listan finns kvar så länge produktdatabasen finns kvar.

## Kontrollera att tjänsterna svarar

| Del | Adress från din dator |
| --- | --- |
| Frontend | [localhost:5173](http://localhost:5173) |
| Produkt-API | [localhost:8082/api/products](http://localhost:8082/api/products) |
| Produkt-hälsokontroll | [localhost:8082/api/health](http://localhost:8082/api/health) |
| Meal-planning-hälsokontroll | [localhost:8081/api/health](http://localhost:8081/api/health) |
| AI-hälsokontroll | [localhost:8083/api/health](http://localhost:8083/api/health) |
| Keycloak admin | [localhost:8084/admin/](http://localhost:8084/admin/) |
| Produktdatabas | `localhost:3307`, databas `product_db` |
| Måltidsdatabas | `localhost:3308`, databas `meal_planning_db` |

En tom produktlista (`[]`) är ett giltigt svar om inga produkter har sparats. AI-hälsokontrollen visar att tjänsten svarar, men kontrollerar inte API-nyckeln eller anslutningen till OpenRouter. Det kräver ett riktigt AI-anrop.

Keycloak har ett förkonfigurerat realm och klienter. Se [Keycloak-guiden](keycloak/README.md) för testanvändare, verifiering och värden till frontend/backend. Inloggning i själva appen och tokenvalidering i backend implementeras separat.

Databasportarna 3307 och 3308 används när du ansluter från exempelvis IntelliJs databasverktyg. Applikationerna i Docker ansluter direkt till respektive databascontainer på port 3306. En separat lokal MySQL-container på port 3306 behövs inte för Compose-körningen.

## Driftsättning på Railway

Hela systemet körs som ett Railway-projekt med en tjänst per del. Alla kodtjänster kopplas till samma GitHub-repo och pekar på sin egen mapp med **Root Directory**. Railway bygger då `Dockerfile` i den mappen. `compose.yaml` används inte på Railway.

![Railway-projektet med alla tjänster](docs/images/example.png)

### Tjänster

| Tjänst | Källa | Root Directory | Target port (Networking) |
| --- | --- | --- | --- |
| `MySQL` | Database → MySQL | – | – |
| `keycloak` | GitHub-repot | `/keycloak` | `8080` |
| `product-service` | GitHub-repot | `/product-service` | `8080` |
| `ai-service` | GitHub-repot | `/ai-service` | `8080` |
| `meal-planning-service` | GitHub-repot | `/meal-planning-service` | `8080` |
| `frontend` | GitHub-repot | `/frontend` | `80` |

Döp tjänsterna exakt som i tabellen. Referenser som `${{MySQL.MYSQLHOST}}` använder tjänstens namn. Skapa kodtjänsterna med **Empty Service** och koppla repot under **Settings → Source**, så byggs inget förrän Root Directory är satt. Sätt gärna **Watch Paths**, t.ex. `/product-service/**`, så byggs bara den tjänst som ändrats.

![+ Create: Empty Service för kodtjänsterna, Database för MySQL](docs/images/create.png)

![Settings → Source: repot, Root Directory och branch för en tjänst](docs/images/microservice_setup.png)

### Steg för steg

1. Skapa `MySQL` och de fem kodtjänsterna enligt tabellen.
2. Fyll i variablerna som **inte** är publika adresser och driftsätt. Det gör inget om något kraschar första gången.
3. Klicka **Settings → Networking → Generate Domain** på keycloak, frontend och de tre backendtjänsterna.
4. Fyll i variablerna med de publika adresserna och driftsätt igen. Frontend måste byggas om när en `VITE_`-variabel ändras.

![Settings → Networking: Generate Domain och target port](docs/images/networking.png)

Variablerna klistras enklast in via **Variables → RAW Editor**. `<keycloak-domän>` osv. nedan är adresserna från steg 3, utan avslutande `/`.

![Variables: Raw Editor för att klistra in alla variabler på en gång](docs/images/env_raw.png)

### Miljövariabler

**MySQL**: skapas automatiskt av Railway. Fyll inte i dem själv.

| Variabel | Förklaring |
| --- | --- |
| `MYSQL_DATABASE` | Standarddatabasen som Railway skapar |
| `MYSQL_ROOT_PASSWORD` | Lösenord för root, genererat av Railway |
| `MYSQL_URL` | Färdig anslutningsadress byggd av variablerna nedan |
| `MYSQLDATABASE` | Samma som `MYSQL_DATABASE` |
| `MYSQLHOST` | Databasens interna adress i Railways privata nätverk |
| `MYSQLPASSWORD` | Samma som `MYSQL_ROOT_PASSWORD` |
| `MYSQLPORT` | Databasens port, `3306` |
| `MYSQLUSER` | Databasanvändaren, `root` |

**keycloak**

| Variabel | Förklaring |
| --- | --- |
| `KC_BOOTSTRAP_ADMIN_USERNAME` | Användarnamn för Keycloaks adminkonsol |
| `KC_BOOTSTRAP_ADMIN_PASSWORD` | Lösenord för adminkonsolen. Välj ett starkt, adressen är publik. |
| `KC_PROXY_HEADERS` | `xforwarded`, eftersom Railway ligger framför Keycloak som proxy |
| `DEMO_USER_PASSWORD` | Lösenord för användaren `demo` i realm-filen |
| `KC_HOSTNAME` | `https://<keycloak-domän>`, Keycloaks egen publika adress |
| `FRONTEND_URL` | `https://<frontend-domän>`, tillåten redirect-adress för inloggningen |

**product-service**

| Variabel | Förklaring |
| --- | --- |
| `PORT` | `8080`, porten tjänsten lyssnar på |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/product_db?createDatabaseIfNotExist=true`. Databasen skapas automatiskt. |
| `SPRING_DATASOURCE_USERNAME` | `${{MySQL.MYSQLUSER}}`, hämtas från MySQL-tjänsten |
| `SPRING_DATASOURCE_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}`, hämtas från MySQL-tjänsten |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update`, så att tabellerna skapas vid start |
| `KEYCLOAK_ISSUER_URI` | `https://<keycloak-domän>/realms/meal-planner`. Måste matcha `iss` i token exakt. |
| `KEYCLOAK_JWK_SET_URI` | `https://<keycloak-domän>/realms/meal-planner/protocol/openid-connect/certs`, Keycloaks publika nycklar |
| `APP_CORS_ALLOWED_ORIGINS` | `https://<frontend-domän>`, den adress webbläsaren får anropa från |

**ai-service**

| Variabel | Förklaring |
| --- | --- |
| `PORT` | `8080` |
| `OPENROUTER_API_KEY` | Nyckeln till OpenRouter. Skrivs bara in här, aldrig i repot. |
| `SPOONACULAR_API_KEY` | Nyckeln till Spoonacular för matfakta och skämt i sidopanelen. Sätts bara i ai-service. |
| `PRODUCT_SERVICE_URL` | `http://${{product-service.RAILWAY_PRIVATE_DOMAIN}}:8080`, intern adress till product-service |
| `KEYCLOAK_ISSUER_URI` | Som för product-service |
| `KEYCLOAK_JWK_SET_URI` | Som för product-service |
| `APP_CORS_ALLOWED_ORIGINS` | Som för product-service |

**meal-planning-service**

| Variabel | Förklaring |
| --- | --- |
| `PORT` | `8080` |
| `SPRING_DATASOURCE_URL` | Som för product-service, men med databasnamnet `meal_planning_db` |
| `SPRING_DATASOURCE_USERNAME` | `${{MySQL.MYSQLUSER}}` |
| `SPRING_DATASOURCE_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` |
| `PRODUCT_SERVICE_URL` | `http://${{product-service.RAILWAY_PRIVATE_DOMAIN}}:8080`, intern adress till product-service |
| `AI_BASEURL` | `http://${{ai-service.RAILWAY_PRIVATE_DOMAIN}}:8080`, intern adress till ai-service |
| `KEYCLOAK_ISSUER_URI` | Som för product-service |
| `KEYCLOAK_JWK_SET_URI` | Som för product-service |
| `APP_CORS_ALLOWED_ORIGINS` | Som för product-service |

**frontend**: bakas in när frontend byggs. Lägg aldrig hemligheter här, de hamnar i webbläsaren.

| Variabel | Förklaring |
| --- | --- |
| `VITE_KEYCLOAK_URL` | `https://<keycloak-domän>` |
| `VITE_PRODUCT_SERVICE_URL` | `https://<product-service-domän>` |
| `VITE_AI_SERVICE_URL` | `https://<ai-service-domän>` |
| `VITE_MEAL_PLANNING_SERVICE_URL` | `https://<meal-planning-service-domän>` |

### Kontrollera driftsättningen

1. `https://<keycloak-domän>/realms/meal-planner` svarar med JSON.
2. `https://<tjänst-domän>/api/health` svarar `{"status":"UP","service":"<tjänstens namn>"}` för de tre backendtjänsterna.
3. Frontendens adress visar Keycloaks inloggning. Logga in som `demo`.

### Vanliga fel

| Symptom | Orsak |
| --- | --- |
| *Railpack could not determine how to build the app* | Root Directory saknas |
| *Application failed to respond* | Fel target port under Networking |
| Frontend skickar till `localhost` vid inloggning | `VITE_`-variablerna saknades när frontend byggdes. Fyll i dem och driftsätt om. |
| 401 trots inloggning | `KEYCLOAK_ISSUER_URI` matchar inte Keycloaks publika adress |
| CORS-fel i webbläsaren | `APP_CORS_ALLOWED_ORIGINS` saknas eller slutar med `/` |
| Användare skapade i Keycloaks konsol är borta | Keycloak sparar i containern. En ny deploy nollställer allt utom realm-filen och `demo`. |

### Stänga av

Gör **Remove** på den aktiva deploymenten under **Deployments** för varje tjänst. Tjänsten, variablerna och domänerna finns kvar, och **Redeploy** startar den igen. Stäng av **Auto deploys** under **Settings → Source** om tjänsterna inte ska startas av en merge till `main`.

![Deployments: Remove stoppar den körande deploymenten, Redeploy startar den igen](docs/images/remove.png)

## När du arbetar vidare

Efter ändringar i koden eller Docker-konfigurationen bygger och startar du om med:

```powershell
docker compose up --build -d
```

Koden kopieras in vid imagebygget. Ändringar på datorn syns därför inte automatiskt i containrarna. Det gäller även frontend, som byggs och serveras av nginx.

För att stoppa och ta bort containrarna:

```powershell
docker compose down
```

Databasernas innehåll ligger kvar i namngivna Docker-volymer. När du vill fortsätta utan kodändringar räcker:

```powershell
docker compose up -d
```

Imagebygget hoppar över backendtesterna. En lyckad Docker-build ersätter därför inte testkörningen i CI.

## Om något inte fungerar

Börja med status och de senaste loggarna:

```powershell
docker compose ps -a
docker compose logs --tail 100
```

För att följa en viss tjänst medan den körs:

```powershell
docker compose logs -f product-service
```

Byt till exempel till `meal-planning-service` eller `ai-service` för deras loggar. Ctrl+C avslutar loggvisningen utan att stoppa containern.

### En miljövariabel saknas

Kontrollera att `.env` ligger bredvid `compose.yaml` och att variabeln har ett värde. När projektet ändras kan du behöva komplettera din `.env` med nya variabler från `.env.example`.

Använd `docker compose config --quiet` för validering. Utan `--quiet` kan kommandot skriva ut lösenord och API-nycklar, så dela inte den utskriften.

### En port är upptagen

Stoppa processen eller containern som redan använder porten. Undvik att köra frontend både via Docker och med `npm run dev` på samma port.

### Tjänsterna stannar med Access denied for user

Kontrollera databaslösenorden. MySQL skapar användare och lösenord när databasvolymen initieras första gången. Att ändra `.env` och bygga om imagen ändrar inte lösenorden som redan finns i databasen.

För att behålla data kan du återställa de ursprungliga lösenorden i `.env` och köra `docker compose up -d`. Om lösenorden ska bytas behöver de även uppdateras i MySQL.

Om du kan kasta all lokal databasdata kan du i stället börja om med tomma databaser:

**Följande raderar både produktdatabasen, måltidsdatabasen och alla lokala Keycloak-data, inklusive användare och inställningar.**

```powershell
docker compose down -v
docker compose up --build -d
```

Databaserna skapas då på nytt med värdena från din aktuella `.env`.

### AI-anrop misslyckas

Kontrollera att `OPENROUTER_API_KEY` är giltig och att frontend använder port 8083 enligt konfigurationen ovan. Läs sedan loggarna för `ai-service`. En fungerande hälsokontroll betyder inte att ett anrop till AI-leverantören kommer att lyckas.

## Omfattning

Guiden gäller lokal utveckling med Docker Compose. Körning av backend direkt från IntelliJ behöver egna lokala databasinställningar; Compose ändrar inte dem automatiskt. Keycloak-konfiguration finns, men integration med frontend/backend tillkommer i separata uppgifter. Driftsättning av applikationstjänsterna beskrivs under [Driftsättning på Railway](#driftsättning-på-railway); driftsättning av Keycloak tillkommer separat.
