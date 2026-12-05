# AETHERIUM Bestiario — coordinación de producción visual
Fecha de corte: 2026-12-05

El Bestiario es la fuente de identidad, lore y comportamiento de especies. El mod opcional AETHERIUM Texturas 3D aporta geometría, atlas, animaciones y renderers. Ambos proyectos se coordinan por `species_id` y mantienen Paper como autoridad de juego.

## Estado de pilotos

| ID | Paper | Cliente visual | Pendiente principal |
|---|---|---|---|
| `aetherium:jade_whisperfox` | Identidad, conducta piloto y EÓNARIS | GeckoLib condicionado por identidad Paper | Contraste de atlas, rostro/colas y prueba en juego |
| `aetherium:kirin_jade` | Runtime aún no implementado | Blockout/atlas/clips prototipo; sin renderer runtime | Piloto Paper, renderer y revisión visual |
| `aetherium:solaryn` | Spawn e identidad Paper; estados básicos sincronizados | Renderer GeckoLib sobre caballo, species-gated | Conducta/ecología, vínculo EÓNARIS y Paso del Alba |
| `aetherium:umbrafang` | Identidad y controlador de montura, stamina persistente, salto/embestida y aullido | Renderer GeckoLib sobre lobo, species-gated | Revisión visual y pruebas de montura en juego |

## Reglas de coordinación

- Toda entidad actual y futura debe tener identidad estable y ficha en el registro compartido.
- Ninguna especie se considera runtime por existir solo en el catálogo narrativo.
- El cliente Fabric es opcional; Paper mantiene identidad, IA, combate, conducta y persistencia.
- La representación visual debe seguir el estándar anime 3D dentro de Minecraft: pixel-art nítido, volúmenes cúbicos/facetados y materiales diferenciados.
- Las mejoras del mod se aplican transversalmente a fauna, criaturas domésticas y salvajes, neutrales, monturas, hostiles, demonios, jefes y NPCs.
- El estado `in_game_verified` exige revisión Blockbench y prueba Minecraft Java 1.21.4 con clientes Fabric y vanilla.

## Seguimiento técnico

El registro de producción es `data/production-registry-v1.json` (40 especies únicas). El registro visual emparejado vive en el repositorio Aetherium-TEXTURAS-3D. La compilación del mod del 2026-12-05 pasó sus validadores de registro, UV, animaciones, empaquetado y subida de artefacto; eso no sustituye la validación visual dentro del juego.

Plan técnico y estado visual detallado: [COORDINATED_PRODUCTION_STATUS_2026-12-05.md](https://github.com/alcusero2003/Aetherium-TEXTURAS-3D/blob/feature/fabric-visual-client-foundation/docs/COORDINATED_PRODUCTION_STATUS_2026-12-05.md).
