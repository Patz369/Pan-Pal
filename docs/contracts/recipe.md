# Kontrakt: Recipe

**Ägare:** ai-service
**Exempel:** [recipe.json](recipe.json)

Ett receptförslag som inte är sparat. Samma form gäller för AI:ns svar, för det som frontend visar och för anropet som sparar receptet. Ett sparat recept har en egen form, `SavedRecipe`, med id och kostnader.

## Används av

| Tjänst | Endpoint | Roll |
|---|---|---|
| ai-service | `POST /api/ai/recipes` | Skickar ett (1) `Recipe`. Anropet är `{ "message": "..." }`. |
| ai-service | `POST /api/ai/chat` | AI:ns svar i `response` har samma form, men som text |
| meal-planning-service | anropar `POST /api/ai/recipes` | Läser alla fält |
| meal-planning-service | `POST /api/recipes` | Tar emot ett `Recipe` och sparar det |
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

## Regler

- Inget fält är `null`.
- Tal skrivs med punkt som decimaltecken: `0.5`, aldrig `"0,5"`.
- Fältordningen spelar ingen roll.
- En mottagare får läsa färre fält, men aldrig döpa om eller tolka om ett fält.
- `articleName` och `unit` kopieras från produkten i avtalslistan. När receptet sparas hämtar meal-planning-service namn, enhet och pris från avtalslistan, och fel enhet ger `UNIT_MISMATCH` (se [error.md](error.md)).
- AI-tjänsten skickar hela produktlistan inom sin konfigurerade gräns (`AI_MAX_PROMPT_BYTES`, normalt 64 000 UTF-8-byte för meddelandetexterna). Överskrids gränsen får anropet `422 AI_INPUT_TOO_LARGE`. Vid modellbyte ska gränsen lämna plats för svar och modellens interna format.

## Avvikelser idag

| Var | Avvikelse |
|---|---|
| meal-planning-service `SaveRecipeRequest` | Godkänner `amount` = 0 och en tom `ingredients`-lista. ai-service kräver mer än 0 och minst en ingrediens. |

Näringsuppskattningen hoppar över nollmängder för att kunna användas även med tidigare sparade recept.

## Ändra kontraktet

En ändring av ett fältnamn, en typ eller tillåtna värden:
1. uppdaterar `recipe.json` och den här filen i samma PR, och
2. granskas av någon som äger en tjänst i tabellen "Används av".
