# Pipeline de skins y modelos 3D de criaturas AETHERIUM

Este estándar se aplica al bestiario y al piloto Zorrito Susurrante de Jade. Separa tres capas que no deben mezclarse:

1. **Identidad de especie (servidor):** el Paper asigna un `species_id` persistente. El cliente no decide la especie por el nombre visible.
2. **Modelo 3D (cliente):** GeckoLib usa un archivo geo por criatura, con huesos estables y pivotes coherentes. Las animaciones solo manipulan huesos existentes.
3. **Skin/textura (cliente):** PNG bajo el namespace `assets/aetherium_bestiary/textures/entity/`; el modelo y su UV deben compartir la misma resolución declarada.

## Reglas de calidad

- El arte fuente se mantiene una sola vez en `assets/textures/entity/`. Gradle lo empaqueta en la ruta runtime del mod; no se debe duplicar el mismo PNG dentro de `runtime/fabric/src/main/resources`.
- Texturas pixel-art con bordes limpios, paleta propia y contraste legible a distancia. No escalar una textura pequeña con filtros borrosos.
- Mantener una hoja UV consistente con `texture_width` y `texture_height` del geo. Revisar costuras, caras invertidas, zonas transparentes y solapamientos antes de dar una skin por terminada.
- Cada variante visual debe tener un ID estable y una textura explícita. No inferir variantes desde el nombre del mob.
- Las capas cosméticas (marcas, adornos, accesorios) deben ser huesos o cubos separados cuando necesiten animarse; evitar cubos flotantes sin pivote.
- El modelo debe conservar silueta reconocible en vista frontal, lateral y trasera. Cola, hocico, orejas y patas necesitan volumen y articulaciones legibles.
- Mantener el renderer vanilla para entidades que no tengan el `species_id` registrado por AETHERIUM.

## Rig del Zorrito Susurrante de Jade

Huesos base: `root`, `body`, `chest`, `head`, `ear_left`, `ear_right`, cuatro patas y dos secciones de cola. Elementos distintivos: corona de jade y espinas dorsales. Los nombres de hueso son contrato entre geo y animation JSON; si se renombra uno, actualizar ambos archivos en el mismo cambio.

## Variantes de skin previstas

- `jade_whisperfox`: aspecto base rojizo, crema y jade.
- Variantes futuras: `moonlit`, `bamboo_ancient`, `ember`; cada una requiere PNG real y entrada de catálogo. No registrar variantes con archivos ausentes.
- Las variantes son cosméticas salvo que el diseño de juego indique expresamente otra cosa; no cambian estadísticas ni permisos.

## Checklist de aceptación

- [ ] PNG existe, dimensiones coinciden con UV y se abre correctamente.
- [ ] Geo JSON válido y todos los huesos referenciados por animaciones existen.
- [ ] Renderer GeckoLib carga geo, textura y animaciones desde el mismo namespace.
- [ ] Idle, walk, alert, sniff y sleep no producen saltos de pivote ni partes separadas.
- [ ] Entidades vanilla normales siguen usando su renderer vanilla.
- [ ] En multijugador, todos los clientes reciben la misma identidad de especie y variante.
- [ ] Revisar en juego con luz diurna/nocturna y desde cuatro ángulos antes de aprobar arte final.

## Nota sobre skins de jugadores

Las skins de jugadores (modelo clásico 64x64, brazos slim/wide y capas) son un sistema distinto. No se deben forzar dentro de GeckoLib ni sustituir por texturas de criaturas. Si el bestiario incorpora NPCs humanoides, se debe crear un pipeline separado que respete el modelo de jugador y sus capas.
