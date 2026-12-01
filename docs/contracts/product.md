# Kontrakt: Product

**Ägare:** product-service
**Exempel:** [product.json](product.json)

## Används av

| Tjänst | Endpoint | Läser |
|---|---|---|
| product-service | `GET /api/products`, `GET /api/products?search=` | Skickar alla fält |
| ai-service | anropar `GET /api/products` | Artikelnummer, namn och enhet till prompten. `productCategory`, `allergens` och namn för att filtrera bort produkter enligt valda kostpreferenser, se [recipe.md](recipe.md#filtrering-av-avtalslistan). Laktosfri tolkas som allergenet `Mjölk`, inte som laktosinnehåll. |
| meal-planning-service | anropar `GET /api/products` | Artikelnummer, namn, enhet, förpackningsmängd, pris och `nutritionEstimate` |
| frontend | anropar `GET /api/products` | Befintliga produktfält och `allergens`. Receptvyerna använder allergenuppgifterna när både artikelnummer och produktnamn stämmer. |

## Fält

| Fält | Typ | Obligatoriskt | Regel |
|---|---|---|---|
| `articleNumber` | string | ja | Unik bland användarens samtliga avtalslistor, t.ex. `AVT-0001` |
| `articleName` | string | ja | Max 255 tecken |
| `productCategory` | string | ja | Visningsnamn, t.ex. `"Nötkött"`, aldrig enum-namnet |
| `unit` | string | ja | Exakt ett av `"kg"`, `"L"`, `"st"` |
| `unitQuantity` | number | ja | Förpackningens mängd i `unit`, större än 0 |
| `priceSEK` | number | ja | Pris per förpackning i SEK, minst 0, två decimaler |
| `nutritionEstimate` | object | nej | Projektets uppskattade demodata. Fältet utelämnas om uppgiften saknas eller artikeln är en förbrukningsvara. |
| `allergens` | object | ja | Allergenuppgifter från projektets avtalslista. |

### Näringsvärden och allergener

`nutritionEstimate` har `basis` (`per_100_g`, `per_100_ml` eller `per_piece`) och fyra numeriska värden: `energyKcal` i kcal samt `proteinG`, `carbohydratesG` och `fatG` i gram. Alla fyra gäller angiven mängdgrund. Värdena är minst noll och får ha högst sex heltalssiffror och sex decimaler. Mängdgrunden kan skilja sig från produktens försäljningsenhet och bevaras vid importen.

`allergens` har en `status` och två listor med svenska kategorinamn, `contains` och `mayContain`. `DECLARED` betyder att projektets data anger ingredienser eller möjliga spår i respektive lista. `NONE_DECLARED` betyder att inga EU-14 framgår av projektets ingrediensdata. `UNKNOWN` betyder att uppgiften är okänd. `NOT_FOOD` gäller förbrukningsvaror. De tre senare statusarna har tomma listor. Uppgifterna bygger på projektets demodata.

### Import

Importen läser kolumnerna `Näringsvärden (fiktiva uppskattningar)` och `Allergener (EU 14, utifrån projektets ingrediensdata)` efter rubrik. Äldre filer utan kolumnerna accepteras med okända uppgifter. En ifylld näringscell för en livsmedelsartikel ska vara ett JSON-objekt med de fem fälten ovan. En förbrukningsvara kan ha `Ej livsmedel` eller tomt näringsfält. En ogiltig uppladdning ger `400 INVALID_PRODUCT_LIST` före skrivning till katalogen.

Ett nytt konto börjar med en tom katalog. **Avtalslista** i appen lägger till separata leverantörslistor via `POST /api/product-lists`. `GET /api/products` och sökning läser alla listor som tillhör det inloggade kontot. `GET /api/products` returnerar `[]` när katalogen är tom. Receptfunktioner som behöver katalogen svarar då med [`409 PRODUCT_LIST_REQUIRED`](error.md).

Dubbla artikelnummer inom kontot avvisas före importen, även om stora och små bokstäver skiljer sig.

### Leverantörslistor

| Anrop | Begäran | Svar |
|---|---|---|
| `GET /api/product-lists` | | `200` med användarens listor |
| `GET /api/product-lists/{id}/products` | | `200` med produkterna i den valda listan, i samma format som `GET /api/products` |
| `PUT /api/product-lists/{id}/products` | Multipart med `file` (CSV) | `200` med listans metadata och nya radantal |
| `POST /api/product-lists` | Multipart med `file` (CSV), `supplier` och `category` | `201` med den nya listan |
| `PUT /api/product-lists/{id}` | JSON med `supplier` och `category` | `200` med den uppdaterade listan |
| `DELETE /api/product-lists/{id}` | | `204` utan innehåll |

Varje listsvar innehåller `id` (string), `supplier` (string), `category` (string) och `rowCount` (heltal, antal importerade produkter). Leverantör och kategori är obligatoriska vid skrivning och får vara högst 120 tecken vardera. Kategorin beskriver hela listan. Produktens `productCategory` hämtas fortfarande från CSV:n. Radantalet beräknas av servern utifrån sparade produktposter. En lista som saknas eller tillhör ett annat konto ger `404 PRODUCT_LIST_NOT_FOUND`.

Vid CSV-byte behåller listan sitt id, sin leverantör och sin kategori. Artikelnummer från den gamla versionen av samma lista kan återanvändas. Krockar med andra listor eller en ogiltig CSV ger `400 INVALID_PRODUCT_LIST` och den gamla versionen ligger kvar.

Vid borttagning raderas den valda listans metadata och produkter i samma transaktion. Andra listor och sparade recept finns kvar. Receptfunktioner som läser katalogen använder den återstående katalogen. Om listan saknas eller tillhör ett annat konto gäller `404 PRODUCT_LIST_NOT_FOUND` enligt [felkontraktet](error.md).

## Regler

- Inget fält är `null`.
- Tal skrivs med punkt som decimaltecken: `1040.00`, aldrig `"1040,00"`.
- Fältordningen spelar ingen roll.
- En mottagare får läsa färre fält, men aldrig döpa om eller tolka om ett fält.

## Ändra kontraktet

En ändring av ett fältnamn, en typ eller tillåtna värden:
1. uppdaterar `product.json` och den här filen i samma PR, och
2. granskas av någon som äger en tjänst i tabellen "Används av".
