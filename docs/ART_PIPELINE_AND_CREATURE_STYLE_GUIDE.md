# AETHERIUM — Dirección de arte 3D y pipeline de criaturas

**Objetivo:** crear un bestiario 3D original, expresivo y reconocible, compatible con Minecraft Java 1.21.4, sin convertir las especies en recolores vanilla ni sacrificar rendimiento.

## Regla visual
La silueta debe identificar a cada especie incluso en sombra y a distancia. La geometría define la forma; la textura aporta materiales, marcas, desgaste, historia y contraste. El resultado debe sentirse como Minecraft ampliado, no como un personaje liso de otro videojuego.

## Herramientas
- **Blockbench:** modelado low-poly, huesos, UV, pintura sobre el modelo y animación. Editor principal.
- **Blender:** escultura conceptual y anatomía compleja; simplificar la geometría final para el lenguaje Minecraft.
- **Krita:** texturas pixel-art por capas, paletas, patrones, desgaste y máscaras.
- **GeckoLib:** reproducir animaciones de huesos/keyframes exportadas desde Blockbench en el mod Fabric.

Referencias:
- https://www.blockbench.net/
- https://blockbench.net/wiki/guides/minecraft-style-guide/
- https://blockbench.net/wiki/blockbench/formats/
- https://www.blender.org/
- https://krita.org/
- https://www.geckolib.org/
- https://modrinth.com/mod/geckolib/version/4.8.4
- https://docs.fabricmc.net/develop/entities/first-entity

## Estándar de calidad
- Cada especie necesita perfil frontal, lateral y trasero propios.
- Volumen real en hocicos, cejas, placas, cuernos, plumas, membranas y caparazones; evitar detalles planos pegados.
- Texturas con masas de color legibles, sombras, variación de material y acentos; no llenar cada píxel de ruido.
- Diferenciar pelaje mate, jade pulido, metal envejecido, hueso, cristal, coral, corteza, ceniza y membranas mediante patrones propios.
- Paleta deliberada de 5–8 tonos por material principal, sombras frías/cálidas y luces puntuales.
- Las marcas y ornamentos deben contar algo del lore, edad, hábitat o función ecológica.
- Animar peso y personalidad: respiración, anticipación, recuperación, microgestos, no solo patas.
- Transparencia para alas/membranas/espectros; emisión reservada para ojos, runas y cristales.
- No usar ruido aleatorio como sustituto del detalle pintado.

## Presupuestos iniciales (validar con profiling)
| Clase | Geometría objetivo | Textura base | Huesos |
|---|---:|---:|---:|
| Pequeña | 12–28 cubos | 64×64 | 8–16 |
| Mediana | 24–48 cubos | 128×128 | 12–24 |
| Montura grande | 35–70 cubos | 128×128 | 18–32 |
| Jefe/titán | 55–100 cubos por LOD | 128×128; 256×256 solo si se justifica | 24–40 |

Evitar geometría oculta, partículas permanentes, texturas 4K y animaciones a máxima calidad a cualquier distancia. Usar LOD y reducir efectos por distancia.

## Identidad por familias
- **Shenzhōu:** jade, bambú, seda, hojas, esmalte y trazos dorados; siluetas ágiles.
- **Lunargenta:** plata fría, nácar y vidrio lunar; reflejos suaves y patrones nocturnos.
- **Khar-Dûn:** piedra, cobre, tormenta y placas minerales; volúmenes compactos.
- **Nym’Raal:** coral, concha, bioluminiscencia controlada, membranas y aletas.
- **Pyrhoss:** basalto, ceniza, brasas internas y grietas térmicas.
- **Ordelia:** bronce, engranajes y mecanismos integrados anatómicamente.
- **Reinos celestiales:** marfil, oro pálido, plumas estructuradas y luz contenida.
- **Dominios abisales:** obsidiana, quitina, hueso oscuro y acentos espectrales.

Los hostiles no serán todos demonios humanoides: habrá siluetas insectoides, bestias, colosos, parásitos, espectros, organismos coralinos y anomalías.

## Proceso obligatorio por especie
1. Ficha de arte: rol, hábitat, escala, silueta, materiales y tres rasgos irrepetibles.
2. Bloqueo de geometría sin textura; revisar miniatura, distancia y contraluz.
3. Rig con nombres estables y pivotes en articulaciones reales.
4. UV y textura base; luego sombras, variación de material, marcas, desgaste y acentos.
5. Animaciones de reposo, locomoción, reacción, interacción ecológica y estado especial.
6. Revisar en Blockbench todas las animaciones e intersecciones.
7. Integrar Fabric/GeckoLib; Paper conserva IA, atributos, spawn y persistencia.
8. Probar rendimiento con grupos, distancia de renderizado y clientes oficiales.
9. Aprobación visual antes de reutilizar cualquier patrón.

## Piloto: Zorrito Susurrante de Jade
- Cuerpo cuadrúpedo compacto, pecho crema y lomo jade en capas.
- Cabeza expresiva, hocico corto y ojos oscuros con reflejo dorado.
- Orejas-hoja 3D con nervadura dorada.
- Dos colas articuladas independientes con puntas luminosas.
- Placas dorsales pequeñas de jade, no una armadura completa.
- Clips: idle, walk, alert, sleep y sniff.
- Atlas pixel-art 128×128.

## Integración
**Paper:** UUID, especie, vida, atributos, IA, población, spawn, persistencia y estado ecológico.
**Fabric:** geometría, textura, animaciones, capas emisivas y renderers. El cliente solo reemplaza la apariencia de entidades marcadas por el servidor; el resto de zorros vanilla conserva su renderer.
La versión de GeckoLib debe fijarse a una build Fabric de Minecraft 1.21.4 (4.8.4 está publicada para esa combinación); nunca mezclar loaders o versiones.

## Estado
Los archivos del piloto son assets iniciales editables/importables en Blockbench. Todavía necesitan revisión visual de UV, renderer Fabric/GeckoLib y prueba dentro de Minecraft. No declarar aprobados los modelos hasta completar esas pruebas.


## Acabado marmoleado y materiales minerales

El marmoleado es una estructura del material, no un filtro verde ni ruido aleatorio:
- Vetas principales de 2–5 px, ramificaciones de 1–2 px e inclusiones aisladas de 1 px en atlas 128×128.
- Las vetas siguen el volumen y la anatomía; cambiar su dirección y densidad entre cabeza, lomo, placas y cola.
- Mantener la mayor parte de la superficie como material base. Evitar cubrir toda la criatura con vetas.
- Jade: base verde profundo/medio, sombras frías, luces menta apagadas y oro viejo muy escaso. El material debe leerse opaco y mineral; emisión solo en cristales o puntos definidos.
- Mármol, piedra, hueso, cristal y metal requieren patrones distintos; no compartir un único shader/patrón recoloreado.
- Revisar continuidad en costuras UV, caras espejadas, texels estirados y bordes de atlas. Usar nearest-neighbor para pixel-art.

## Volumen adicional del piloto

El Zorrito Susurrante de Jade recibió una primera ampliación geométrica: mejillas, cejas/hocico en capas, bandas minerales en las dos colas y pequeños detalles de patas. El manifest pasa a `modeling` hasta revisar UV, intersecciones, pivotes y animaciones. No declarar esta ampliación aprobada visualmente hasta probarla dentro de Minecraft.

La siguiente criatura preparada para arte es el **Kirin de Jade**. Su ficha de concepto está en el repositorio de Texturas 3D; todavía no es un modelo ni una entidad runtime.

## Criterio común de entrega

Cada entidad debe mantener coherencia entre:
1. Silueta y volumen 3D.
2. Material y textura UV.
3. Rig y clips de animación.
4. Identidad/lore de EÓNARIS.
5. ID compartido Paper/Fabric.

Paper define la realidad de la criatura; Fabric solo representa el resultado. Un asset no se considera terminado por existir en el repositorio o compilar: requiere revisión de Blockbench y prueba in-game.


## Dirección reforzada: anime 3D dentro de Minecraft

La estética oficial de AETHERIUM combina expresividad anime con volumen cúbico Minecraft; no debe derivar hacia modelos lisos de fantasía realista ni hacia sprites planos.

- **Rostros:** ojos expresivos de lectura clara, iris de 2–3 tonos, pupila definida y brillos pixelados; cejas y mejillas con volumen geométrico. Hocicos cortos y expresiones legibles sin exageración caricaturesca.
- **Silueta:** proporciones estilizadas por especie. Se permite cabeza ligeramente mayor, orejas/crestas más expresivas y placas escalonadas, siempre manteniendo anatomía reconocible y escala jugable.
- **Geometría:** cubos biselados por escalones, prismas facetados y capas superpuestas. Evitar superficies esféricas lisas como forma dominante; los detalles deben tener volumen y pivotes útiles.
- **Textura:** pixel-art pintado a mano, sombras por planos, acentos limpios y materiales diferenciados. El sombreado debe reforzar el volumen, no simularlo con ruido o desenfoque.
- **Animación:** microgestos faciales, parpadeo, orejas reactivas, anticipación y recuperación. Cada movimiento debe comunicar peso y personalidad.
- **Cámara de validación:** capturas frontal, tres cuartos, lateral y trasera; revisar lectura a 8, 16 y 32 bloques.
- **Rendimiento:** los ojos y adornos deben compartir materiales/atlas siempre que sea posible; no multiplicar huesos para microdetalles rígidos.

El primer caso de aplicación es el Zorrito Susurrante de Jade; el Kirin de Jade sigue el mismo lenguaje con cuello elevado, cuerno facetado, placas de melena y ojos verdes expresivos. Estos criterios son una dirección artística, no una declaración de que ambas criaturas estén terminadas.
