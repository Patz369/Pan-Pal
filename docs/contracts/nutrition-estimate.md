# Näringsuppskattning för recept

**Ägare** meal-planning-service  
**Exempel på svar** [nutrition-estimate.json](nutrition-estimate.json)

Anropa `POST /api/recipes/nutrition-estimate` med samma inloggning som för övriga receptanrop. Beräkningen läser avtalslistan från product-service och gör inga skrivningar. Du kan skicka hela [receptförslaget](recipe.json) eller bara fälten nedan.

Vyn för sparade recept skickar samma fält från det sparade receptet och använder aktuella näringsvärden från avtalslistan. När visningsreglaget ändrar portionsantalet skalas alla ingrediensmängder lika mycket. Värdena per portion är därför desamma.

```json
{
  "portions": 4,
  "ingredients": [
    {"articleNumber": "AVT-0001", "articleName": "Nötfärs 10 %, kyld", "amount": 0.5, "unit": "kg"}
  ]
}
```

- `portions` är ett positivt heltal. Minst en ingrediens krävs.
- Varje ingrediens har artikelnummer, mängd och enhet `kg`, `L` eller `st`. Skicka även `articleName` från receptet. När det är angivet måste det stämma med katalogens namn. Äldre anrop utan namnfält stöds.
- Mängden för nya recept följer [receptkontraktet](recipe.md). Vid uppskattning hoppas rader med mängd 0 över, så att äldre sparade recept kan beräknas. Negativa mängder avvisas.
- Receptets och produktens enheter ska stämma. `kg` fungerar med `per_100_g`, `L` med `per_100_ml` och `st` med `per_piece`. Exempelvis ger 0,5 kg fem gånger värdet per 100 g. Ingen omräkning mellan vikt, volym och antal görs.
- Bidragen summeras och delas med portionsantalet. Först därefter avrundas kcal till heltal och gram till en decimal. Underlaget är [produktkontraktets](product.md) uppskattade demovärden.

## Svar

HTTP 200 innehåller `status`, `perPortion` och `ingredientIssues`. Varje näringsämne har `value` och `complete`. En siffra med `complete: false` är en delsumma per portion. Om inget bidrag finns för ämnet är värdet `null`. Ett uttryckligt nollvärde räknas.

- `COMPLETE` — alla ingredienser kunde bidra till alla fyra ämnen.
- `PARTIAL` — minst ett bidrag kunde beräknas och något saknas.
- `UNAVAILABLE` — inget näringsbidrag kunde beräknas.

Varje post i `ingredientIssues` anger radnumret i ingredienslistan (från 1), artikelnummer, orsak och vilka ämnen raden saknar bidrag för. Orsakerna är `UNKNOWN_ARTICLE`, `ARTICLE_NAME_MISMATCH`, `UNIT_MISMATCH`, `MISSING_NUTRITION_ESTIMATE`, `INCOMPATIBLE_BASIS` och `MISSING_NUTRIENT_VALUES`. Vid en ogiltig begäran eller ett fel från product-service används det [gemensamma felkontraktet](error.md).
