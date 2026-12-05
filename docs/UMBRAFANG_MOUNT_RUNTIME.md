# Umbrafang — runtime de montura Paper

## Autoridad y compatibilidad
- Paper 1.21.4 es la autoridad para propietario, montaje, dirección, velocidad, salto, resistencia, enfriamientos y estados.
- Fabric solo recibe identidad, conducta y eventos de audio para representar el modelo, las animaciones y el sonido.
- Los clientes sin Fabric siguen viendo un lobo vanilla funcional; los lobos que no tengan la identidad PDC `aetherium:umbrafang` no son reemplazados.

## Controles del piloto
- Clic derecho: el propietario monta a Umbrafang.
- WASD: dirección relativa al yaw del jinete.
- Sprint: galope rápido con consumo de resistencia; el action bar muestra la energía restante.
- La resistencia se regenera al no esprintar y se guarda en PDC para sobrevivir reinicios.
- Espacio: salto/pounce con impulso hacia delante, coste de resistencia y enfriamiento.
- Shift: desmontar.
- F (intercambiar manos): aullido del Eclipse, solo mientras el propietario está montado; anima y reproduce audio posicional para los clientes que siguen a Umbrafang.

## Parámetros iniciales
| Parámetro | Valor |
|---|---:|
| Resistencia máxima | 100 |
| Velocidad caminando | 0.38 |
| Velocidad de galope | 0.56 |
| Velocidad hacia atrás | 0.22 |
| Coste de salto | 18 |
| Velocidad vertical del salto | 0.68 |
| Recuperación por tick sin sprint | 0.42 |
| Consumo por tick de sprint | 0.72 |
| Enfriamiento de salto | 14 ticks |
| Duración de aullido | 24 ticks |
| Enfriamiento de aullido | 100 ticks |

Los valores son el primer balance de implementación y deben ajustarse después de probarlos en servidor real.

## Sincronización visual y sonora
- Estados de animación: `idle`, `walk`, `gallop`, `pounce`, `howl`.
- Audio: `umbrafang.howl`, enviado únicamente a los jugadores que están siguiendo a la entidad.
- El cliente valida la especie antes de reproducir el cue; el evento de Umbrafang no puede activar el sonido del Zorrito.

## Pendiente de validación
- Prueba manual en Paper 1.21.4 con Fabric 1.21.4: montar, girar, sprint, saltar, desmontar y aullar.
- Comprobar el comportamiento al cruzar chunks, dimensiones, desconectar y reconectar.
- Ampliar la IA de Umbrafang más allá del seguimiento/defensa vanilla y equilibrar la resistencia tras pruebas de juego.
- Revisar audio espacial y mezcla dentro del juego.
