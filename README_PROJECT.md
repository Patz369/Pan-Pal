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

Systemet driftsätts som ett Railway-projekt där varje del är en egen tjänst. Alla kodtjänster kopplas till **samma GitHub-repo** och pekar på sin egen mapp med inställningen **Root Directory**. Railway bygger då varje tjänst med `Dockerfile` i tjänstens mapp.

### Det som redan är förberett i repot

| Förberedelse | Varför |
| --- | --- |
| `Dockerfile` i varje tjänsts mapp | Railway hittar och bygger den automatiskt utifrån Root Directory |
| `server.port: ${PORT:…}` i alla tre Spring Boot-tjänster | Tjänsterna lyssnar på den port Railway anger |
| `GET /api/health` i alla tre Spring Boot-tjänster | Railway använder den för att avgöra när en ny version är redo |
| Frontend byggs med `npm run build` och serveras med nginx | Produktionsbygge i stället för Vites utvecklingsserver |
| Backend-adresser i frontend via `VITE_AI_SERVICE_URL` och `VITE_PRODUCT_SERVICE_URL` | Inga hårdkodade `localhost`-adresser i produktion |

### Tjänster i Railway-projektet

| Tjänst | Källa | Root Directory | Watch Paths | Publik domän | Healthcheck Path |
| --- | --- | --- | --- | --- | --- |
| `product-db` | MySQL-mall | – | – | Nej | – |
| `meal-planning-db` | MySQL-mall | – | – | Nej | – |
| `product-service` | GitHub-repot | `/product-service` | `/product-service/**` | Ja | `/api/health` |
| `ai-service` | GitHub-repot | `/ai-service` | `/ai-service/**` | Ja | `/api/health` |
| `meal-planning-service` | GitHub-repot | `/meal-planning-service` | `/meal-planning-service/**` | Nej, tills frontend anropar den | `/api/health` |
| `frontend` | GitHub-repot | `/frontend` | `/frontend/**` | Ja | `/` |

Ge tjänsterna exakt de namn som står i tabellen. Referensvariablerna nedan använder namnen, till exempel `${{product-db.MYSQLHOST}}`.

**Watch Paths** gör att en ändring i en mapp bara bygger om den tjänsten. Utan dem byggs alla tjänster om vid varje push.

**Publik domän** behövs bara för det som webbläsaren anropar direkt. Övriga tjänster nås via Railways privata nätverk och ska inte exponeras mot internet.

### Steg för steg

1. Skapa ett nytt projekt i Railway.
2. Lägg till två databaser via **New → Database → MySQL** och döp dem till `product-db` och `meal-planning-db`.
3. Lägg till varje kodtjänst via **New → GitHub Repo** och välj repot. Öppna tjänsten, döp om den enligt tabellen och ange **Root Directory** och **Watch Paths** under **Settings**.
4. Fyll i miljövariablerna enligt nästa avsnitt under respektive tjänsts **Variables**.
5. Skapa publika domäner under **Settings → Networking → Generate Domain** för de tjänster som ska vara publika.
6. Ange **Healthcheck Path** under **Settings** för varje kodtjänst.
7. Driftsätt i ordningen `product-service` → `ai-service` → `meal-planning-service` → `frontend`. Frontend sist, eftersom den behöver de publika adresserna när den byggs.

### Miljövariabler per tjänst

Railway-syntaxen `${{tjänst.VARIABEL}}` hämtar värdet från en annan tjänst i projektet. Kontrollera variabelnamnen för MySQL under databastjänstens **Variables** när den har skapats. Namnen nedan är Railways standard.

**product-service**

| Variabel | Värde |
| --- | --- |
| `PORT` | `8080` |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://${{product-db.MYSQLHOST}}:${{product-db.MYSQLPORT}}/${{product-db.MYSQLDATABASE}}` |
| `SPRING_DATASOURCE_USERNAME` | `${{product-db.MYSQLUSER}}` |
| `SPRING_DATASOURCE_PASSWORD` | `${{product-db.MYSQLPASSWORD}}` |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` |

`SPRING_PROFILES_ACTIVE=prod` gör att profilen `local`, med datasource mot `localhost`, inte aktiveras.

**ai-service**

| Variabel | Värde |
| --- | --- |
| `PORT` | `8080` |
| `OPENROUTER_API_KEY` | Gruppens produktionsnyckel. Skriv in den direkt i Railway och dela den aldrig på annat sätt. |
| `PRODUCT_SERVICE_URL` | `http://${{product-service.RAILWAY_PRIVATE_DOMAIN}}:8080` |
| `OPENROUTER_REFERER` | `https://${{frontend.RAILWAY_PUBLIC_DOMAIN}}` |

Övriga AI-inställningar har standardvärden i `ai-service/src/main/resources/application.yml`.

**meal-planning-service**

| Variabel | Värde |
| --- | --- |
| `PORT` | `8080` |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://${{meal-planning-db.MYSQLHOST}}:${{meal-planning-db.MYSQLPORT}}/${{meal-planning-db.MYSQLDATABASE}}` |
| `SPRING_DATASOURCE_USERNAME` | `${{meal-planning-db.MYSQLUSER}}` |
| `SPRING_DATASOURCE_PASSWORD` | `${{meal-planning-db.MYSQLPASSWORD}}` |
| `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` |
| `AI_BASEURL` | `http://${{ai-service.RAILWAY_PRIVATE_DOMAIN}}:8080` |

**frontend**

| Variabel | Värde |
| --- | --- |
| `PORT` | `80` |
| `VITE_AI_SERVICE_URL` | `https://${{ai-service.RAILWAY_PUBLIC_DOMAIN}}` |
| `VITE_PRODUCT_SERVICE_URL` | `https://${{product-service.RAILWAY_PUBLIC_DOMAIN}}` |

`PORT` är `80` för frontend eftersom nginx lyssnar på port 80 i containern.

### Viktigt att veta

- **Frontendens adresser bakas in när den byggs.** `VITE_`-variablerna läses vid `npm run build` och skickas in via `ARG` i `frontend/Dockerfile`. Ändras en adress måste frontend **driftsättas om**. En omstart räcker inte. Lägg aldrig hemligheter i `VITE_`-variabler, eftersom de hamnar i webbläsaren.
- **Privat nätverk bara mellan tjänster.** `…railway.internal`-adresserna fungerar mellan tjänsterna i projektet men inte från webbläsaren. Internt anropas tjänsterna på port 8080 och med `http`. Publikt nås de med `https` utan portnummer.
- **CORS är öppet tills säkerheten är på plats.** ai-service tillåter i dag alla ursprung (`@CrossOrigin(origins = "*")`). Det ska begränsas till frontendens publika domän i samband med säkerhetsuppgiften, eftersom varje anrop till ai-service förbrukar OpenRouter-krediter.
- **Keycloak driftsätts separat.** Den lokala konfigurationen kör `start-dev` med H2 och HTTP och är inte avsedd för produktion. Se [Keycloak-guiden](keycloak/README.md). Vid driftsättning ändras issuer till Keycloaks publika adress, och frontendens redirect-adresser och web origins måste uppdateras till frontendens publika domän.
- **Kostnad.** Railway debiterar efter hur länge tjänsterna körs. Stäng av tjänsterna när de inte används.
- **Omstart vid fel.** Sätt **Restart Policy** till *On Failure* under **Settings**, motsvarande `restart: on-failure` i `compose.yaml`.

### Kontrollera driftsättningen

```powershell
curl.exe https://<product-service-domän>/api/health
curl.exe https://<product-service-domän>/api/products
curl.exe https://<ai-service-domän>/api/health
```

Öppna sedan frontendens publika domän, klicka på **Visa avtalsprodukter** och skicka ett meddelande i textrutan.

### Vanliga fel vid driftsättning

| Symptom | Trolig orsak |
| --- | --- |
| Bygget hittar ingen `Dockerfile` | Root Directory saknas eller är fel |
| *Application failed to respond* eller 502 | `PORT` stämmer inte med porten tjänsten lyssnar på |
| Frontend anropar `localhost` | `VITE_`-variablerna saknades när frontend byggdes. Fyll i dem och driftsätt om frontend. |
| `Communications link failure` i loggen | Datasource-variablerna pekar fel, eller databasen var inte redo. Kontrollera variablerna och starta om. |
| AI:n svarar att avtalslistan saknas | `PRODUCT_SERVICE_URL` i ai-service pekar fel, eller product-service körs inte |
| CORS-fel i webbläsarens konsol | Tjänsten tillåter inte frontendens publika domän |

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
