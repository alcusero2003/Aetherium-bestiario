# AETHERIUM — Bestiario de los Mundos Colisionados

**Repositorio del catálogo, lore, plugin Paper y registro de descubrimientos de EÓNARIS.**
Objetivo: Minecraft Java 1.21.4 · Paper 1.21.4 / Java 21. El cliente Fabric visual se desarrolla y compila exclusivamente en `Aetherium-TEXTURAS-3D`.

> «No todas las criaturas nacieron en este mundo. Algunas llegaron cuando los mundos chocaron. Otras estaban aquí antes de que existiera el cielo.»

## Principios del bestiario

- Cada especie tiene un ID estable `aetherium:<id>`, nombre, nivel, vida, mundo de origen, hábitat, comportamiento, lore y ficha de registro.
- Los niveles indican el peligro y la progresión de la criatura; no sustituyen el rango de aventurero del jugador.
- Las criaturas deben sentirse parte de ecosistemas: territorio, horarios, alimentación, reacción a clima, facciones y eventos.
- Los modelos, texturas, animaciones, sonidos y efectos se mostrarán mediante el cliente Fabric y el resource pack oficial. Paper conserva la autoridad sobre IA, daño, vida, drops, domesticación, inventario y persistencia.
- La barra de vida y el nombre se muestran sobre la criatura cuando el jugador está cerca y tiene línea de visión. Se ocultan a distancia para no llenar la pantalla.
- No se usarán modelos, sonidos ni diseños copiados de franquicias. El horror cósmico toma inspiración atmosférica de relatos clásicos, pero las especies de AETHERIUM son originales.

## Contenido inicial

### 10 monturas únicas

| ID | Especie | Nivel | Vida | Mundo de origen | Rol |
|---|---|---:|---:|---|---|
| `aetherium:solaryn` | Solaryn, corcel del alba | 12 | 180 | Elarion, Reino Celestial | Montura terrestre veloz |
| `aetherium:kirin_jade` | Kirin de Jade | 18 | 240 | Shenzhōu, Dinastía Esmeralda | Montura terrestre y salto |
| `aetherium:umbrafang` | Umbrafang, lobo de eclipse | 22 | 210 | Nhal’Zur, Dominio Abisal | Montura terrestre nocturna |
| `aetherium:skyray` | Skyray, mantarraya celeste | 26 | 160 | Aeralith, Islas Suspendidas | Montura voladora |
| `aetherium:drakeling_onyx` | Dracónido Ónice | 32 | 280 | Vhar-Khaz, Yermo Dracónico | Montura voladora de combate limitado |
| `aetherium:mossback` | Mossback, coloso musgoso | 15 | 420 | Thal’Mora, Bosque Primordial | Montura pesada y resistente |
| `aetherium:mirrordeer` | Ciervo Espejo | 20 | 190 | Lunargenta, Bosque de los Reflejos | Montura veloz y evasiva |
| `aetherium:thunderstag` | Astado del Trueno | 29 | 260 | Khar-Dûn, Estepas de Tormenta | Montura de carga y embestida |
| `aetherium:abyssal_seahorse` | Hipocampo Abisal | 24 | 220 | Nym’Raal, Océano Hundido | Montura acuática |
| `aetherium:clockwork_griffin` | Grifo de Bronce Astral | 35 | 300 | Ordelia, Ciudad de los Engranajes | Montura voladora avanzada |

### 10 criaturas hostiles

| ID | Especie | Nivel | Vida | Mundo de origen | Amenaza |
|---|---|---:|---:|---|---|
| `aetherium:the_hollow_choir` | El Coro Hueco | 18 | 160 | Vesper, Mundo del Eco | Canto que desorienta |
| `aetherium:veil_stalker` | Acechante del Velo | 24 | 220 | Nhal’Zur, Dominio Abisal | Cazador de emboscada |
| `aetherium:starved_oracle` | Oráculo Hambriento | 31 | 260 | Xal’Thuun, Mar de las Estrellas Muertas | Maldiciones y proyectiles |
| `aetherium:riftmaw` | Fauces de la Grieta | 27 | 340 | Khar’Voth, Fractura Intermundos | Depredador subterráneo |
| `aetherium:ashen_colossus` | Coloso de Ceniza | 38 | 900 | Pyrhoss, Mundo de Ceniza | Jefe de zona |
| `aetherium:moonless_matron` | Matriarca Sin Luna | 29 | 380 | Umbrael, Jardín Nocturno | Invoca crías sombrías |
| `aetherium:coral_wraith` | Espectro Coralino | 21 | 190 | Nym’Raal, Océano Hundido | Hostigador acuático |
| `aetherium:iron_psalmist` | Salmista de Hierro | 33 | 420 | Ordelia, Ciudad de los Engranajes | Guardia blindado |
| `aetherium:many-eyed pilgrim` | Peregrino de los Mil Ojos | 42 | 520 | Xal’Thuun, Mar de las Estrellas Muertas | Horror cósmico élite |
| `aetherium:worldscar_titan` | Titán de la Cicatriz | 55 | 2400 | Khar’Voth, Fractura Intermundos | Jefe mundial |

## Identidad visual y HUD de criaturas

Sobre cada criatura visible se presentará una placa discreta, integrada al estilo AETHERIUM:

1. Nombre de la especie (nombre propio, no ID técnico).
2. Nivel: `NIV. 24`.
3. Barra de vida con vida actual/máxima y color por estado.
4. Indicador de élite/jefe solo cuando corresponda.

La placa siempre seguirá la posición de la criatura, orientada hacia cámara, con escala estable y sin tapar al jugador. La barra se actualiza desde el estado autoritativo del servidor; no se simula vida localmente. Se oculta tras obstáculos o a distancia configurable. Para monturas aliadas se muestra un marco más sereno y un indicador de vínculo, no una barra hostil agresiva.

## Libro: Bestiario de los Mundos Colisionados

Objeto único: **EÓNARIS — El Atlas de las Almas y los Mundos Perdidos**. Es un libro persistente ligado al jugador, no una lista global que revele especies que nunca encontró.

Cada ficha puede desbloquearse al:
- Ver la criatura por primera vez a distancia de observación.
- Escanearla con una herramienta de investigación.
- Recoger una muestra, rastro, huevo o resto relacionado.
- Derrotarla (se registra como abatida, sin exigir matar para conocer su lore).
- Domesticar o vincular una montura.

Cada ficha guarda:
- Nombre, ID interno, nivel y categoría.
- Estado: rumor / avistada / estudiada / abatida / vinculada.
- Mundo de origen y hábitat conocido.
- Lore completo, leyendas y fragmentos recuperados.
- Fecha/orden del primer encuentro, cantidad de avistamientos y derrotas.
- Debilidades observadas, comportamiento y materiales conocidos, solo después de descubrirlos.

El libro tendrá pestañas: **Monturas**, **Hostiles**, **Neutrales**, **Mundos**, **Descubrimientos** y **Leyendas**. Las fichas bloqueadas aparecen como siluetas con texto «Aún no has descubierto esta especie». El lore no se revela completo por matar una criatura: se recupera explorando, leyendo rastros y encontrando archivos del mundo.

Los datos de descubrimiento se guardan por jugador en el servidor, sobreviven a reinicios y no pueden duplicarse mediante desconexión, intercambio o cambio de dimensión. El libro abre una interfaz del mod cliente. Al abrirlo, Fabric solicita un snapshot individual a Paper; el servidor devuelve la observación y las evidencias persistidas para ese jugador. El servidor valida todos los desbloqueos.

## Mejoras de diseño para las 20 entidades

Cada criatura ahora documenta rol ecológico, horarios de actividad, relaciones sociales, señal distintiva, método de investigación, variante, reglas de IA y comportamiento en combate o cuidado de montura. Los hostiles incluyen fases y contrajuego anunciado; las monturas incluyen cuidado, límites de stamina y condiciones de vínculo. El catálogo mantiene el estado de diseño y no afirma que las entidades estén implementadas.

## EÓNARIS: nuevas ideas integradas

- Laboratorio de campo para cruzar muestras, huellas, sonidos y observaciones.
- Red de vínculos ecológicos entre depredadores, presas y especies simbióticas.
- Rutas migratorias reconstruidas con avistamientos propios.
- Archivo de encuentros memorables y álbum de linajes.
- Expediciones cooperativas con progreso individual.
- Cronología de la Colisión con fuentes contradictorias.
- Conservación, rescate y protección de nidos como alternativas al combate.
- Página del Arquitecto para hitos globales del servidor.

## Lore de los mundos colisionados

La colisión no fusionó los mundos de forma limpia. Sus fronteras dejaron cicatrices, biomas mezclados y criaturas desplazadas. Cada especie conserva señales de su mundo: anatomía, materiales, hábitos, idioma simbólico y reacción a las grietas. Descubrir una criatura permite reconstruir la historia de su mundo y la razón por la que llegó a AETHERIUM.

## Reglas técnicas para futuras implementaciones

- Paper 1.21.4 / Java 21 como autoridad de entidad, atributos, IA, daño, drops, domesticación y persistencia.
- Cliente Fabric oficial para modelos, animaciones, HUD, sonidos posicionales y páginas ilustradas del códice.
- IDs namespaced estables; nunca identificar especies solo por el nombre visible.
- Spawn por bioma, dimensión, horario, clima, evento y límites de población configurables.
- Niveles, vida, daño, velocidad, resistencias, habilidades y botín configurables por especie.
- Evitar IA de alto coste por tick; usar objetivos/eventos y actualizaciones escalonadas.
- Las monturas deben tener controles, velocidad, stamina, capacidad de carga y reglas de vuelo/agua propias.
- No se marca ninguna criatura como implementada hasta tener modelo, animación, sonido, IA, drops, spawn y pruebas dentro del juego.

## Estado

**Fase actual: piloto de runtime + expansión del catálogo.** El Zorrito Susurrante de Jade es la primera especie conectada de extremo a extremo en código. Las otras 20 especies siguen siendo diseño/lore; no están todavía implementadas como entidades jugables.


## El libro único: EÓNARIS

**EÓNARIS — El Atlas de las Almas y los Mundos Perdidos** es el nombre definitivo del códice del bestiario. No es solo un catálogo: reconstruye la memoria de las especies y de los mundos según lo que cada jugador descubre.

Funciones diseñadas:
- Bestiario progresivo con páginas ilustradas que se completan por etapas.
- Atlas de los mundos colisionados y biomas descubiertos.
- Cuaderno personal para notas, observaciones y rutas de rastreo.
- Ciclos ecológicos: horarios, clima, alimentación, migración, depredadores y presas.
- Archivo de reliquias, muestras, huevos, escamas, plumas y materiales investigados.
- Leyendas fragmentadas y secretos que conectan especies de mundos distintos.
- Investigación con rangos: Curioso, Rastreador, Naturalista, Cronista de Mundos y Custodio de la Cicatriz.
- Expediciones variadas: observación, rastreo, protección de nidos, muestras sin daño, exploración y cacerías de leyenda.
- Páginas secretas como La página que respira, El mapa imposible, El nombre borrado, La genealogía rota y El último cielo.
- Láminas, sellos de mundo, tintas y separadores coleccionables, sin vender ventajas de combate.
- Progreso privado por jugador; compartir una página no revela sus notas ni transfiere su códice.

Documentos:
- `data/codex-eonaris-v1.json`: especificación estructurada.
- `docs/eonaris-reader-experience.md`: texto de apertura, experiencia narrativa, páginas secretas y expediciones.
- `docs/codex-and-nameplate-spec.md`: comportamiento funcional de fichas y placas de criaturas.

Texto de apertura:
> «No busques aquí una lista de monstruos. Busca los nombres de aquello que sobrevivió al fin de su mundo. Cada huella es una historia. Cada colmillo, una guerra. Cada criatura recuerda un cielo que quizá ya no exista.»

**Estado:** el piloto ya registra descubrimientos por jugador en Paper y el lector Fabric consulta la observación y las evidencias del Zorrito Susurrante de Jade. La conexión de datos del códice está implementada para esta especie; el catálogo completo y las demás pestañas siguen pendientes.


## Nueva colección: la vida de AETHERIUM

Se añadió una colección de 20 especies originales en `data/life-collection-v1.json`:
- 5 neutrales, 5 especies pequeñas, 5 crías y 5 animales extraordinarios.
- Cada ficha exige silueta y piezas anatómicas propias, rig, animaciones, sonidos, conducta, hábitat y evidencias no letales para EÓNARIS.
- Las crías requieren familia, progenitor o nido válido; no aparecen aisladas.
- El diseño limita IA y población por región para proteger el rendimiento.

## Integración Fabric + Paper

- `docs/fabric-paper-runtime-bridge-v1.md`: contrato de protocolo, autoridad del servidor, sincronización del libro, HUD y etapas de implementación.
- `docs/eonaris-expansion-ideas.md`: parentesco, calendario de vida, diario sonoro, rastros, santuarios, migraciones, museo y rescates.

**Importante:** esta entrega amplía catálogo y contratos técnicos; no es todavía un plugin Paper ni un mod Fabric compilable. El protocolo de consulta individual de EÓNARIS y el primer lector Fabric ya están conectados en código. El siguiente hito es ampliar el snapshot a más especies/categorías y validar la comunicación real en Minecraft.


## Runtime y repositorios responsables

- **Este repositorio (Aetherium-bestiario):** plugin Paper. Controla identidad de especie, IA, conducta, atributos, drops, persistencia y evidencias de EÓNARIS.
- **Aetherium-TEXTURAS-3D:** único mod cliente Fabric oficial. Controla GeckoLib, geometría, texturas, animaciones y efectos visuales.
- El cliente Fabric es opcional. El servidor Paper no exige instalarlo y mantiene la autoridad del gameplay.
- El antiguo módulo `runtime/fabric` queda archivado como prototipo histórico; no es una segunda distribución ni debe publicarse. El contrato vigente está en `docs/PAPER_FABRIC_CONTRACT.md`.
- La compilación y el artefacto Fabric se generan desde el repositorio Aetherium-TEXTURAS-3D; aquí las Actions deben validar el plugin Paper y el catálogo.

### Estado real del piloto

El Zorrito Susurrante de Jade (`aetherium:jade_whisperfox`) es la primera integración vertical. El plugin Paper tiene spawn de prueba, conducta de descanso/alerta/olfateo/forrajeo, persistencia de descubrimientos y sincronización de estados. El mod cliente separado contiene el renderer GeckoLib y los recursos del piloto. La integración aún requiere pruebas reales dentro de Minecraft y multiplayer. El repositorio compañero `Aetherium-TEXTURAS-3D` genera cinco cues OGG originales durante el build y los reproduce posicionalmente para clientes Fabric que siguen al zorrito. El códice ahora solicita y muestra el progreso individual persistido por Paper. Los clientes vanilla conservan el gameplay, pero no reciben esos efectos sonoros personalizados. Falta validar todas estas funciones dentro de Minecraft y multiplayer.

## Producción coordinada Bestiario + Texturas 3D

**Plan de producción vigente:** al comenzar la oleada de Solaryn, este repositorio y `Aetherium-TEXTURAS-3D` se desarrollarán juntos. El Bestiario no queda reducido a un listado de nombres ni espera a que el mod visual termine: ambos repositorios avanzan por entidad y por lote, con entregables sincronizados.

### Responsabilidades de este repositorio

- Mantener el catálogo maestro de especies y sus IDs estables.
- Completar lore, origen, hábitat, ecología, relaciones entre especies, variantes y progresión de descubrimiento.
- Implementar en Paper identidad, spawn, IA, atributos, combate, domesticación, drops y persistencia según el alcance de cada especie.
- Ampliar EÓNARIS: fichas, evidencias, investigación, expediciones, atlas y progreso individual.
- Definir y mantener el contrato de datos con el mod cliente, sin duplicar su implementación Fabric.

### Entregables sincronizados con AETHERIUM-TEXTURAS-3D

Para cada entidad de la oleada se enlazarán: `species_id`, ficha de Bestiario, estado de gameplay, geometría, atlas, animaciones, audio, renderer y estado de pruebas. Los IDs y contratos se acuerdan aquí y se consumen desde el mod cliente. Las criaturas ya avanzadas (incluido el Zorrito y el Kirin) se conservan y se completan; las nuevas se incorporan al mismo pipeline.

### Orden y calidad

1. Auditar y consolidar el estado real de todas las especies ya iniciadas.
2. Completar los pilotos existentes sin borrar progreso.
3. Abrir la oleada Solaryn y trabajar las entidades restantes por lotes coordinados.
4. En cada lote, actualizar plugin/catálogo/EÓNARIS en este repositorio y modelos/texturas/animaciones/renderers en el mod cliente.
5. Validar compatibilidad Paper 1.21.4 + Fabric 1.21.4, clientes con y sin mod, y sincronización multiplayer.

No se considera una entidad terminada por aparecer en el JSON, tener lore o compilar su modelo. El estado de implementación y el de arte se registran por separado; `in_game_verified` exige pruebas reales en Minecraft. Esta planificación no declara implementadas las especies que aún son diseños.


## Registro maestro de producción

`data/production-registry-v1.json` reúne las **40 especies únicas** procedentes del catálogo de monturas/hostiles y de la colección de vida. Es el índice de seguimiento entre definición Bestiario, estado runtime Paper y estado visual del mod. El Zorrito conserva su condición de piloto Paper; el Kirin conserva su avance de modelado/textura; Solaryn abre la siguiente incorporación de montura. Los estados de diseño no equivalen a entidades jugables.

### Validar el registro coordinado

Desde la raíz del repositorio, ejecutar `python tools/validate_production_registry.py`. El validador compara los IDs, nombres y grupos del registro con `data/species-v1.json` y `data/life-collection-v1.json`, y detecta especies ausentes, extra o duplicadas. La integración de este comando como paso obligatorio de GitHub Actions queda pendiente de incorporarlo al workflow existente.
