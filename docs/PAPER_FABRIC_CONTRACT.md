# Contrato Paper ↔ Fabric — Zorrito Susurrante de Jade

Versión del contrato: 1
Minecraft: Java 1.21.4
Identidad estable: `aetherium:jade_whisperfox`

## Autoridad
- Paper/Bestiario es la autoridad de identidad, IA, conducta, atributos, persistencia y descubrimientos.
- Fabric/Texturas 3D es opcional y solo representa la identidad y el estado recibidos.
- Si Fabric no está instalado, el servidor sigue funcionando y el jugador conserva el zorro vanilla.
- El cliente nunca decide domesticación, drops, daño, alimentación ni progreso de EÓNARIS.

## Canales S2C
Todos los mensajes son plugin messages de Minecraft con strings UTF-8 precedidos por longitud VarInt. Los campos se escriben en el orden indicado.

| Canal | Campos en orden |
|---|---|
| `aetherium:entity_species` | UUID de entidad, ID de especie |
| `aetherium:entity_behavior` | UUID de entidad, estado de conducta |
| `aetherium:codex_evidence` | ID de especie, ID de evidencia |
| `aetherium:entity_audio` | UUID de entidad, ID de evento de audio |
| `aetherium:codex_data` | ID de especie, boolean descubierto, IDs de evidencias separados por coma |

El codec Fabric usa `PacketCodecs.STRING` para cada campo. El escritor Paper usa prefijo VarInt UTF-8 compatible con el formato de string de Minecraft. El canal de audio solo se envía a los jugadores que están siguiendo a la criatura.

## Consulta del códice C2S → S2C
- Fabric envía `aetherium:codex_request` con el string `open` al abrir EÓNARIS o recibir una evidencia.
- Paper responde por `aetherium:codex_data` con el ID de especie, un booleano de descubrimiento y la lista de evidencias persistidas para ese UUID de jugador.
- El cliente solo presenta el snapshot recibido; Paper sigue siendo la única autoridad. El formato de evidencia usa IDs seguros separados por coma.

## Estados de conducta
Los valores permitidos son `idle`, `walk`, `alert`, `rest` y `sniff`. Prioridad del servidor: descanso, alerta, olfateo, movimiento y reposo normal. El servidor emite cambios de estado a los jugadores que están siguiendo la entidad y envía el estado actual al comenzar el seguimiento.

## Eventos de audio
Los IDs permitidos son `jade_whisperfox.breath`, `jade_whisperfox.sniff`, `jade_whisperfox.call`, `jade_whisperfox.forage` y `jade_whisperfox.alert`. Paper emite señales semánticas al comenzar una alerta y al recolectar una semilla; Fabric valida el ID del evento y conserva la señal por UUID durante un máximo de 40 ticks del mundo cliente para evitar cues obsoletos. La caché acepta que el mensaje de audio llegue antes que el mensaje de identidad; el cliente solo reproduce el cue cuando encuentra la entidad UUID y confirma su ID `aetherium:jade_whisperfox`. La señal `jade_whisperfox.forage` activa una animación GeckoLib de recolección de 0,9 s. Las señales caducan en 40 ticks; el cliente aplica cooldown por evento y prioridad alerta > forrajeo > olfateo > respiración/llamada. Los cinco OGG originales son síntesis procedural determinista generada desde `tools/generate_audio.py` durante el build del mod cliente, registrados en `sounds.json` y reproducidos desde la posición de la entidad con atenuación de 24 bloques. No son grabaciones ni sonidos tomados de otras franquicias. Paper ya no emite sonidos vanilla duplicados para estos eventos. La reproducción solo existe para clientes Fabric; el gameplay sigue funcionando para clientes vanilla.

## Reglas de render
- La sustitución se activa únicamente con UUID + ID de especie exacto.
- Un zorro sin identidad AETHERIUM mantiene el renderer vanilla.
- Los datos de identidad y conducta se eliminan cuando la entidad se descarga del cliente.
- Los manifiestos, geometría, textura y animaciones comparten el mismo ID estable.
- No marcar `in_game_verified` hasta validar visualmente en Minecraft.

## Piloto
El Zorrito Susurrante de Jade es la primera integración vertical. La conducta de olfateo permanece el tiempo suficiente para que el siguiente ciclo de sincronización pueda transmitirla; caminar se transmite como estado explícito cuando la velocidad horizontal supera el umbral del servidor.

## Pendiente de validación
- Confirmar orden de llegada entre spawn de entidad y mensajes de identidad en conexión real.
- Verificar animaciones GeckoLib, UV, escala, sombras y orientación en Minecraft 1.21.4.
- Probar varios jugadores, entrada tardía al rango, descarga/recarga de chunks y reconexión.
- Verificar en juego la reproducción de los cinco OGG originales y sus cooldowns.
- Verificar que cada evento se reproduzca una sola vez por disparador y solo para clientes dentro del seguimiento de la entidad.
