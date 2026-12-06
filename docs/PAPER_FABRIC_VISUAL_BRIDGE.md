# Puente Paper 1.21.4 ↔ Fabric — identidad visual

## Alcance del primer runtime

Este módulo conecta la autoridad Paper con el mod opcional `Aetherium Texturas 3D`. Paper conserva el estado real; Fabric solo representa la apariencia y la animación.

### Canales y formato

| Canal | Campos, en orden | Uso |
|---|---|---|
| `aetherium:entity_species` | UUID, species ID | Selecciona el renderer custom solo para la entidad identificada |
| `aetherium:entity_behavior` | UUID, behavior state | Selecciona el clip GeckoLib |

Ambos campos son `PacketCodecs.STRING`: longitud VarInt seguida de bytes UTF-8. El plugin Paper codifica exactamente ese formato antes de llamar `Player.sendPluginMessage`.

IDs visuales admitidos por la API Paper (con portador obligatorio):
- `aetherium:jade_whisperfox` — Fox.
- `aetherium:solaryn` y `aetherium:kirin_jade` — Horse.
- `aetherium:umbrafang` — Wolf.
- `aetherium:skyray` — Allay; comportamiento inicial `idle_float`.
- `aetherium:skyray_calf` — Bat; comportamiento inicial `juvenile_idle`.

Los comandos de spawn de prueba de este primer módulo crean únicamente Skyray adulto y cría. Otros plugins pueden etiquetar entidades de los tipos indicados mediante la API pública, y el puente rechaza combinaciones de especie/portador incorrectas.

Estados permitidos: `idle_float`, `glide`, `flap_up`, `turn_left`, `turn_right`, `dive`, `land`, `alert`, `juvenile_idle`, `juvenile_swim`.

## Entidades vanilla remasterizadas

El cliente registra capas visuales aditivas para:
- `minecraft:zombie`
- `minecraft:skeleton`
- `minecraft:creeper`
- `minecraft:spider`
- `minecraft:drowned`

Estas capas se resuelven por EntityType vanilla. No se envía un species ID para ellas, no reciben huevos del Zoológico y no se reemplazan sus tipos, IA, navegación, atributos, hitboxes, ataques, drops, equipo ni comportamiento. Sin Fabric se conserva el renderer vanilla.

## Prueba de integración

1. Compilar el JAR de `runtime-paper` mediante GitHub Actions.
2. Instalarlo en un servidor de pruebas Paper 1.21.4 con Java 21.
3. Instalar el JAR `Aetherium Texturas 3D` en un cliente Fabric 1.21.4 con Fabric API y GeckoLib.
4. Ejecutar `/abestiary spawn skyray <jugador>` y `/abestiary spawn calf <jugador>`.
5. Confirmar que solo los Allays/Bats identificados muestran Skyray/cría; Allays y murciélagos normales deben seguir vanilla.
6. Entrar y salir del radio de seguimiento y confirmar que la identidad se resincroniza.
7. Repetir con un segundo cliente Fabric y con un cliente vanilla.
8. Confirmar que los cinco hostiles mantienen exactamente su comportamiento vanilla.

## API para otros plugins Paper

Otros plugins pueden obtener la instancia `AetheriumBestiaryRuntimePlugin` desde el PluginManager y llamar:
- `tagVisualEntity(entity, "aetherium:skyray", "idle_float")`
- `setVisualBehavior(entity, "glide")`

Los datos se persisten en PDC y se sincronizan a los jugadores cercanos. El plugin consumidor sigue siendo responsable de IA, movimiento, montura, colisiones, stamina, daño y persistencia de gameplay.

## Lo que todavía no está implementado

- Controlador de vuelo y montura Skyray en este módulo runtime.
- Integración del libro EÓNARIS, descubrimientos y evidencias.
- HUD de vida/nivel de especies.
- Spawn ecológico, IA, drops, domesticación y reproducción.
- Validación visual Blockbench y prueba real de juego.

El JAR compilado no equivale a validación in-game. No marcar especies como `in_game_verified` hasta completar las pruebas anteriores.
