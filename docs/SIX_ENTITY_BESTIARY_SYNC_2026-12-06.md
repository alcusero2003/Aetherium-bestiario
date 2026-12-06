# Sincronización del lote de seis entidades — 2026-12-06

## Alcance compartido con Aetherium-TEXTURAS-3D

El lote visual coordinado contiene cinco familias vanilla y una especie AETHERIUM:

- Vanilla: zombie, skeleton, creeper, spider y drowned.
- Especie AETHERIUM: aetherium:skyray (adulto) y aetherium:skyray_calf (cría).

**Regla de catálogo:** las cinco familias vanilla siguen siendo entidades normales de Minecraft. Sus rediseños son visuales y opcionales del cliente Fabric; no se registran como especies AETHERIUM, no alteran el total_unique_species=40, no reciben entradas de producción ni huevos del Zoológico. Se mantienen sus tipos, IA, atributos, hitboxes, navegación, ataques, drops y equipo vanilla.

## Skyray — estado sincronizado

- Identificadores estables: aetherium:skyray y aetherium:skyray_calf.
- Adulto: Allay portador con identidad PDC, persistencia y propietario por UUID; montura aérea.
- Cría: Bat portador, identidad propia, fauna/compañera; no montable.
- Paper: SkyrayPilot y SkyrayFlightController; vuelo, energía, entrada del pasajero y persistencia bajo autoridad del servidor.
- Fabric: renderer GeckoLib de adulto identificado por UUID/especie y sincronización de comportamiento; fallback Allay/Bat para entidades normales.
- Zoológico: hábitat aéreo, huevo de prueba catalogado; spawn_enabled=false hasta disponer del adaptador de invocación temporal y limpieza segura.

Los registros de producción y Zoológico ahora muestran Skyray como integrating, no modeling, porque la identidad Paper, el controlador de vuelo y la ruta del renderer ya existen. Esto no significa in_game_verified.

## Refinamiento visual Skyray — 2026-12-06

El mod cliente amplió los ciclos del adulto y la cría: movimiento secundario de cabeza, segmentos distales de las aletas y dos secciones de cola con seguimiento. El aleteo del adulto se ajustó a la duración real del clip (0,9 s); la cría conserva clips propios de reposo y nado. Los cambios están en validación CI y no se consideran aprobados visualmente hasta revisar Blockbench y Minecraft 1.21.4.

El catálogo del Zoológico y el registro de producción sincronizan ahora la cría como `identity_pilot` / `integrating`, fauna no montable. El huevo de prueba sigue con `spawn_enabled=false`.

## Gates aún abiertos

- Probar vuelo con colisiones reales, energía agotada, aterrizaje y desmontaje seguro.
- Probar desconexión/reconexión, cambio de dimensión, chunk unload/reload y tracking tardío.
- Revisar modelo, UV, pivotes y materiales en Blockbench.
- Probar con cliente Fabric y cliente vanilla en Paper 1.21.4.
- Mantener el huevo de prueba sin invocación mientras spawn_enabled=false.

## Fuente visual y contrato

El repositorio emparejado es Aetherium-TEXTURAS-3D, rama feature/fabric-visual-client-foundation. La rama de este repositorio es feature/jade-whisperfox-paper-pilot. Los IDs de especie y el estado Paper/Fabric deben permanecer sincronizados. La CI de cada repositorio debe validarse en el HEAD exacto antes de afirmar que el lote está compilado.