# Kontrakt: WeeklyMenu

**Ägare:** meal-planning-service

## API

| Anrop | Vad det gör | Svar |
|---|---|---|
| `POST /api/weekly-menus` | Skapar en matsedel | `201` med den sparade matsedeln |
| `GET /api/weekly-menus` | Listar användarens matsedlar, senaste vecka först | `200` med en lista |
| `GET /api/weekly-menus/{id}` | Hämtar en matsedel | `200` med matsedeln |
| `PUT /api/weekly-menus/{id}` | Uppdaterar en matsedel | `200` med den uppdaterade matsedeln |
| `DELETE /api/weekly-menus/{id}` | Tar bort en matsedel | `204` utan innehåll |

Alla anrop kräver inloggning. Backend hämtar ägaren från
autentiseringen. Att ta bort en matsedel lämnar sparade recept kvar.

## Fält vid sparande

| Fält | Typ | Regel |
|---|---|---|
| `name` | text | Obligatoriskt, högst 255 tecken |
| `weekStartDate` | datum | Obligatoriskt, en måndag i formatet `YYYY-MM-DD` |
| `theme` | text | Valfritt. `SPRING`, `SUMMER`, `AUTUMN`, `WINTER`, `CLASSIC`, `RETRO_DINNER`, `CHALKBOARD` eller `RUSTIC_BISTRO` |
| `note` | text | Valfri anteckning, högst 255 tecken |
| `slots` | lista | Obligatorisk, får vara tom och får innehålla högst 14 rutor |

Om `theme` utelämnas eller är `null` används `CLASSIC` vid skapande. Vid
`PUT` behålls då matsedelns tidigare tema. Om `note` utelämnas vid `PUT` tas
den tidigare anteckningen bort.

## Måltidsrutor

Varje inskickad ruta har `dayOfWeek` (`MONDAY` till `SUNDAY`) och
`mealType` (`LUNCH` eller `DINNER`). Samma kombination får bara anges en gång.

- En ruta blir tom om `recipeId` saknas eller är `null` och `customText` saknas,
  är `null` eller bara innehåller blanktecken.
- En textruta använder `customText`, till exempel ”Rester”.
- En receptruta använder ett positivt heltal som `recipeId` och kan ha eget
  `displayName` och `description`. Om `displayName` saknas eller är blankt
  används receptets namn för en ny länk och rutans tidigare visningsnamn
  när samma recept-id sparas om i samma ruta.
- En ruta med `recipeId` får inte samtidigt innehålla egen text i `customText`.
- `customText`, `displayName` och `description` får vara högst 255 tecken.
- En ny receptlänk måste peka på ett sparat recept som tillhör användaren.
- Vid `PUT` blir en utelämnad eller tom ruta tom i den sparade matsedeln.
  Med `"slots": []` töms hela veckan.

## Svar

Varje matsedel i svaret innehåller `id`, `name`, `weekStartDate`, `theme`,
`note` och alla 14 rutor i `slots`. I en tom ruta är `recipeId`, `customText`,
`displayName` och `description` alla `null`. Varje ruta har `recipeMissing`.
Fältet är `true` om rutan har ett `recipeId` men receptet inte längre hittas
för användaren.

En befintlig länk till ett raderat recept får sparas om med samma
`recipeId` i samma ruta. Skicka med rutans sparade `displayName` och
`description` för att behålla menytexten. Om `description` utelämnas
tas den tidigare beskrivningen bort. Vid ny hämtning är `recipeMissing`
fortfarande `true` så länge receptet saknas.

## Exempel och fel

Se [exempel på ett sparanrop](weekly-menu.json). Exemplet förutsätter att
recept `42` är sparat av användaren. Rutor som saknas i listan blir tomma.

| HTTP-status | Felkod | När den används |
|---|---|---|
| `400` | `VALIDATION_FAILED` | Uppgifterna är ogiltiga, till exempel om veckan börjar på en tisdag eller samma ruta anges två gånger. |
| `400` | `INVALID_JSON` | Begäran kan inte läsas som JSON för en matsedel. |
| `404` | `WEEKLY_MENU_NOT_FOUND` | Matsedeln finns inte eller tillhör en annan användare. |
| `404` | `RECIPE_NOT_FOUND` | Det nya receptet som rutan ska länka till finns inte bland användarens sparade recept. |

Fel följer det gemensamma [felkontraktet](error.md).
