# Keycloak – lokal konfiguration (SCRUM-36)

Realm-filen ger gruppen samma grund för kommande inloggning och tokenvalidering. Den innehåller inga användarlösenord eller klienthemligheter. React-inloggning, skyddade backend-endpoints och autentisering mellan tjänster implementeras i separata uppgifter.

## Starta

Kör från repots rot med Docker Desktop igång:

```powershell
docker compose up -d keycloak
docker compose logs -f keycloak
```

Vänta på `Realm 'meal-planner' imported` och att Keycloak har startat. Lämna loggvisningen med Ctrl+C. Enbart Keycloak startas med detta kommando; övriga tjänster behövs inte för att konfigurera realmet. Compose kräver fortfarande de befintliga obligatoriska variablerna i rotens `.env` för att läsa hela filen.

Öppna [administrationsgränssnittet](http://localhost:8084/admin/) och logga in med användarnamnet `admin`. Lösenordet kommer från `KEYCLOAK_ADMIN_PASSWORD` i rotens `.env`, med `local-admin-password` som lokal standard. Välj gärna ett eget lösenord före första starten. Att ändra bootstrap-lösenordet senare ändrar inte ett redan skapat adminkonto.

Detta är en lokal utvecklingsmiljö: Keycloak kör `start-dev`, använder en filbaserad H2-databas i en Docker-volym och tillåter HTTP. Produktionsdrift behöver separat konfiguration med bland annat HTTPS och produktionsdatabas.

## Gemensamma värden

| Inställning | Värde |
| --- | --- |
| Realm | `meal-planner` |
| Publik Keycloak-adress | `http://localhost:8084` |
| Issuer | `http://localhost:8084/realms/meal-planner` |
| Frontend client-id | `meal-planner-frontend` |
| Frontend origin | `http://localhost:5173` |
| Tillåtna redirect- och logout-adresser | `http://localhost:5173/*` |
| API-audiences | `product-service`, `meal-planning-service`, `ai-service` |

Frontendklienten är publik och använder Authorization Code Flow med obligatorisk PKCE S256. Den har ingen klienthemlighet. Implicit flow, password grant och service accounts är avstängda. `profile` och `email` finns som standardscope för kommande visning av användarens namn.

De tre API-klienterna är bearer-only: de representerar mottagare av access tokens och utför ingen egen inloggning. Frontendklientens audience-mappers lägger alla tre API:erna i access tokenens `aud` så att användarinitierade anrop senare kan fortsätta mellan tjänsterna. Audience är inte en roll eller ett ägarskapsbeslut; varje backend behöver fortfarande validera token och kontrollera behörighet.

## Applikationsroller

Appen har två realm-roller: `user` och `admin`. `admin` är en sammansatt roll som inkluderar `user`. De gäller ett kök; inga roller eller modeller för flera kök införs.

Rollerna skickas i access tokenens `realm_access.roles`. Frontendklientens rollscope är begränsat till dessa två roller, så administrativa Keycloak-roller följer inte med via denna mapper. Approllen `admin` ger ingen rätt att administrera Keycloak.

Roller tilldelas uttryckligen när en användare skapas; ingen användare får automatiskt `admin`. En vanlig användare tilldelas `user`. Backenduppgiften behöver sedan mappa rollerna till Spring authorities och ange vilka endpoints som kräver vilken roll. Ägarskap för recept kontrolleras separat mot tokenens `sub`; rollen `user` ger inte rätt till andra användares recept. Exakta administratörsfunktioner bestäms i respektive feature.

## Skapa en lokal användare

1. Välj realmet **meal-planner**, inte `master`.
2. Öppna **Users → Add user** och ange användarnamn, förnamn, efternamn och en lokal testadress.
3. Spara och välj **Credentials → Set password**.
4. Ange ett eget testlösenord. Stäng av **Temporary** om lösenordsbyte inte ska krävas vid första inloggningen.
5. Välj **Role mapping → Assign role**, filtrera på realm-roller och tilldela `user` eller `admin`. `admin` inkluderar redan `user`.

Självregistrering och återställning via e-post är avstängda. Adminkontot hör till administrationsrealmet `master`; använd en separat användare i apprealmet för kommande frontendtester.

## Verifiera konfigurationen

Öppna [discovery-endpointen](http://localhost:8084/realms/meal-planner/.well-known/openid-configuration) och kontrollera att `issuer` stämmer med tabellen ovan.

Kontrollera sedan manuellt i administrationsgränssnittet:

1. Välj **meal-planner** och öppna **Clients**. Frontendklienten och de tre API-klienterna ska finnas.
2. Öppna **meal-planner-frontend**. Kontrollera att klientautentisering är avstängd, att Standard flow är aktiverat och att PKCE-metoden är **S256**. Redirect-adresser och web origins ska matcha tabellen ovan.
3. Öppna **Realm roles**. Roller som heter `user` och `admin` ska finnas. Under **Associated roles** för `admin` ska `user` ingå.
4. Skapa en lokal användare enligt instruktionerna ovan och kontrollera tilldelningen under **Role mapping**.

Inloggning i admin-gränssnittet bekräftar att Keycloak och adminkontot fungerar. Det verifierar inte frontendens inloggningsflöde eller backendens åtkomstregler. Automatiserade tester för tokeninnehåll, roller, PKCE, tokenförnyelse och utloggning läggs till i den planerade testuppgiften tillsammans med integrationen.

## Ändringar och beständighet

Keycloak-data sparas i volymen `keycloak-data`. Uppstartsimporten hoppar över ett realm som redan finns. Att ändra JSON-filen och starta om skriver alltså inte över befintlig konfiguration.

För att prova en uppdaterad import kan du, i admin-gränssnittet, radera **enbart utvecklingsrealmet `meal-planner`** och därefter köra:

```powershell
docker compose restart keycloak
```

Det raderar realmets användare, sessioner och inställningar. Gör det bara om dessa lokala testdata kan kastas. Övriga tjänsters MySQL-data påverkas inte. Undvik `docker compose down -v` för detta ändamål eftersom det även raderar applikationernas databaser.

## Skyddade backend-API:er (SCRUM-83)

Alla endpoints i de tre backendtjänsterna kräver nu `Authorization: Bearer <access-token>`, även health/ping. Spring Security verifierar RSA-signaturen via Keycloaks JWKS, tokenens giltighetstid, issuer och att `aud` innehåller tjänstens eget client-id. Saknad eller ogiltig token ger HTTP 401. CORS tillåter frontend på `http://localhost:5173`; preflight kräver ingen token. API:erna använder inga inloggningssessioner eller autentiseringscookies.

Lokalt används issuer och JWKS på `localhost:8084`. Båda kan anges med `KEYCLOAK_ISSUER_URI` och `KEYCLOAK_JWK_SET_URI`. Compose anger den publika issuern och den interna JWKS-adressen nedan. Tjänsterna kan starta utan Keycloak men behöver nå JWKS när signeringsnycklar hämtas.

Denna uppgift kräver autentisering. Rollregler och receptägarskap införs med respektive funktion; en giltig token ger inte i sig en färdig modell för dessa behörigheter. Vidarebefordran av token mellan tjänster hör till SCRUM-84. Fram till dess avvisas interna anrop utan token, och frontend behöver också skicka en access token för att nå API:erna.

`SecurityConfigTest` i varje tjänst provar riktiga RSA-signerade tokens mot en lokal JWKS-server: giltig token, saknad token, fel signatur, fel issuer, fel audience, utgången token samt CORS. Testerna behöver ingen körande Keycloak. Kör `./mvnw.cmd test` i product-service och meal-planning-service; ai-service kan testas från roten med `./product-service/mvnw.cmd -f ai-service/pom.xml test`.

### Adresser i Docker

Issuer måste motsvara tokenens publika issuer även inne i Docker. Containrarna kan hämta signeringsnycklar via den interna adressen:

```text
http://keycloak:8080/realms/meal-planner/protocol/openid-connect/certs
```

Issuer-validering, `jwk-set-uri` och respektive API-audience är konfigurerade i SCRUM-83. Hantering av token i interna anrop återstår i SCRUM-84. Frontend får aldrig skicka Keycloak-token till OpenRouter.

Referens för backend: [Spring Security JWT Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html).

Referenser: [Keycloak i container](https://www.keycloak.org/server/containers), [realm-import](https://www.keycloak.org/server/importExport), [JavaScript-adapter och PKCE](https://www.keycloak.org/securing-apps/javascript-adapter).
