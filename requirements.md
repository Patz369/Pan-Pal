# Grupprojekt: Projektledning och agila metoder

**Kurs:** Projektledning och agila metoder, 35 YH-poäng
**Form:** Grupper om 3–4 personer
**Betyg:** Icke godkänt (IG) / Godkänt (G)
**Period:** Vecka 1–6
**Slutredovisning:** Vecka 7

## Så här fungerar upplägget

Kursen har två examinationer: det här grupprojektet och en individuell inlämning, som har ett eget repo. Grupprojektet kan ge betyget G. Betyget VG avgörs enbart av den individuella inlämningen.

Kursen handlar om hur ni arbetar, inte bara om vad ni bygger. Bedömningen omfattar därför två separata delar: **produkten** och **processen**. En bra produkt väger inte upp en bristande process, och tvärtom.

Kursen kan inte genomföras individuellt. Den som inte deltar i gruppens arbete blir inte godkänd. Utan godkänt betyg i kursen kan ni inte gå vidare till LIA.

## Beställaren

Utbildaren är er beställare. Beställaren är inte tekniskt kunnig och känner inte till tekniken bakom lösningen. Beställaren beskriver behov, inte lösningar. Det är medvetet. Så ser det ut i arbetslivet.

Ni väljer själva vad ni ska bygga. Det fungerar som en riktig försäljning: **gruppen presenterar en idé och beställaren köper den.** Från och med den dagen är det beställarens produkt, och beställaren kommer att ha åsikter om den.

Fråga beställaren när något är oklart. Tänk på att formulera frågorna så att någon utan teknisk bakgrund kan svara på dem.

Kraven på produkten är medvetet vaga. Kraven på teknik och arbetssätt är tydliga och beskrivs nedan.

## Produkten

Temat är fritt: ett spel, en restaurang, en tjänst för en förening eller något helt annat. Produkten ska hålla som portfolioprojekt, alltså vara något ni vill visa upp när ni söker LIA eller jobb.

### Det här måste finnas med

- **Flera mikrotjänster** som kommunicerar med varandra.
- **Inloggning via Keycloak** eller en annan IdP. Tjänsterna ska validera tokens.
- **En LLM som behandlar data.** Systemet ska skicka egna data till en LLM tillsammans med en prompt och använda svaret i tjänsten. Formen är fri: chatt, sammanfattning, klassning, rekommendationer eller något annat. Det räcker inte att bädda in ett chattfönster som inte vet något om ert system.
- **Tester** som körs i CI.
- **CI/CD** med bygge och driftsättning när ni gör en release. Ett manuellt godkännande före driftsättning i produktion är tillåtet och bra.
- **Ett driftsatt system.** Systemet ska vara tillgängligt via internet vid slutredovisningen.

Använd det ni har lärt er under utbildningen: Java, Spring Boot, databas, REST, säkerhet, tester, containers och CI/CD. Ni behöver inte bygga ett SOAP-API bara för att visa att ni kan.

**Om LLM-tjänsten.** Ni behöver inte betala något. Ollama kan köras lokalt, och One Min AI ger gratis tokens. Om ni vill betala går OpenRouter eller Claude API bra. Valet är ett gemensamt beslut i gruppen, och ni ska motivera det för beställaren.

**Om frontend.** Ni får vibe-koda frontend helt eller delvis. Den bedöms utifrån användbarhetsheuristikerna i kapitel 11, inte utifrån hur den är byggd.

### AI-stöd

AI-verktyg är tillåtna i den här kursen. Minst 20–25 % av koden ska ni skriva själva, och var och en ska kunna förklara all kod som gruppen lämnar in. Om du inte kan förklara en del av koden vid slutredovisningen räknas den inte som din.

## Arbetssätt

- **Scrum med sprintar på en vecka**, med alla händelser: sprintplanering, daily scrum, sprint review och retrospektiv. Undantaget är sprint 0, en uppstartssprint på två veckor för planering. Den avslutas med ett retrospektiv, en sprintdagbok och en första gruppreflektion.
- **Jira** för backlog och sprintar. Bjud in beställaren (<[kontaktuppgift borttagen]>) till ert projekt. Vi går igenom Jira under vecka 1.
- **Product Owner:** Gruppen väljer en person som behåller rollen under hela projektet. Ni får byta högst en gång, och då ska ni kunna förklara varför.
- **Scrum Master:** Rollen roterar varje sprint från och med sprint 1. Alla i gruppen ska vara Scrum Master minst en gång.
- **Inga fasta tekniska roller.** Alla bygger hela features, från databasen till gränssnittet. Ingen är ”frontendpersonen”.
- **Repo:** Forka gruppens repo som vanligt. Det blir privat, och utbildaren får automatiskt tillgång till det. Processdokumentationen ska ligga i mappen `docs/`.

## Tidslinje

| Vecka | Lektion | Sprint | Det här ska vara klart |
| --- | --- | --- | --- |
| 1 | L1, L2, genomgång av Jira | Sprint 0 | Gruppen är bildad, PO är vald och Jira är uppsatt. Pitch, kostnadsförslag och SWOT är presenterade för beställaren |
| 2 | L3, L4, genomgång av Keycloak | Sprint 0 | Product backlog finns i Jira och gruppen har kommit överens om Definition of Done |
| 3 | L5 | Sprint 1 | Första avstämningen med beställaren |
| 4 | L6 | Sprint 2 | Avstämning med beställaren |
| 5 | L7 | Sprint 3 | Avstämning. **Överlämning till beställaren på torsdagen** |
| 6 | L8 | Sprint 4 | Förvaltningssprint. Avstämning |
| 7 | | | Slutredovisning |

Lektionerna hålls på tisdagar och torsdagar. Onsdagar är supportdagar.

## Vecka 1: pitch, kostnadsförslag och SWOT

Under vecka 1 ska gruppen presentera tre saker för beställaren:

1. **Produktvision**, högst en sida. Vem är användaren? Vilket problem löser produkten? Var gör LLM:en nytta?
2. **Kostnadsförslag** för er arbetstid. Räkna med 500 kr per timme och ta bara med arbetstid, inga andra kostnader. Ange vilka antaganden förslaget bygger på.
3. **SWOT-analys** för projektet: styrkor, svagheter, möjligheter och hot.

Beställaren ställer frågor, sätter ramar och godkänner underlagen. Spara alla tre underlagen i `docs/`. Vid slutredovisningen ska ni jämföra kostnadsförslaget med den faktiska kostnaden. Tidrapportera därför i Jira från första dagen.

## Avstämning efter varje sprint

En gång i veckan, i samband med att sprinten avslutas, stämmer ni av med beställaren. Det är er sprint review. Visa det som faktiskt fungerar, inte bilder av det.

Beställaren kommer att reagera som en kund: ”Det här förstår jag inte”, ”Kan användaren göra X?” och ”Varför skulle jag betala för det här?” Under projektet kommer beställaren också med nya önskemål och ändrade förutsättningar. Det ingår i uppgiften. Hur ni hanterar dem är en del av den process som bedöms.

## Vecka 5: överlämning

På torsdagen i vecka 5 lämnar ni över systemet till beställaren och en tänkt förvaltningsorganisation. Utbildaren kontrollerar att följande krav är uppfyllda:

- [ ] Systemet kan byggas med ett dokumenterat kommando.
- [ ] Systemet kan startas med ett dokumenterat kommando.
- [ ] Det finns en README med instruktioner och samtliga miljövariabler.
- [ ] CI-pipelinen är grön på huvudgrenen.
- [ ] `docker compose up` startar databaser och IdP.
- [ ] Det finns överlämningsdokumentation skriven för någon som inte deltog i projektet. Läs kapitel 13.

Om något saknas ska ni åtgärda det innan sprint 4 börjar.

## Vecka 6: förvaltningssprint

Sprint 4 handlar om drift och förvaltning, inte om nya features. Ni förvaltar ert eget system.

- Beställaren skickar in felrapporter och ändringsönskemål.
- Varje ärende registreras, klassas som korrigerande, anpassande, förbättrande eller förebyggande, prioriteras och åtgärdas. Ändringen släpps genom en dokumenterad process.
- Ni prioriterar och betalar av teknisk skuld.
- Ni skriver en förvaltningsplan och förvaltningsdokumentation för förvaltningsorganisationen. Där beskriver ni roller, processer och hur en ändring når produktion.

Läs kapitel 14 och 15 före sprinten.

## Gruppreflektion

Efter varje retrospektiv uppdaterar gruppen en gemensam reflektion i `docs/gruppreflektion.md`. Filen finns redan i repot med en mall för första sprinten. Avsätt tio minuter i slutet av retrospektivet för detta.

## Sprintdagbok

Var och en skriver dessutom en egen sprintdagbok efter varje retrospektiv. Den ska ligga i **ditt eget privata repo**, inte i gruppens, så att du kan skriva ärligt. Sprintdagboken beskrivs i repot för den individuella inlämningen.

## Processdokumentation

Det här materialet ingår i bedömningen och är inte bara bilagor:

| Underlag | Var |
| --- | --- |
| Product backlog och sprint backlogs | Jira |
| Burndown eller motsvarande | Jira |
| Produktvision | `docs/produktvision.md` |
| Kostnadsförslag | `docs/kostnadsforslag.md` |
| SWOT-analys | `docs/swot.md` |
| Definition of Done | `docs/definition_of_done.md` |
| Anteckningar från sprint review och retrospektiv | `docs/sprintar/sprint_N.md` |
| Gruppreflektion | `docs/gruppreflektion.md` |
| Överlämningsdokumentation | `docs/overlamning.md` |
| Förvaltningsplan och förvaltningsdokumentation | `docs/forvaltningsplan.md` |

Alla filer i `docs/` finns redan i repot med rubriker att utgå från.

## Slutredovisning

Slutredovisningen sker vecka 7 och tar 20–30 minuter per grupp, beroende på gruppens storlek. Använd PowerPoint eller liknande som stöd. Alla i gruppen ska tala.

| Del | 3 personer | 4 personer |
| --- | --- | --- |
| Gruppdel | 8 min | 10 min |
| Individuella delar, 4 min per person | 12 min | 16 min |
| Totalt | 20 min | 26 min |

Följdfrågorna ingår i tiden. Håll tiden – det finns en timer.

### Gruppdelen

Visa varje punkt på en bild. Ni hinner inte förklara allt på djupet.

- Gruppens medlemmar och vilka roller var och en har haft.
- En bild av lösningen: alla mikrotjänster, hur de hänger ihop och var LLM:en och IdP:n finns.
- Projektets resa: er ursprungliga DoD och hur den har förändrats, vilka utmaningar ni har mött och hur det har fungerat att arbeta i Jira.
- Ett burndown chart samt en jämförelse mellan kostnadsförslaget och den faktiska kostnaden, med en förklaring till eventuella skillnader.
- Hur ni hanterade beställarens nya önskemål och ärendena i förvaltningssprinten.
- En kort live-demo av det driftsatta systemet, inklusive LLM-delen. Om någon av er har byggt LLM-delen kan demon i stället ingå i den personens individuella del.

### Den individuella delen

Var och en väljer en feature som hen själv har byggt och går igenom den på cirka 3 minuter:

1. **Vad:** Vilken ticket och pull request gäller det, och vilket problem löser featuren för användaren?
2. **Visa:** Visa featuren live i det driftsatta systemet.
3. **Hur:** Förklara den viktigaste delen av koden med egna ord. Läs inte från ett manus.
4. **Ett beslut:** Beskriv ett val du gjorde, vilket alternativ du valde bort och varför.

Därefter följer cirka 1 minut med följdfrågor. De kan gälla vilken som helst av dina pull requests, inte bara den feature du har valt. Frågorna kan också handla om problem du stötte på och hur featuren är testad.

Den individuella delen är godkänd när du:

- visar en feature som finns i dina egna pull requests
- förklarar koden med egna ord
- kan svara på följdfrågor om din egen kod.

Det här är den enda muntliga redovisningen i kursen. Den individuella inlämningen har ingen egen presentation, men utbildaren kan ställa följdfrågor om den.

**Om systemet inte är igång när ni redovisar blir produktdelen underkänd.** Testa dagen innan.

## Inlämning

Lämna in på läroplattformen. Deadline finns där. Senast vid deadline ska följande vara inlämnat eller ordnat:

1. En länk till gruppens GitHub-repo, med processdokumentationen i `docs/`.
2. En URL till det driftsatta systemet.
3. Beställaren ska ha tillgång till ert Jira-projekt.
4. Presentationen från slutredovisningen ska finnas i `docs/`.

## Kriterier för G

För G måste både produkten och processen vara godkända, och du måste själv uppfylla kraven under ”Var och en”.

**Produkten**

- Alla punkter under ”Det här måste finnas med” är uppfyllda.
- Systemet är driftsatt och fungerar under slutredovisningen.
- Testerna körs i CI och går igenom.

**Processen**

- Ni har arbetat enligt Scrum med sprintar på en vecka efter sprint 0, och alla händelser är dokumenterade.
- All processdokumentation i listan ovan finns och är uppdaterad.
- Alla i gruppen har varit Scrum Master minst en gång.
- Samma person har varit Product Owner under projektet, med högst ett byte.
- Gruppen har deltagit i avstämningarna med beställaren.
- Överlämningen vecka 5 och förvaltningssprinten vecka 6 är genomförda.

**Var och en**

- Du har bidragit med egna tickets och pull requests i varje sprint.
- Du har skrivit i din sprintdagbok efter varje retrospektiv.
- Din individuella del av slutredovisningen är godkänd: du visar en egen feature och kan förklara din kod.
- Din avslutande reflektion, del A i den individuella inlämningen, är godkänd.

## Komplettering

Du har ett kompletteringstillfälle. Deadline för kompletteringen finns på läroplattformen. Kompletteringen gäller den del som saknas. Om det är ditt eget deltagande som saknas räcker det inte att lämna in dokument i efterhand.
