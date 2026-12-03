# El Pulso de la Vida — especificación ecológica v1

Objetivo: que los mundos de AETHERIUM tengan ciclos y relaciones ecológicas reconocibles, en lugar de criaturas estáticas esperando al jugador. Integración con EÓNARIS, Paper 1.21.4 y cliente Fabric oficial.

## Principios

- El ecosistema existe por sí mismo: las criaturas descansan, se alimentan, se desplazan, cuidan a sus crías y reaccionan al entorno aunque ningún jugador las esté mirando.
- Las decisiones son legibles: clima, estación, flora, agua, alimento, refugio, presión de depredadores y eventos del mundo explican los cambios.
- No simular cada entidad en chunks descargados. Paper conserva resúmenes ecológicos y actualiza entidades activas por región.
- La ecología no debe convertirse en una fábrica de mobs: límites de población, densidad por hábitat, presupuestos de IA y evaluación escalonada.
- EÓNARIS registra observaciones y evidencias, no revela automáticamente coordenadas de nidos, refugios ni especies extraordinarias.

## Ciclo ecológico

1. **Entorno:** Paper calcula una muestra regional de clima, hora, estación, humedad, temperatura, floración, recursos y estado del hábitat.
2. **Necesidades:** cada especie evalúa necesidades relevantes: alimento, agua, descanso, seguridad, reproducción y cuidado familiar.
3. **Decisión:** una máquina de estados selecciona una rutina: alimentarse, descansar, migrar, buscar refugio, seguir rastros, proteger crías, cortejar o huir.
4. **Movimiento:** las entidades activas ejecutan rutas por puntos de interés y navegación acotada. Se evita recalcular rutas en cada tick.
5. **Memoria regional:** al descargar una región se guarda un resumen compacto de población, familias, migración y eventos pendientes.
6. **Reactivación:** al cargarla, el servidor avanza el resumen con límites y reglas deterministas; no genera una simulación masiva ni teletransporta fauna de forma visible.

## Comportamientos de referencia

| Suceso | Respuesta ecológica | Evidencia para EÓNARIS |
|---|---|---|
| Se aproxima una tormenta | Familias de ciervos buscan terreno protegido y pueden adelantar su migración | Huellas agrupadas, dirección, refugio utilizado |
| Una planta entra en floración | Polillas compatibles aparecen o aumentan su actividad en esa zona y horario | Polen, alas, diario de sonidos y floración |
| Una cría pierde contacto | Emite llamadas, busca rastros familiares y evita zonas peligrosas; la madre responde si está dentro de alcance ecológico | Llamadas, huellas pequeñas, reencuentro |
| Un depredador detecta rastros | Sigue rastros recientes según viento, lluvia, antigüedad y especie; abandona si la pista se enfría | Rastro degradado, marcas de acecho |
| Condiciones extraordinarias coinciden | Una especie rara puede visitar o manifestarse con ventana limitada y pistas previas | Fenómenos ambientales, señales y avistamiento |
| Escasea el alimento | La población cambia rutas o reduce actividad local; no desaparece de golpe | Cambios de dieta y rutas |
| Se restaura un hábitat | La flora y fauna asociadas regresan gradualmente si se mantienen las condiciones | Registro de restauración y recolonización |

## Apariciones extraordinarias

Cada especie extraordinaria define requisitos verificables, por ejemplo:
- ventana horaria o fase del ciclo del mundo;
- clima y combinación de condiciones ambientales;
- bioma o región elegible;
- presencia de flora, recursos o fenómenos concretos;
- presión ecológica y población compatibles;
- periodo de descanso para evitar farmeo.

Las pistas deben anticipar el fenómeno: cambios de viento, polen luminoso, llamadas lejanas, huellas anómalas o alteraciones del cielo. No usar probabilidad aleatoria sin explicación. El sistema selecciona una región elegible y respeta límites globales y regionales.

## Arquitectura y rendimiento

- **Paper autoritativo:** población, reproducción, parentesco, necesidades, IA, migración, spawn, condiciones y persistencia.
- **Fabric visual:** modelos, animaciones, sonidos posicionales, señales ambientales y visualización del estado; nunca decide spawns ni recompensas.
- **EÓNARIS:** diario de eventos ecológicos, calendario de migraciones, rastros, relaciones entre especies y expediciones.
- Evaluar necesidades por intervalos y eventos; escalonar regiones para evitar picos.
- Usar presupuestos de navegación por región, caché de puntos de interés y límites de entidades.
- En chunks descargados guardar resúmenes, no entidades simuladas ni pathfinding.
- Los eventos deben ser idempotentes y persistirse con identificadores para impedir duplicados tras reinicios.
- Configurar densidad, radios, intervalos, especies habilitadas y coste de IA por mundo.

## Datos mínimos por especie

- necesidades y prioridades;
- biomas y puntos de interés;
- clima y ventanas horarias preferidas;
- rutinas y transiciones de estado;
- relaciones familiares y respuesta parental;
- señales, sonidos y rastros;
- condiciones de migración;
- depredadores, presas y respuestas de huida;
- requisitos de aparición extraordinaria, si corresponde;
- límites de población y coste de IA.

## Integración con EÓNARIS

El códice puede registrar:
- primera observación de una conducta;
- migraciones y cambios de ruta;
- relación depredador-presa confirmada;
- floración asociada a polinizadores;
- llamadas familiares y reencuentros;
- cambios del hábitat y restauración;
- fenómenos previos a una aparición extraordinaria.

Las observaciones privadas permanecen privadas. Las expediciones comunitarias solo publican los resultados que el jugador o el evento autoricen.

## Memorias heredadas: hallazgo único por linaje

Algunos recuerdos ancestrales son un legado irrepetible:
- Cada memoria compartida tiene un `memory_id` y un `lineage_id` estables.
- Paper mantiene un registro global del servidor y realiza una reclamación atómica: una memoria concreta solo puede recuperarse una vez por linaje en todo el servidor.
- El primer jugador que completa la resonancia queda registrado como descubridor original. Reinicios, duplicados de objetos o reconexiones no permiten reclamarla otra vez.
- La memoria global queda descubierta, pero no se fuerza el desbloqueo del progreso personal de todos. Los demás pueden encontrar rastros, conocer el relato público o investigar otras memorias del linaje.
- El descubridor conserva su relato, evidencias y página personal. Puede elegir **Publicar una copia en la Biblioteca de Linajes**; publicar es opcional y no transfiere ni borra su progreso.
- La biblioteca guarda una copia curada: título, relato escrito o seleccionado por el jugador, linaje, memoria descubierta, fecha del servidor y crédito del descubridor según sus opciones de privacidad. No publica coordenadas sensibles, notas privadas ni datos no autorizados.
- La biblioteca registra revisiones y procedencia; no permite que otro jugador sobrescriba el relato original. Puede aceptar comentarios o testimonios separados, sujetos a moderación.
- Si nadie publica, la memoria sigue siendo un hallazgo global registrado, pero el relato personal no se hace público.
- Debe existir política de moderación, límite de longitud, escape de texto y controles contra spam.

### Datos persistentes sugeridos

- `lineage_memory_claims(memory_id, lineage_id, discoverer_uuid, claimed_at, world_id, evidence_hash)` con restricción única `(memory_id, lineage_id)`.
- `personal_memory_records(player_uuid, memory_id, fragments, private_notes, discovered_at)`.
- `public_lineage_library(entry_id, memory_id, lineage_id, author_uuid, display_name, story, published_at, revision)`.
- La reclamación global y el registro personal se ejecutan en una transacción. La publicación comunitaria es una acción separada y explícita.

## Pruebas de aceptación

1. Una familia cambia de refugio antes de una tormenta y deja rastros coherentes.
2. Polillas aparecen en la ventana de floración correcta y no en cualquier planta.
3. Una cría busca a su madre y puede reunirse sin quedar atrapada en un bucle.
4. Un depredador sigue un rastro y lo pierde cuando lluvia/antigüedad lo invalidan.
5. Una aparición extraordinaria exige y comunica sus condiciones.
6. La población no se duplica tras descargar/cargar chunks ni reiniciar.
7. La memoria de un linaje solo se reclama una vez incluso con dos jugadores intentando activarla simultáneamente.
8. El jugador descubridor conserva su página privada aunque publique una copia.
9. Otros jugadores pueden leer la copia pública sin recibir automáticamente el progreso personal del descubridor.
10. La carga se mantiene dentro del presupuesto acordado para 20–30 jugadores.

## Estado

Especificación de diseño e integración. No implica que la IA ecológica, spawns, modelos, animaciones, sonidos o interfaz estén implementados o probados en Minecraft.
