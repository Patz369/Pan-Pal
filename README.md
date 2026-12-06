# Pan Pal

Pan Pal hjälper dig att ta fram och spara recept, hantera egna avtalslistor och planera veckans måltider med Pot Plot. Se [guiden för lokal körning](README_PROJECT.md) för installation och konfiguration.

Det här är den fristående [publika projektkopian](https://github.com/Patz369/Pan-Pal). Projektet började som kursprojektet Pot Patrol. [requirements.md](requirements.md) innehåller den ursprungliga uppgiften.

## Ursprungliga kursinstruktioner

En i gruppen forkar det här repot som vanligt. Resten av gruppen arbetar i den forken. Allt ni behöver finns här.

## Läs först

**[requirements.md](requirements.md)** är uppgiften. Den beskriver produkten, arbetssättet, tidslinjen, slutredovisningen och kraven för G.

Grupprojektet ger IG eller G. VG avgörs av den individuella inlämningen, som har ett eget repo.

## Vad som redan finns

Ingen kod. Temat väljer ni själva, så ni bygger projektet från grunden. Repot innehåller bara processdokumentationen, med rubriker att utgå från:

```text
docs/
    produktvision.md        vecka 1, presenteras för beställaren
    kostnadsforslag.md      vecka 1, utfallet fylls i vecka 7
    swot.md                 vecka 1
    definition_of_done.md   vecka 2, uppdateras efter retrospektiverna
    sprintar/
        sprint_0.md         review- och retroanteckningar, en fil per sprint
        ...
        sprint_4.md
    gruppreflektion.md      efter varje retrospektiv
    overlamning.md          klar torsdag vecka 5
    forvaltningsplan.md     vecka 6
.gitignore                  håller .env och byggresultat utanför Git
```

Koden lägger ni bredvid `docs/`, en mapp per mikrotjänst.

## Kom igång vecka 1

1. Välj Product Owner.
2. Sätt upp ert Jira-projekt och bjud in beställaren. Vi går igenom Jira under vecka 1.
3. Fyll i `produktvision.md`, `kostnadsforslag.md` och `swot.md` inför pitchen.
4. Börja tidrapportera i Jira från första dagen.

## Fyra fällor som kostar tid

**1. API-nyckeln hamnar i Git.** Nyckeln till LLM-tjänsten ska ligga i en `.env`-fil lokalt och som secret i GitHub Actions. Den finns redan i `.gitignore`. En nyckel som har pushats en gång måste bytas, även om ni tar bort den i nästa commit.

**2. Tidrapporteringen börjar för sent.** Utan timmar från vecka 1 kan ni inte jämföra kostnadsförslaget med utfallet vid slutredovisningen. Att räkna fram timmarna i efterhand blir gissningar.

**3. En person blir "frontendpersonen".** Alla ska bygga hela features genom hela stacken. Den som bara har rört en del av systemet får svårt i sin individuella del av slutredovisningen.

**4. Dokumentationen skrivs i vecka 7.** Anteckningar från review och retrospektiv skrivs samma dag som mötet. Det tar tio minuter då, men en hel dag i efterhand, och då minns ingen vad som sades.

**Lycka till**
