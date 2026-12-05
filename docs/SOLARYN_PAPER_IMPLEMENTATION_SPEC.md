# Solaryn, Corcel del Alba — especificación de implementación Bestiario

Estado: **piloto Paper de identidad/aparición compilado**. El piloto usa temporalmente un caballo vanilla domesticado, propietario persistente y silla. La identidad Paper se sincroniza con el renderer Fabric registrado; no equivale a la montura final ni al gameplay completo.

## Identidad estable
- ID: `aetherium:solaryn`
- Nivel: 12
- Mundo de origen: Elarion — Reino Celestial
- Hábitat: praderas altas y santuarios solares
- Rol: montura neutral de exploración y aceleración corta
- Salud objetivo: 180
- Movimiento objetivo: velocidad 0.34, salto 1.4, resistencia 120 (valores de diseño; calibrar con pruebas).

## Ecología y aparición
Solaryn vive en pequeños grupos cerca de santuarios solares y praderas altas. Actividad preferente durante el amanecer y con clima despejado. Evita regiones de ceniza. La población debe limitarse por mundo/bioma y región configurable; nunca realizar búsquedas globales por tick. El ejemplar dominante guía el grupo y las apariciones deben respetar presupuesto de entidades y distancia de jugadores.

Su dieta es fruta solar y heno limpio. La recuperación de resistencia aumenta al descansar en praderas abiertas durante el amanecer. La variante de Mediodía se reserva para una fase posterior: crin marfil y mayor tolerancia al calor; no implementar como recolor simple si su anatomía/ornamentos requieren cambios.

## Temperamento y vínculo
Temperamento noble: no inicia agresión y rechaza a quien lo golpea. Para vincularlo, el jugador ofrece fruta solar durante el amanecer y completa una carrera de confianza sin golpearlo. El proceso debe ser validado en servidor, persistir por UUID y no duplicar recompensas al reconectar o cambiar de mundo.

## Montura y controles
- Montar solo después del vínculo; dueño guardado por UUID.
- Movimiento terrestre con velocidad objetivo 0.34 y salto objetivo 1.4.
- Resistencia máxima objetivo 120; el sprint consume resistencia y se recupera descansando/hábitat.
- Sobrecarga: primero penalización de movimiento y luego negativa temporal a moverse; nunca expulsar al jinete de forma peligrosa.
- Desmontar debe buscar una posición segura y libre; no colocar al jugador dentro de bloques, lava o vacío.
- Caída: sin inmunidad universal. Aplicar reglas normales salvo una habilidad expresamente probada.
- Paso del Alba: aceleración breve con estela cosmética, sin daño ni empuje a otras entidades. Cooldown y coste de resistencia autoritativos en Paper; Fabric solo representa animación/partículas.
- Desconexión, muerte, chunk unload y reinicio deben conservar vínculo y estado de forma consistente.

## EÓNARIS — evidencias
Progresión individual: rumor → avistada → estudiada → comprendida → vinculada.
Evidencias no letales: huellas doradas al amanecer, observación de conducta de manada, semillas dispersadas, hábitat de pradera y fragmento de lore. No revelar coordenadas exactas ni estadísticas no observadas. Vincularlo desbloquea sello de Elarion y arte cosmético de la ficha, no una ventaja de combate desbalanceada.

## Contrato Paper → Fabric
Paper conserva la autoridad sobre species_id, dueño, vínculo, resistencia, montura, cooldown, estado de movimiento y descubrimientos. El cliente Fabric recibe solo cambios significativos y presenta modelo, animación y efectos; nunca calcula velocidad, stamina ni éxito de domesticación. Clientes sin el mod deben poder montar y jugar con una representación vanilla funcional.

## Pruebas obligatorias antes de activar
1. Spawn por bioma/horario y límites de población.
2. Domesticación válida/inválida, reconexión y prevención de duplicados.
3. Montar, caminar, galopar, saltar, agotamiento y recuperación.
4. Desmontar en terreno sólido, junto a paredes, agua y desniveles.
5. Persistencia al descargar chunk, reiniciar servidor y cambiar dimensión.
6. EÓNARIS con dos jugadores y progreso individual.
7. 20–30 jugadores simulados/activos y medición de coste de IA.
8. Cliente Fabric y cliente vanilla simultáneos.

**Implementado en el piloto:** comando `/eonarissolaryn spawn|info`, entidad caballo marcada con `aetherium:solaryn`, dueño, persistencia, silla y estadísticas iniciales. Paper envía identidad y estados semánticos de movimiento al cliente que rastrea la entidad: `idle`, `walk`, `gallop` y `look`; los cambios se publican solo al cambiar de estado y el ciclo se detiene al descargarse o morir la entidad. Fabric ya tiene controladores para `look` y `dawn_step`, además de los estados básicos.\n\n**Pendiente:** entidad/anatomía final en lugar del caballo vanilla, IA y ecología, domesticación por fruta solar, vínculo EÓNARIS, controles especiales, resistencia, activación autoritativa del Paso del Alba y validación real del renderer en juego. El cliente no puede activar por sí solo `dawn_step`; ese estado queda reservado para la futura habilidad validada por Paper.


## Actualización de implementación — Paso del Alba (2026-12-05)

El piloto ya ejecuta **Paso del Alba** desde Paper al pulsar **F** (intercambio de mano). La habilidad valida que el dueño esté montado, que Solaryn esté en el suelo, que el cooldown haya terminado y que haya al menos 28 puntos de energía. Consume 28/100, aplica un impulso direccional de 1.18 con elevación mínima de 0.34, establece 160 ticks de cooldown y regenera 0.35 por tick cuando el cooldown termina. Paper genera partículas y sonido, y publica el estado `dawn_step` a los clientes que rastrean la montura; Fabric reproduce el clip GeckoLib correspondiente. Los jugadores vanilla pueden activarla con F sin instalar el mod.

Se aislaron las reglas de elegibilidad y el cálculo del impulso en funciones puras y se añadieron pruebas unitarias para propietario, suelo, cooldown, energía, dirección según yaw y velocidad vertical. Esto valida la lógica aislada, no sustituye la prueba dentro de Minecraft.

**Pendiente:** reemplazar el caballo vanilla por la anatomía final, completar IA/ecología y domesticación por fruta solar, vínculo EÓNARIS, revisar equilibrio de energía/cooldown y validar con clientes Fabric y vanilla simultáneos en Minecraft 1.21.4.


### Hardening adicional del Paso del Alba
- El coste de energía se persiste inmediatamente al activar la habilidad, además del guardado periódico, para evitar recuperar energía gastada tras un cierre inesperado.
- Los jugadores que empiezan a rastrear a Solaryn durante la ventana de efecto reciben el estado `dawn_step` actual en vez de un estado de movimiento genérico; la animación se sincroniza también para observadores que llegan tarde.
