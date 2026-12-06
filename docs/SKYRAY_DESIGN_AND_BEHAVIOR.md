# Skyray — ficha de diseño y comportamiento (AETHERIUM)

Estado: **design**. Este documento define la especie; no declara implementación Paper ni modelo Fabric.

## Identidad
- ID adulto: `aetherium:skyray`
- Nombre: Skyray, Mantarraya Celeste
- Cría: `aetherium:skyray_calf` — Cría de Skyray
- Mundo de origen: Aeralith — Islas Suspendidas
- Rol previsto: montura planeadora de nivel 26
- Autoridad: Paper controla identidad, movimiento, energía, montura, daño y persistencia. Fabric solo representa modelo, animación, partículas y audio opcional.

## Silueta y anatomía
Skyray debe leerse como una mantarraya aérea, no como un pez con alas pegadas. El cuerpo central es un rombo ancho y aplanado, con cabeza frontal corta y dos lóbulos cefálicos discretos. Las aletas pectorales forman una única silueta continua con el disco corporal y se articulan desde sus raíces; no son alas emplumadas ni extremidades humanoides. La cola es larga, fina y segmentada, con una aleta estabilizadora pequeña al final.

- Vista superior: disco romboidal ancho, puntas de aleta elegantes y cola centrada.
- Vista frontal: perfil bajo, cara amable y dos aletas que pueden elevarse/descender.
- Vista lateral: vientre claro, dorso arqueado en planos y cola claramente separada.
- La cría conserva la misma lectura anatómica, pero con disco más redondo, aletas cortas y cola proporcionalmente más corta.

## Materiales y paleta
- Dorso: azul profundo/índigo con planos de luz cian.
- Bordes de aleta: degradación pixelada en azul cielo y turquesa; evitar gradientes borrosos.
- Vientre: marfil frío con patrón de constelaciones en azul grisáceo.
- Núcleo dorsal: pequeñas marcas cristalinas celestes; emisión muy moderada y localizada.
- Ojos: grandes, expresivos y volumétricos, iris turquesa en 2–3 tonos, pupila definida y brillos pixelados.
- La textura debe ser pixel-art nítido, con volúmenes cúbicos/facetados y lectura Minecraft a distancia normal.

## Conducta prevista (no implementada)
1. Reposo: flota estable, aletas ondulan lentamente y cola corrige el balance.
2. Planeo: mantiene las aletas extendidas y realiza microajustes de borde.
3. Aleteo: batido amplio y coordinado para ganar altura o despegar.
4. Giro: inclina el disco y retrasa ligeramente la aleta exterior.
5. Descenso: pliega parcialmente las puntas, orienta la cabeza y curva la cola.
6. Aterrizaje: amortigua con aletas y estabiliza el cuerpo antes de reposar.
7. Alerta: eleva las puntas de las aletas y concentra el brillo del núcleo.

## Montura y reglas de juego previstas
- El vuelo/planeo debe ser server-authoritative; no confiar en física calculada solo por Fabric.
- Definir energía, coste de ascenso, regeneración en planeo y límites de altura antes de implementar.
- El cliente recibe estados discretos y los interpola visualmente; un jugador vanilla conserva la entidad base y el comportamiento seguro definido por Paper.
- No permitir duplicación de montura al desmontar, cambiar dimensión, desconectar o perder seguimiento.
- La cría no es montura hasta que exista una progresión explícita; por ahora es criatura acompañante/de fauna.

## Integración y criterios de salida
- Mantener IDs estables y sincronizar el registro visual de Aetherium-TEXTURAS-3D.
- No añadir comando spawn ni controlador Paper hasta aprobar el diseño de movimiento y el contrato de red.
- No marcar pilot/runtime/in_game_verified por la existencia de esta ficha.
- La implementación futura requiere pruebas de energía, límites, colisiones, desconexión, late tracking, clientes Fabric y vanilla en Minecraft Java 1.21.4.


## Adaptador visual cliente — 2026-12-05

El primer adaptador Fabric del modelo usa entidades vanilla pacíficas como portadoras compatibles:
- Adulto `aetherium:skyray`: `Allay` como entidad base de fallback vanilla.
- Cría `aetherium:skyray_calf`: `Bat` como entidad base de fauna/compañía, nunca montura.
- El cliente reemplaza la apariencia únicamente cuando Paper sincroniza el UUID con el species ID exacto; Allays y murciélagos normales conservan su renderer vanilla.
- Paper deberá desactivar la IA autónoma de la entidad base y controlar movimiento, vuelo, colisiones, energía, dueño y persistencia. El fallback vanilla no debe atacar ni producir mecánicas exclusivas del mod.
- Estados visuales previstos para el adulto: `idle_float`, `glide`, `flap_up`, `turn_left`, `turn_right`, `dive`, `land`, `alert`. La cría usa `juvenile_idle` y `juvenile_swim`.

Este adaptador está en integración y sujeto a compilación CI. No equivale a un piloto Paper: aún no hay spawn, PDC, controlador de vuelo ni sincronización desde el servidor para Skyray. Si las pruebas revelan limitaciones de Allay/Bat como portadoras, se cambiará la entidad base antes de implementar el piloto, sin alterar los IDs de especie.


## Piloto de identidad Paper — 2026-12-05

Se incorporó `SkyrayPilot` para las dos variantes:
- Adulto: Allay portador, PDC `species_id=aetherium:skyray` y `skyray_version=1`.
- Cría: Bat portador, PDC `species_id=aetherium:skyray_calf` y versión 1.
- Ambos son persistentes, sin IA vanilla y sin gravedad autónoma; el cliente Fabric reemplaza su apariencia solo al recibir el ID exacto asociado al UUID.
- Comando administrativo: `/eonarisskyray info`, `/eonarisskyray spawn [adult|calf] [jugador]`.
- El comando es solo para pruebas de identidad y render. Todavía no habilita montar, volar ni invocar mediante huevo de Zoológico.

### Límites expresos del piloto
- Skyray adulto aún no es montura funcional: no hay controlador de vuelo, input de pasajero, energía, límites de altura, colisiones de vuelo ni persistencia de energía.
- La cría es fauna/compañía y nunca se monta.
- La sincronización de especie y estado inicial se envía al iniciar tracking; falta probar tracking tardío y reconexiones en servidor real.
- El fallback Allay/Bat conserva el modelo vanilla para jugadores sin Fabric; no debe dependerse del mod para que la entidad exista.
- El huevo del Zoológico sigue sin invocar: este comando es temporal y administrativo.

El piloto de identidad queda registrado como `identity_pilot`, no como montura completa ni como entidad verificada en juego. La CI de Paper debe compilar y probar el JAR; la validación real exige Minecraft Java 1.21.4, clientes Fabric y vanilla, revisión de Blockbench y pruebas multijugador.


## Controlador de vuelo Paper — 2026-12-06

Se añadió `SkyrayFlightController` para la variante adulta:
- El dueño se guarda en PDC como UUID; solo ese jugador puede montar la mantarraya adulta.
- Paper recibe `PlayerInputEvent` y calcula el vector de movimiento en el servidor; Fabric solo recibe estados visuales.
- Controles actuales: WASD para dirección horizontal, Espacio para ascender, S para descender, sprint para acelerar y Shift para desmontar.
- Energía de vuelo de 0 a 100, persistida en PDC; el ascenso, desplazamiento y aceleración consumen energía. El descenso/planeo y el reposo permiten recuperarla.
- Al agotarse la energía, el servidor fuerza un descenso suave y bloquea la propulsión hasta recuperar una reserva mínima.
- La cría sigue siendo fauna/compañía: no se registra en el controlador y no puede montarse.
- El controlador restaura el registro de adultos persistentes al reiniciar el plugin y sincroniza cambios de animación con los jugadores que siguen a la entidad.

### Validación pendiente antes de producción

La implementación ya está en el repositorio, pero aún no debe considerarse vuelo certificado. La CI debe compilar y ejecutar pruebas de vectores; después hace falta probar en Paper 1.21.4: colisión con paredes/techos, límites del mundo, desconexión del jinete, desmontaje, recarga de chunks, persistencia de energía, late tracking y clientes Fabric/vanilla. El movimiento actual usa la física de velocidad de la entidad portadora Allay; si la prueba revela clipping o colisión inadecuada, habrá que sustituir el carrier antes de habilitar el huevo del Zoológico.
