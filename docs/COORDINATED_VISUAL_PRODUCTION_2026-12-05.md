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


## Actualización: Kirin de Jade incorporado al pipeline (2026-12-05)

- Paper: añadido `KirinJadePilot`, ID `aetherium:kirin_jade`, nivel 18, 160 HP y velocidad 0.33; spawn administrativo mediante `/eonariskirin spawn` y consulta `/eonariskirin info`. El ID se envía a clientes que empiezan a rastrear la montura.
- Fabric: `KirinJadeModel` y `KirinJadeAnimatable` añadidos; la ruta compartida del renderer de caballo selecciona Solaryn o Kirin por UUID/species ID. Caballos normales conservan el renderer vanilla.
- Animaciones conectadas: idle, walk, trot, look, snort, guard y rest. Los estados Paper alimentan walk/gallop/look; los estados más específicos quedan listos para ampliación de comportamiento.
- Registro de producción actualizado: Kirin pasa a `pilot` en Paper y `integrating` en visual. No está verificado en juego; falta revisión Blockbench/UV y prueba Minecraft 1.21.4 con clientes Fabric y vanilla.
- Validación automática del registro Bestiario aprobada. La compilación Paper falló inicialmente por escapes de salto de línea introducidos en el archivo principal; se corrigió el archivo y se inició un nuevo build para confirmar la corrección.

## Actualización: Skyray y su cría pasan a blockout visual (2026-12-05)

- Identidades conservadas: `aetherium:skyray` (adulto) y `aetherium:skyray_calf` (cría), origen Aeralith — Islas Suspendidas.
- El repositorio Texturas 3D ya contiene blockout geométrico, rigs, clips prototipo y generador de atlas para ambas especies.
- Adulto: mantarraya aérea de disco romboidal, aletas pectorales articuladas y cola estabilizadora. Cría: silueta más compacta y animaciones juveniles propias.
- Paper sigue sin runtime para estas especies; no hay comando spawn, vuelo ni controlador de montura implementados. Fabric todavía no tiene renderer.
- Estado sincronizado: `modeling` en el registro visual; `design` para comportamiento/runtime del Bestiario. Pendiente revisión Blockbench, integración renderer/protocolo y pruebas Minecraft 1.21.4 Fabric + vanilla.
