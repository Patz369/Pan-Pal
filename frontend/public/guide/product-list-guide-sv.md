# Guide: Din avtalslista

Pot Patrol bygger sina recept på **din avtalslista** – produkterna och priserna i ditt avtal med leverantören. Den här guiden förklarar hur listan fungerar och hur filen ska se ut.

## Varför du behöver en avtalslista

- Receptförslagen använder bara produkter från din lista.
- Priser och kostnad per portion räknas ut från din lista.
- Näringsvärden och allergensymboler hämtas från din lista.

**Ladda upp din avtalslista innan du börjar.** Ett nytt konto börjar med en tom avtalslista. Innan du har laddat upp en lista kan du inte skapa eller redigera recept.

## Din lista är personlig

- **Bara du ser din avtalslista.** Andra användare har sina egna listor, och du kan inte se deras.
- Varje ny CSV-import lägger till en separat avtalslista på ditt konto.
- Artikelnummer ska vara unika bland dina egna listor. Två olika konton kan använda samma artikelnummer.

## Så laddar du upp

1. Gå till **Avtalslista**.
2. Klicka på **Importera avtalslista**.
3. Ange leverantör och kategori och klicka på **Välj CSV-fil**.
4. Klicka på **Importera** och bekräfta med **Ja, lägg till listan**.

När importen är klar ser du hur många produkter som lästes in.

## Börja med mallen

Det enklaste sättet att få rätt format är att använda mallen: [product-list-template.csv](product-list-template.csv)

1. Ladda ner mallen och öppna den i Excel.
2. Byt ut exempelprodukterna mot dina egna. Låt första raden (kolumnnamnen) vara exakt som den är.
3. Spara filen som **CSV UTF-8** och ladda upp den.

Mallen har redan rätt kolumnnamn, så du behöver inte skriva dem själv.

## Använda din leverantörs lista

En lista som du exporterar från din leverantör har oftast **andra kolumnnamn** än Pot Patrol förväntar sig, till exempel `Artnr` i stället för `Artikelnummer`. Då stoppas importen med ett meddelande om att en kolumn saknas.

Det kan du lösa på två sätt:

- **Byt namn på kolumnerna** i leverantörens fil så att de stämmer med kolumnnamnen i den här guiden, eller
- **Kopiera in dina produkter** i mallen.

Kolumner som Pot Patrol inte använder kan ligga kvar i filen. De ignoreras.

## Bra att veta

- **För att uppdatera en lista**, klicka på leverantörens namn och välj **Ersätt CSV**. Då byts produkterna i just den listan ut.
- **Om en rad är fel läses ingenting in.** Befintliga listor finns kvar. Rätta filen och försök igen.

## Dina sparade recept när du ersätter eller tar bort en lista

- **Dina sparade recept finns kvar.** De visar fortfarande produkterna, mängderna och priserna från när de sparades.
- **Om en produkt inte längre finns i din lista** visas den ändå i receptet. Näringsuppskattningen säger då att artikeln inte finns i avtalslistan.
- **När du redigerar ett recept** måste alla ingredienser finnas i din nuvarande lista. Använd **Byt råvara** för produkter som inte längre finns innan du sparar.
- **När du sparar ändringarna** får receptet priserna från din nuvarande lista.

## Filformat

- Filen ska vara en **CSV-fil** med **semikolon (;)** som avgränsare.
- Spara den som **UTF-8**. I Excel: *Spara som* → **CSV UTF-8 (kommaavgränsad) (\*.csv)**. Med svenska inställningar använder Excel semikolon automatiskt.
- **Första raden** ska innehålla kolumnnamnen.
- Tal kan skrivas på svenskt sätt: både `1 250,00` och `0,5` fungerar.

> **Viktigt:** Kolumnnamn, kategorier, enheter och allergennamn måste stavas **exakt som i den här guiden**, med samma stora och små bokstäver.

## Obligatoriska kolumner

| Kolumnnamn (skriv exakt) | Vad det betyder | Exempel |
|---|---|---|
| `Artikelnummer` | Produktens artikelnummer. Får bara förekomma **en gång** i filen. | `AVT-0405` |
| `Benämning` | Produktens namn, som det visas i appen | `Couscous, fullkorn` |
| `Kategori` | Produktkategori (se listan nedan) | `Pasta, gryn och torrvaror` |
| `Enhet` | **`kg`**, **`L`** eller **`st`** | `kg` |
| `Total nettomängd` | Total mängd i förpackningen, i enheten ovan | `4` |
| `Pris per försäljningsenhet (kr)` | Pris för hela förpackningen | `152,00` |

Rader **utan** artikelnummer hoppas över. Du kan alltså använda dem som rubriker i filen, till exempel `;Fisk och skaldjur;;;`.

## Valfria kolumner

De här kolumnerna behövs inte, men utan dem har appen mindre information att visa.

| Kolumnnamn (skriv exakt) | Vad det betyder | Om den saknas |
|---|---|---|
| `Näringsvärden (fiktiva uppskattningar)` | Näringsvärden (se format nedan) | Näringen visas som **Saknas** |
| `Allergener (EU 14, utifrån projektets ingrediensdata)` | Allergener (se format nedan) | Allergensymbolen visar **?** (okänt) |

Andra kolumner i filen (till exempel `Förvaring` eller `Land`) är tillåtna. Appen ignorerar dem.

### Näringsvärden

Skrivs som JSON, per 100 g, per 100 ml eller per styck:

```
{"basis":"per_100_g","energyKcal":350,"proteinG":13,"carbohydratesG":66,"fatG":2.5}
```

- `basis` ska vara `per_100_g`, `per_100_ml` eller `per_piece`.
- Alla fyra värden ska vara tal, 0 eller högre.
- För kategorin `Förbrukningsvaror` lämnar du fältet tomt eller skriver `Ej livsmedel`.

### Allergener

Skriv EU-14-allergenernas namn, åtskilda med semikolon. Lägg till `(kan innehålla spår)` efter en allergen om produkten kan innehålla spår. Namnen måste stavas exakt som nedan, annars visar appen **?**.

| Du skriver | Appen visar |
|---|---|
| `Mjölk` | Innehåller mjölk |
| `Mjölk; Soja (kan innehålla spår)` | Innehåller mjölk, kan innehålla spår av soja |
| `Inga EU-14 angivna i projektets ingrediensdata` | Inga allergener |
| tomt eller `Okänt` | **?** – okänd allergeninformation |

EU-14-allergenerna: `Spannmål som innehåller gluten`, `Kräftdjur`, `Ägg`, `Fisk`, `Jordnötter`, `Soja`, `Mjölk`, `Nötter`, `Selleri`, `Senap`, `Sesamfrön`, `Svaveldioxid och sulfiter`, `Lupin`, `Blötdjur`.

## Kategorier

Skriv kategorin exakt som nedan. **En kategori som appen inte känner igen sparas som `Övrigt`** – importen stoppas inte.

`Nötkött`, `Lamm`, `Kyckling`, `Fläskkött`, `Viltkött`, `Chark och färdig produkt`, `Färdig vegetarisk produkt`, `Fisk och skaldjur`, `Vegetariskt protein`, `Baljväxter`, `Mejeri`, `Mejeri storhushåll`, `Mejeri och ost`, `Mejeri och alternativ`, `Ägg`, `Färska grönsaker`, `Färska örter`, `Frysta grönsaker`, `Frysta örter`, `Färsk frukt och bär`, `Fryst frukt och bär`, `Pasta, gryn och torrvaror`, `Konserver och burkar`, `Konserver, frukt och tillbehör`, `Buljong och fond`, `Såser och smaksättare`, `Sås och tillbehör`, `Oljor`, `Vinäger och smaksättare`, `Sylt och tillbehör`, `Kryddor och torkade örter`, `Kryddor och tillbehör`, `Bakning och dryck`, `Dryck`, `Bröd och tillbehör`, `Bröd och bakeoff`, `Förbrukningsvaror`, `Övrigt`

## Exempel

Så här ser början av mallen ut:

```
Artikelnummer;Benämning;Kategori;Enhet;Total nettomängd;Pris per försäljningsenhet (kr);Näringsvärden (fiktiva uppskattningar);Allergener (EU 14, utifrån projektets ingrediensdata)
;Pasta, gryn och torrvaror;;;;;;
AVT-0405;Couscous, fullkorn;Pasta, gryn och torrvaror;kg;4;152,00;"{""basis"":""per_100_g"",""energyKcal"":350,""proteinG"":13,""carbohydratesG"":66,""fatG"":2.5}";Spannmål som innehåller gluten
```

Andra raden saknar artikelnummer, så den hoppas över och fungerar som rubrik. I Excel syns inte de extra citattecknen runt näringsvärdena – Excel lägger till dem när filen sparas.

## Vanliga problem

| Problem | Vad du gör |
|---|---|
| Importen stoppas med ett fel | Titta på radnumret i meddelandet. Vanliga orsaker: en obligatorisk kolumn är tom, ett pris eller en mängd är inte ett tal, eller samma artikelnummer finns två gånger. |
| En kolumn sägs saknas | En obligatorisk kolumn saknas eller är felstavad. Kontrollera kolumnnamnen på första raden. Enklast: använd mallen. |
| Okänd enhet | `Enhet` måste vara `kg`, `L` eller `st`. |
| Näringen visas som **Saknas** | Näringskolumnen saknas eller är tom för den produkten. |
| Allergensymbolerna visar **?** | Allergenkolumnen saknas eller är tom, eller allergenens namn är inte stavat exakt som i listan ovan. |
| En produkt hamnar under **Övrigt** | Kategorin är felstavad eller finns inte i listan ovan. |
| Konstiga tecken (Ã¤ i stället för ä) | Filen är inte sparad som UTF-8. Spara den igen som **CSV UTF-8**. |
