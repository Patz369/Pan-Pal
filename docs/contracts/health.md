# Kontrakt: Health

**Ägare:** alla tjänster, gemensamt kontrakt
**Exempel:** [health.json](health.json)

## Används av

| Vem | Endpoint | Roll |
|---|---|---|
| product-service, ai-service, meal-planning-service | `GET /api/health` | Svarar `200` när tjänsten är igång |
| Railway | `GET /api/health` | Healthcheck vid deploy |
| CI och utvecklare | `GET /api/health` | Kontroll att tjänsten har startat |

## Fält

| Fält | Typ | Obligatoriskt | Regel |
|---|---|---|---|
| `status` | string | ja | `"UP"` |
| `service` | string | ja | Tjänstens eget namn: `"product-service"`, `"ai-service"` eller `"meal-planning-service"` |

## Regler

- En hälsokontroll per tjänst, alltid på `GET /api/health`.
- Kräver ingen token (`permitAll` i `SecurityConfig`).
- Det är statuskoden `200` som räknas. Railway och CI läser inte bodyn.

## Ändra kontraktet

En ändring av sökvägen eller fälten:
1. uppdaterar `health.json` och den här filen i samma PR, och
2. kontrollerar att Railways healthcheck och CI fortfarande pekar rätt.
