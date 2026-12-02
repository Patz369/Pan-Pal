# Guide: Your product list

Pot Patrol builds its recipes from **your product list** – the products and prices in your supplier agreement. This guide explains how the list works and what the file must look like.

## Why you need a product list

- Recipe suggestions only use products from your list.
- Prices and costs per serving are calculated from your list.
- Nutrition values and allergen symbols come from your list.

**Upload your product list before you start.** A new account starts with an empty product list. Until you have uploaded a list, you cannot create or edit recipes.

## Your list is personal

- **Only you can see your product list.** Other users have their own lists, and you cannot see theirs.
- Each new CSV import adds a separate product list to your account.
- Article numbers must be unique across your own lists. Different accounts can use the same article number.

## How to upload

1. Go to **Product list**.
2. Click **Import product list**.
3. Enter a supplier and category, then click **Choose CSV file**.
4. Click **Import** and confirm with **Yes, add the list**.

When the import is done, you will see how many products were imported.

## Start with the template

The easiest way to get the format right is to use the template: [product-list-template.csv](product-list-template.csv)

1. Download the template and open it in Excel.
2. Replace the example products with your own products. Keep the first row (the column names) exactly as it is.
3. Save the file as **CSV UTF-8** and upload it.

The template already has the correct column names, so you do not need to type them yourself.

## Using your supplier's list

A list exported from your supplier usually has **other column names** than Pot Patrol expects, for example `Artnr` instead of `Artikelnummer`. Then the import stops with a message that a column is missing.

You can solve this in two ways:

- **Rename the columns** in your supplier's file so they match the column names in this guide, or
- **Copy your products** into the template.

Columns that Pot Patrol does not use can stay in the file. They are ignored.

## Good to know

- **To update a list**, click the supplier name and choose **Replace CSV**. This replaces the products in the selected list.
- **If one row is wrong, nothing is imported.** Existing lists are kept. Fix the file and try again.

## Your saved recipes when you replace or delete a list

- **Your saved recipes are kept.** They still show the products, amounts and prices from when they were saved.
- **If a product is no longer in your list**, the recipe still shows it. The nutrition estimate says *"The article is not in the product list"* for that product.
- **When you edit a recipe**, every ingredient must exist in your current list. Use **Replace ingredient** for products that are no longer in the list before you save.
- **When you save the changes**, the recipe gets the prices from your current list.

## File format

- The file must be a **CSV file** with **semicolon (;)** as separator.
- Save it as **UTF-8**. In Excel: *Save as* → **CSV UTF-8 (comma delimited) (\*.csv)**. Excel uses semicolons automatically with Swedish settings.
- The **first row** must contain the column names.
- Numbers can be written the Swedish way: `1 250,00` and `0,5` both work.

> **Important:** The file itself is always written **in Swedish**: column names, categories, units and allergen names must be spelled **exactly as in this guide** – even when you use the app in English. The English translations below are only there to explain what each value means.

## Required columns

| Column name (write exactly) | In English | What it means | Example |
|---|---|---|---|
| `Artikelnummer` | Article number | Must be **unique** in the file. | `AVT-0405` |
| `Benämning` | Product name | The name shown in the app | `Couscous, fullkorn` |
| `Kategori` | Category | See the list below | `Pasta, gryn och torrvaror` |
| `Enhet` | Unit | **`kg`**, **`L`** (litre) or **`st`** (pieces) | `kg` |
| `Total nettomängd` | Total net amount | Total amount in the package, in the unit above | `4` |
| `Pris per försäljningsenhet (kr)` | Price per sales unit (SEK) | Price for the whole package | `152,00` |

Rows **without** an article number are skipped. This means you can use them as headings in the file, for example `;Fisk och skaldjur;;;`.

## Optional columns

These columns are not required, but without them the app has less information to show.

| Column name (write exactly) | In English | Without it |
|---|---|---|
| `Näringsvärden (fiktiva uppskattningar)` | Nutrition values (see format below) | Nutrition shows as **Missing** |
| `Allergener (EU 14, utifrån projektets ingrediensdata)` | Allergens (see format below) | Allergen symbol shows **?** (unknown) |

### Nutrition values

Written as JSON, per 100 g, per 100 ml or per piece:

```
{"basis":"per_100_g","energyKcal":350,"proteinG":13,"carbohydratesG":66,"fatG":2.5}
```

- `basis` must be `per_100_g`, `per_100_ml` or `per_piece`.
- All four values must be numbers, 0 or higher.
- For the category `Förbrukningsvaror` (non-food), leave the field empty or write `Ej livsmedel`.

### Allergens

Use the Swedish names of the EU-14 allergens, separated by semicolons. Add `(kan innehålla spår)` (= may contain traces) after an allergen for possible traces. The names must be spelled exactly as below, otherwise the app shows **?**.

| You write | The app shows |
|---|---|
| `Mjölk` | Contains milk |
| `Mjölk; Soja (kan innehålla spår)` | Contains milk, may contain traces of soy |
| `Inga EU-14 angivna i projektets ingrediensdata` | No allergens declared |
| empty or `Okänt` | **?** – unknown allergen information |

| Write exactly | In English |
|---|---|
| `Spannmål som innehåller gluten` | Cereals containing gluten |
| `Kräftdjur` | Crustaceans |
| `Ägg` | Eggs |
| `Fisk` | Fish |
| `Jordnötter` | Peanuts |
| `Soja` | Soy |
| `Mjölk` | Milk |
| `Nötter` | Tree nuts |
| `Selleri` | Celery |
| `Senap` | Mustard |
| `Sesamfrön` | Sesame seeds |
| `Svaveldioxid och sulfiter` | Sulphur dioxide and sulphites |
| `Lupin` | Lupin |
| `Blötdjur` | Molluscs |

## Categories

Write the category exactly as in the left column. **A category the app does not recognise is saved as `Övrigt` (Other)** – the import does not stop.

| Write exactly | In English |
|---|---|
| `Nötkött` | Beef |
| `Lamm` | Lamb |
| `Kyckling` | Chicken |
| `Fläskkött` | Pork |
| `Viltkött` | Game meat |
| `Chark och färdig produkt` | Cold cuts and ready-made products |
| `Färdig vegetarisk produkt` | Ready-made vegetarian products |
| `Fisk och skaldjur` | Fish and seafood |
| `Vegetariskt protein` | Vegetarian protein |
| `Baljväxter` | Legumes |
| `Mejeri` | Dairy |
| `Mejeri storhushåll` | Dairy, catering size |
| `Mejeri och ost` | Dairy and cheese |
| `Mejeri och alternativ` | Dairy and alternatives |
| `Ägg` | Eggs |
| `Färska grönsaker` | Fresh vegetables |
| `Färska örter` | Fresh herbs |
| `Frysta grönsaker` | Frozen vegetables |
| `Frysta örter` | Frozen herbs |
| `Färsk frukt och bär` | Fresh fruit and berries |
| `Fryst frukt och bär` | Frozen fruit and berries |
| `Pasta, gryn och torrvaror` | Pasta, grains and dry goods |
| `Konserver och burkar` | Canned goods and jars |
| `Konserver, frukt och tillbehör` | Canned goods, fruit and accompaniments |
| `Buljong och fond` | Stock and broth |
| `Såser och smaksättare` | Sauces and flavourings |
| `Sås och tillbehör` | Sauce and accompaniments |
| `Oljor` | Oils |
| `Vinäger och smaksättare` | Vinegar and flavourings |
| `Sylt och tillbehör` | Jam and accompaniments |
| `Kryddor och torkade örter` | Spices and dried herbs |
| `Kryddor och tillbehör` | Spices and accompaniments |
| `Bakning och dryck` | Baking and drinks |
| `Dryck` | Drinks |
| `Bröd och tillbehör` | Bread and accompaniments |
| `Bröd och bakeoff` | Bread and bake-off |
| `Förbrukningsvaror` | Consumables (non-food) |
| `Övrigt` | Other |

## Example

This is what the beginning of the template looks like:

```
Artikelnummer;Benämning;Kategori;Enhet;Total nettomängd;Pris per försäljningsenhet (kr);Näringsvärden (fiktiva uppskattningar);Allergener (EU 14, utifrån projektets ingrediensdata)
;Pasta, gryn och torrvaror;;;;;;
AVT-0405;Couscous, fullkorn;Pasta, gryn och torrvaror;kg;4;152,00;"{""basis"":""per_100_g"",""energyKcal"":350,""proteinG"":13,""carbohydratesG"":66,""fatG"":2.5}";Spannmål som innehåller gluten
```

The second row has no article number, so it is skipped and works as a heading. In Excel you do not see the extra quotation marks around the nutrition values – Excel adds them when it saves the file.

## Common problems

| Problem | What to do |
|---|---|
| The import stops with an error | Check the row number in the message. Common causes: a required column is empty, a price or amount is not a number, or the same article number appears twice. |
| A column is reported as missing (*saknas*) | A required column is missing or misspelled. Check the column names in the first row – they must be in Swedish. Easiest: use the template. |
| Unknown unit | `Enhet` must be `kg`, `L` or `st`. |
| Nutrition shows **Missing** | The nutrition column is missing or empty for that product. |
| Allergen symbols show **?** | The allergen column is missing, empty, or the allergen name is not spelled exactly as in the list above. |
| A product ends up under **Övrigt** | The category is misspelled or not in the list above. |
| Strange characters (Ã¤ instead of ä) | The file is not saved as UTF-8. Save it again as **CSV UTF-8**. |
