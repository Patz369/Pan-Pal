# Kontrakt: Recipe

**Ägare:** ai-service
**Exempel:** [recipe.json](recipe.json)

Ett avtalsrecept som inte är sparat. Samma form gäller för AI:ns svar, för det som frontend visar och för anropet som sparar avtalsreceptet. Ett sparat recept har en egen form, `SavedRecipe`, med id och kostnader. Studentläge har [ett eget svarsformat](#studentläge).

## Används av

| Tjänst | Endpoint | Roll |
|---|---|---|
| ai-service | `POST /api/ai/recipes` | Skickar ett `Recipe` eller `HomeRecipe` beroende på läget. Anropet beskrivs under [Anrop till AI-tjänsten](#anrop-till-ai-tjänsten). |
| ai-service | `POST /api/ai/chat` | Receptet finns som JSON-text i `response`. Samma anropsfält som ovan. |
| meal-planning-service | anropar `POST /api/ai/recipes` | Läser alla fält |
| meal-planning-service | `POST /api/recipes` | Tar emot ett `Recipe` och sparar det |
| meal-planning-service | `POST /api/recipes/suggest` | Tar emot `message`, `preferences` och `portions`, validerar kostpreferenserna och hämtar ett recept från `POST /api/ai/recipes` |
| meal-planning-service | `POST /api/recipes/nutrition-estimate` | Beräknar [uppskattade näringsvärden](nutrition-estimate.md) för både osparade och sparade recept |
| frontend | anropar `POST /api/ai/chat` och `POST /api/recipes` | Visar receptet och skickar det vidare för att sparas |

## Fält: Recipe

| Fält | Typ | Obligatoriskt | Regel |
|---|---|---|---|
| `name` | string | ja | Max 255 tecken |
| `portions` | number | ja | Heltal, större än 0 |
| `instructions` | string | ja | Max 5000 tecken |
| `ingredients` | lista av `RecipeIngredient` | ja | Minst en ingrediens |

## Fält: RecipeIngredient

| Fält | Typ | Obligatoriskt | Regel |
|---|---|---|---|
| `articleNumber` | string | ja | Måste finnas i avtalslistan, t.ex. `AVT-0001` |
| `articleName` | string | ja | Produktens namn enligt [Product](product.md), max 255 tecken |
| `amount` | number | ja | Större än 0, i `unit`. Max 7 siffror före och 3 efter decimaltecknet. |
| `unit` | string | ja | Samma enhet som produkten: `"kg"`, `"L"` eller `"st"` |

## Anrop till AI-tjänsten

Gäller både `POST /api/ai/recipes` och `POST /api/ai/chat`.

```json
{
  "message": "Lasagne\nKostpreferenser: vegansk, glutenfri\nAntal portioner: 4\nSvarsspråk: svenska",
  "preferences": ["vegansk", "glutenfri"]
}
```

| Fält | Typ | Obligatoriskt | Regel |
|---|---|---|---|
| `message` | string | ja | Användarens önskemål, max 4000 tecken |
| `preferences` | lista av string | nej | Tillåtna värden: `"vegetarisk"`, `"vegansk"`, `"glutenfri"`, `"laktosfri"`. Saknas fältet eller är listan tom filtreras inget. Ett okänt värde ger `400 VALIDATION_FAILED` (se [error.md](error.md)). |
| `studentMode` | boolesk | nej | `true` väljer Studentläge. `false` eller utelämnat fält väljer avtalsläget. |
| `portions` | heltal | nej | Portionsantal i Studentläge, 1–1000. Standard är 4. |
| `language` | string | nej | Svarsspråk i Studentläge, `sv` eller `en`. Standard är `sv`. |

### Studentläge

```json
{
  "message": "Jag har pasta, tomater och ägg",
  "studentMode": true,
  "portions": 2,
  "language": "sv"
}
```

AI-tjänsten hämtar ingen avtalslista. Den använder meddelandet om vad användaren har hemma tillsammans med angivna portioner, språk och eventuella kostpreferenser. `context` och `history` används inte i det här läget.

`POST /api/ai/recipes` returnerar ett `HomeRecipe` som JSON. `POST /api/ai/chat` returnerar samma objekt som JSON-text i `response`, tillsammans med `model`. Se [exempel på ett hemmarecept](home-recipe.json).

| Fält i `HomeRecipe` | Regel |
|---|---|
| `name` | Receptets namn, max 255 tecken |
| `portions` | Samma antal som i anropet eller standardvärdet 4 |
| `instructions` | Tillagningssteg på angivet språk, max 5000 tecken |
| `ingredients` | Minst en ingrediens med `source: "AT_HOME"`. Varje ingrediens har `name` (max 255 tecken), `amount` (positivt tal), `unit` (hushållsmått, max 40 tecken) och `source`. |
| `ingredients[].source` | `AT_HOME` (finns hemma), `REQUIRED_EXTRA` (behöver läggas till) eller `OPTIONAL_EXTRA` (valfritt) |

Hemmarecept visas i Inspiration. Formatet har inga artikelnummer, priser, näringsvärden eller allergenuppgifter och används inte för att spara recept. Ett ogiltigt modellresultat ger `422 AI_INVALID_RECIPE`.

### Filtrering av avtalslistan

I avtalsläget hämtar ai-service avtalslistan från product-service och tar bort produkter innan listan skickas till AI-modellen. Reglerna bygger på fälten i [Product](product.md).

- Förbrukningsvaror (`allergens.status` = `NOT_FOOD`) skickas aldrig.
- `vegetarisk`: inga produkter i kategorierna Nötkött, Lamm, Kyckling, Fläskkött, Viltkött, Chark och färdig produkt eller Fisk och skaldjur. Inga produkter med allergenet Fisk, Kräftdjur eller Blötdjur i `contains`. Inga kött- eller kycklingbaserade buljonger och fonder.
- `vegansk`: samma som `vegetarisk`, plus inga produkter i kategorierna Mejeri, Mejeri storhushåll, Mejeri och ost eller Ägg, inga med allergenet Mjölk eller Ägg i `contains`, och ingen honung.
- `glutenfri`: inga produkter med Spannmål som innehåller gluten i `contains` eller `mayContain`.
- `laktosfri`: inga produkter med allergenet Mjölk i `contains`.
- Flera värden kombineras. En produkt skickas bara om den passar alla valda preferenser.
- Om inga produkter återstår svarar AI:n med sitt felformat. Det ger aldrig `409 PRODUCT_LIST_REQUIRED`, som bara gäller en tom avtalslista.

`message` kan fortfarande innehålla raden "Kostpreferenser: …" så att AI:n förstår önskemålet. Det är `preferences` som styr filtreringen.

## Regler

- Inget fält är `null`.
- Tal skrivs med punkt som decimaltecken: `0.5`, aldrig `"0,5"`.
- Fältordningen spelar ingen roll.
- En mottagare får läsa färre fält, men aldrig döpa om eller tolka om ett fält.
- `articleName` och `unit` kopieras från produkten i avtalslistan. När receptet sparas hämtar meal-planning-service namn, enhet och pris från avtalslistan, och fel enhet ger `UNIT_MISMATCH` (se [error.md](error.md)).
- AI-tjänsten kontrollerar storleken på meddelandetexterna (`AI_MAX_PROMPT_BYTES`, normalt 64 000 UTF-8-byte). I avtalsläget ingår produktlistan, filtrerad enligt `preferences`. Överskrids gränsen får anropet `422 AI_INPUT_TOO_LARGE`. Vid modellbyte ska gränsen lämna plats för svar och modellens interna format.

## Avvikelser idag

| Var | Avvikelse |
|---|---|
| meal-planning-service `SaveRecipeRequest` | Godkänner `amount` = 0 och en tom `ingredients`-lista. ai-service kräver mer än 0 och minst en ingrediens. |

Näringsuppskattningen hoppar över nollmängder för att kunna användas även med tidigare sparade recept.

## Ändra kontraktet

En ändring av ett fältnamn, en typ eller tillåtna värden:
1. uppdaterar `recipe.json` och den här filen i samma PR, och
2. granskas av någon som äger en tjänst i tabellen "Används av".
