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
| `KEYCLOAK_ADMIN_PASSWORD` | Lokalt adminlösenord för Keycloak; standard `local-admin-password` om variabeln saknas |

Rotens `.env.example` innehåller de fyra obligatoriska variablerna och ett exempel på Keycloaks adminlösenord. Övriga AI-inställningar, som modell och max antal svarstokens, använder standardvärden från `ai-service/src/main/resources/application.yml`. Frontendens AI-adress anges direkt i `compose.yaml`.

Compose skickar bara vidare de variabler som anges under respektive tjänsts `environment`. Rotens `.env` skickas alltså inte automatiskt till alla containrar. `.env` ignoreras av Git och ska inte committas; `.env.example` är en mall utan riktiga hemligheter. Lägg aldrig hemligheter i `VITE_`-variabler, eftersom de är tillgängliga i webbläsaren.

Exempelvärdena för databaserna kan användas för lokal utveckling. För AI-anrop behöver du en giltig OpenRouter-nyckel. Fråga den som arbetar med AI-delen om gruppens upplägg för nycklar.

Vill du bara kontrollera att systemet startar kan du tillfälligt använda:

```dotenv
OPENROUTER_API_KEY=local-placeholder
```

Med platshållaren startar AI-tjänsten, men riktiga AI-anrop fungerar inte.

### Frontendens anslutning till AI

I Compose ligger AI-tjänsten på port **8083**. Frontend får rätt adress genom följande inställning, som redan finns under `frontend` i `compose.yaml`:

```yaml
    environment:
      VITE_AI_SERVICE_URL: http://localhost:8083
```

Adressen använder `localhost` eftersom anropet görs av webbläsaren på din dator. Backendtjänster som anropar varandra inne i Docker använder i stället tjänstenamn och intern port, exempelvis `http://product-service:8080`.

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

## Kontrollera att tjänsterna svarar

| Del | Adress från din dator |
| --- | --- |
| Frontend | [localhost:5173](http://localhost:5173) |
| Produkt-API | [localhost:8082/api/products](http://localhost:8082/api/products) |
| Meal-planning ping | [localhost:8081/api/alive/ping](http://localhost:8081/api/alive/ping) |
| AI-hälsokontroll | [localhost:8083/api/ai/health](http://localhost:8083/api/ai/health) |
| Keycloak admin | [localhost:8084/admin/](http://localhost:8084/admin/) |
| Produktdatabas | `localhost:3307`, databas `product_db` |
| Måltidsdatabas | `localhost:3308`, databas `meal_planning_db` |

En tom produktlista (`[]`) är ett giltigt svar om inga produkter har sparats. AI-hälsokontrollen visar att tjänsten svarar, men kontrollerar inte API-nyckeln eller anslutningen till OpenRouter. Det kräver ett riktigt AI-anrop.

Keycloak har ett förkonfigurerat realm och klienter. Se [Keycloak-guiden](keycloak/README.md) för testanvändare, verifiering och värden till frontend/backend. Inloggning i själva appen och tokenvalidering i backend implementeras separat.

Databasportarna 3307 och 3308 används när du ansluter från exempelvis IntelliJs databasverktyg. Applikationerna i Docker ansluter direkt till respektive databascontainer på port 3306. En separat lokal MySQL-container på port 3306 behövs inte för Compose-körningen.

## När du arbetar vidare

Efter ändringar i koden eller Docker-konfigurationen bygger och startar du om med:

```powershell
docker compose up --build -d
```

Koden kopieras in vid imagebygget. Ändringar på datorn syns därför inte automatiskt i containrarna, även om frontend använder Vites utvecklingsserver.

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

Guiden gäller lokal utveckling med Docker Compose. Körning av backend direkt från IntelliJ behöver egna lokala databasinställningar; Compose ändrar inte dem automatiskt. Keycloak-konfiguration finns, men integration med frontend/backend och produktionsdriftsättning tillkommer i separata uppgifter.
