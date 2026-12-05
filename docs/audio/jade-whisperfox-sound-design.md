# Firma sonora — Zorrito Susurrante de Jade

Estado: especificación de producción. Los OGG originales todavía no están incluidos; los sonidos vanilla actuales son temporales y no deben presentarse como audio final.

## Identidad acústica

La criatura debe sonar pequeña, curiosa y sobrenatural, sin convertirse en un zorro realista genérico ni en una mascota caricaturesca. La firma combina respiración cercana, fricción suave de hojas de bambú y un timbre cristalino de jade muy discreto.

## Eventos y archivos previstos

| ID de evento | Archivo OGG previsto | Disparador | Intención |
| --- | --- | --- | --- |
| `jade_whisperfox.breath` | `jade_whisperfox_breath.ogg` | Reposo/idle, variación aleatoria con cooldown | Respiración tenue y cálida, casi imperceptible |
| `jade_whisperfox.sniff` | `jade_whisperfox_sniff.ogg` | Investigación/olfateo de bambú | Dos inhalaciones cortas y una exhalación |
| `jade_whisperfox.call` | `jade_whisperfox_call.ogg` | Llamada ambiental rara, solo sin amenaza cercana | Llamada distante, aireada, con cola de jade |
| `jade_whisperfox.forage` | `jade_whisperfox_forage.ogg` | Recolección de semilla | Hojas rozando y pequeño tintineo orgánico |
| `jade_whisperfox.alert` | `jade_whisperfox_alert.ogg` | Detecta peligro y huye | Chasquido breve, seco, no agresivo |

## Requisitos de entrega

- Formato OGG Vorbis, mono para sonidos posicionales.
- 44.1 kHz; normalización perceptual consistente entre eventos.
- Sin clipping; evitar graves excesivos y colas largas que se solapen.
- Mantener los sonidos cortos salvo la llamada distante.
- No reutilizar audio de Minecraft, películas, juegos ni bibliotecas sin licencia.
- Incluir fuente/procedencia y licencia de cada grabación o síntesis original.
- Entregar cinco archivos reales; no crear archivos vacíos ni placeholders con extensión OGG.

## Integración técnica

- Registrar los eventos en el namespace `aetherium_bestiary`.
- Mantener los sonidos posicionales en el cliente Fabric, vinculados a la entidad y con atenuación por distancia.
- El servidor Paper decide cuándo ocurre cada evento; el cliente solo reproduce el evento recibido para el UUID de esa criatura.
- Aplicar cooldowns por entidad y limitar la llamada distante para evitar spam en zonas con varios zorritos.
- Mantener temporalmente los cues vanilla actuales hasta que todos los OGG estén presentes y validados.

## Criterios de aceptación

1. Los cinco archivos existen y pueden decodificarse.
2. Cada evento se escucha una sola vez por disparador y respeta su cooldown.
3. En multijugador, cada jugador cercano oye el sonido posicional una sola vez.
4. Los jugadores lejanos no reciben llamadas ni sonidos fuera del radio configurado.
5. No hay sonidos originales falsos, silencios inesperados ni referencias a recursos inexistentes.
