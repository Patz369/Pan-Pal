# Kontrakt: Product

**Ägare:** product-service
**Exempel:** [product.json](product.json)

## Används av

| Tjänst | Endpoint | Läser |
|---|---|---|
| product-service | `GET /api/products`, `GET /api/products?search=` | Skickar alla fält |
| ai-service | anropar `GET /api/products` | Alla fält |
| meal-planning-service | anropar `GET /api/products` | Alla utom `productCategory` |
| frontend | anropar `GET /api/products` | Alla fält |

## Fält

| Fält | Typ | Obligatoriskt | Regel |
|---|---|---|---|
| `articleNumber` | string | ja | Unik nyckel, t.ex. `AVT-0001` |
| `articleName` | string | ja | Max 255 tecken |
| `productCategory` | string | ja | Visningsnamn, t.ex. `"Nötkött"`, aldrig enum-namnet |
| `unit` | string | ja | Exakt ett av `"kg"`, `"L"`, `"st"` |
| `unitQuantity` | number | ja | Förpackningens mängd i `unit`, större än 0 |
| `priceSEK` | number | ja | Pris per förpackning i SEK, minst 0, två decimaler |

## Regler

- Inget fält är `null`.
- Tal skrivs med punkt som decimaltecken: `1040.00`, aldrig `"1040,00"`.
- Fältordningen spelar ingen roll.
- En mottagare får läsa färre fält, men aldrig döpa om eller tolka om ett fält.

## Ändra kontraktet

En ändring av ett fältnamn, en typ eller tillåtna värden:
1. uppdaterar `product.json` och den här filen i samma PR, och
2. granskas av någon som äger en tjänst i tabellen "Används av".