# Säkerhetstester och körinstruktioner (SCRUM-85)

## Vad som verifieras

| Tester | Verifiering |
| --- | --- |
| `SecurityConfigTest` i alla tre tjänster | Giltig RSA-signerad JWT accepteras. Saknad token, fel signatur, fel issuer, fel audience och utgången token ger 401. Frontendens CORS-preflight accepteras och andra origins avvisas. |
| `ProductServiceClientTest` och `AiServiceClientTest` | Användarens token skickas till nästa interna tjänst. Ny token används vid nästa anrop. Utan autentiserad JWT skickas ingen begäran. Befintliga svar och serverfel hanteras. |
| `OpenRouterConfigTest` | OpenRouter får endast sin egen API-nyckel även när en användare är autentiserad. |

Säkerhetskonfigurationens tester använder en lokal HTTP-server för publika
signeringsnycklar och genererar egna RSA-signerade tokens. Klienttesterna
simulerar nästa tjänst. OpenRouter-testet använder en lokal HTTP-server.
Inga anrop till en riktig Keycloak eller OpenRouter behövs.

Detta verifierar backendens tokenkontroller och klienter. Testerna verifierar
inte Keycloaks verkliga realm-import, frontendinloggning, tokenförnyelse eller
utloggning. Rollregler och receptägarskap är ännu inte implementerade.

## GitHub Actions

`.github/workflows/ci.yml` körs för PR:er med `main` som målgren och för push
till `main`. PR:er mot andra grenar startar inte workflowet. När en tidigare
uppgift har mergats, kontrollera att nästa PR har `main` som målgren innan
CI-resultatet bedöms.

Tre separata `Security`-jobb kör ovanstående tester med Java 25, utan MySQL,
Keycloak, riktiga API-nycklar eller GitHub secrets. Maven returnerar fel om
inga tester hittas eller om ett test misslyckas. De ordinarie `Backend`-jobben
kör dessutom hela testsviten och bygger varje tjänst med en tillfällig MySQL
8.4-databas och särskilda CI-inloggningsuppgifter.

Öppna PR:ens **Checks**, välj respektive säkerhetsjobb och kontrollera
Maven-resultatet. Under körningen i **Actions** finns
`security-test-results-<service>` med Surefires XML- och textrapporter,
även när tester misslyckas. Fullständiga backendrapporter finns i
`test-results-<service>`. Misslyckade jobb kan köras om via **Re-run failed jobs**.

En lokal lyckad körning bekräftar testerna; själva GitHub-jobben måste också
bli gröna efter push. Aktivera vid behov säkerhetsjobben som obligatoriska
kontroller i repots branch protection/rulesets; workflow-filen ställer inte
in dessa regler.

## Kör säkerhetstester lokalt

Förutsättning: JDK 25. Kör från repots rot i PowerShell:

```powershell
./product-service/mvnw.cmd -f product-service/pom.xml "-Dtest=SecurityConfigTest" -DfailIfNoTests=true test
./product-service/mvnw.cmd -f ai-service/pom.xml "-Dtest=SecurityConfigTest,ProductServiceClientTest,OpenRouterConfigTest" -DfailIfNoTests=true test
./meal-planning-service/mvnw.cmd -f meal-planning-service/pom.xml "-Dtest=SecurityConfigTest,AiServiceClientTest" -DfailIfNoTests=true test
```

På Linux/macOS används `./product-service/mvnw` respektive
`./meal-planning-service/mvnw` i stället för `.cmd`.
Ge dem körbehörighet med `chmod +x product-service/mvnw meal-planning-service/mvnw`.
Rapporterna sparas i respektive tjänsts `target/surefire-reports/`.

För hela backendkontrollen behövs även de lokala utvecklingsdatabaserna.
Skapa rotens `.env` utifrån `.env.example` och fyll i de obligatoriska värdena.
Med Docker Desktop igång:

```powershell
docker compose up -d --wait product-db meal-planning-db
./product-service/mvnw.cmd -f product-service/pom.xml verify
./product-service/mvnw.cmd -f ai-service/pom.xml verify
./meal-planning-service/mvnw.cmd -f meal-planning-service/pom.xml verify
```

Product-service använder lokalt port 3307 och `PRODUCT_DB_PASSWORD`.
Meal-planning-service använder port 3308 och `MEAL_PLANNING_DB_PASSWORD`.
Databaslösenorden måste matcha de som användes när MySQL-volymerna skapades.
`contextLoads` ansluter till utvecklingsdatabaserna och product-service
importerar produkter om databasen är tom. CI använder separata testdatabaser.

## Prova med riktig Keycloak

1. Kör `docker compose up -d --build` från repots rot.
2. Skapa en användare i realmet `meal-planner` enligt [README](README.md).
3. Hämta en access token med frontendklientens PKCE-flöde nedan.

Kör i PowerShell:

```powershell
$issuer = 'http://localhost:8084/realms/meal-planner'
$clientId = 'meal-planner-frontend'
$redirectUri = 'http://localhost:5173/'
$verifier = [Guid]::NewGuid().ToString('N') + [Guid]::NewGuid().ToString('N')
$sha256 = [Security.Cryptography.SHA256]::Create()
$hash = $sha256.ComputeHash([Text.Encoding]::ASCII.GetBytes($verifier))
$sha256.Dispose()
$challenge = [Convert]::ToBase64String($hash).TrimEnd('=').Replace('+', '-').Replace('/', '_')
$state = [Guid]::NewGuid().ToString('N')
$encodedRedirect = [Uri]::EscapeDataString($redirectUri)
Start-Process "$issuer/protocol/openid-connect/auth?client_id=$clientId&redirect_uri=$encodedRedirect&response_type=code&scope=openid&code_challenge=$challenge&code_challenge_method=S256&state=$state"
```

Logga in i webbläsaren. Kopiera hela adressen efter omdirigeringen till
localhost:5173. Fortsätt i samma PowerShell-fönster:

```powershell
$callbackUrl = Read-Host 'Klistra in hela adressen efter inloggningen'
$codeMatch = [regex]::Match($callbackUrl, '[?&]code=([^&#]+)')
$stateMatch = [regex]::Match($callbackUrl, '[?&]state=([^&#]+)')
if (!$codeMatch.Success -or !$stateMatch.Success -or $stateMatch.Groups[1].Value -ne $state) {
    throw 'Saknad code eller fel state. Börja om inloggningen.'
}
$tokens = Invoke-RestMethod -Method Post -Uri "$issuer/protocol/openid-connect/token" -Body @{
    grant_type = 'authorization_code'
    client_id = $clientId
    redirect_uri = $redirectUri
    code = [Uri]::UnescapeDataString($codeMatch.Groups[1].Value)
    code_verifier = $verifier
}
$accessToken = $tokens.access_token
```

Authorization code kan bara användas en gång och är kortlivad.
Om tokenutbytet misslyckas, börja om från inloggningen.

```powershell
# Utan token: alla ska ge 401.
curl.exe -i http://localhost:8082/api/products
curl.exe -i http://localhost:8083/api/ai/health
curl.exe -i http://localhost:8081/api/alive/ping

# Med giltig token: alla ska ge 200.
curl.exe -i -H "Authorization: Bearer $accessToken" http://localhost:8082/api/products
curl.exe -i -H "Authorization: Bearer $accessToken" http://localhost:8083/api/ai/health
curl.exe -i -H "Authorization: Bearer $accessToken" http://localhost:8081/api/alive/ping

# Verifiera även AI → product: 200 med produktlista.
curl.exe -i -H "Authorization: Bearer $accessToken" http://localhost:8083/api/ai/contracts

# Felaktig token: 401.
curl.exe -i -H "Authorization: Bearer invalid-token" http://localhost:8082/api/products
```

Produktlistan kan vara tom. Om `/api/ai/contracts` ger 502, kontrollera att
product-service är igång och att tokenens `aud` innehåller `product-service`.
Fullständig receptkedja kan inte provas ännu: `POST /api/ai/recipe` och ett
publikt receptgenereringsflöde i meal-planning-service saknas.

## Felsökning

- Docker-motorn kan inte nås: starta Docker Desktop och kontrollera `docker info`.
- `contextLoads` misslyckas med JDBC-metadatafel: kontrollera MySQL-status,
  port och lösenord. Ett JVM-test körs utanför containern och behöver
  localhost:3307/3308, inte Docker-namnen på port 3306.
- En riktig token ger 401: kontrollera issuer, audience, giltighetstid och
  att backend når Keycloaks JWKS-adress. Ta en ny token om den gått ut.

Referens: [GitHub Actions – workflow triggers](https://docs.github.com/en/actions/how-tos/write-workflows/choose-when-workflows-run/trigger-a-workflow).
