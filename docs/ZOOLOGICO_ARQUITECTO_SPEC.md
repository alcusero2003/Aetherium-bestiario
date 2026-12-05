# Zoológico del Arquitecto — especificación funcional

## Propósito
El menú **Zoológico** dentro de `/arquitecto` será el catálogo central de todas las especies AETHERIUM. Su objetivo es permitir localizar cada entidad, consultar su estado de producción y solicitar un huevo administrativo de prueba para invocarla en un entorno controlado.

La fuente de datos es `data/zoologico-catalog-v1.json`, sincronizada con `data/production-registry-v1.json`. El catálogo inicial incluye las 40 especies registradas; no crea entidades runtime que todavía estén en diseño.

## Navegación del menú
- Zoológico
  - Terrestres
  - Aéreas
  - Acuáticas
  - Espaciales / cósmicas
  - Anfibias
  - Subterráneas
  - Sin clasificar (reserva para especies futuras)

Cada categoría muestra tarjetas o filas con nombre, ID estable, nivel, mundo de origen, tipo (montura, criatura, hostil, juvenil), estado Paper, estado visual y disponibilidad de prueba. La clasificación de hábitat no sustituye el tipo: una montura puede ser aérea, terrestre o acuática.

## Acciones por entidad
- **Ver ficha:** muestra identidad, comportamiento esperado, mundo, requisitos y estado de implementación.
- **Obtener huevo de prueba:** entrega el objeto administrativo `aetherium:zoologico_test_egg` con metadatos `species_id`, `catalog_version` y `test_only=true`. Está disponible para todas las especies registradas; el clic no invoca mientras `spawn_enabled=false`.
- **Invocar / retirar prueba:** acción administrativa para crear y limpiar la instancia de prueba.
- **Actualizar catálogo:** recarga la fuente de datos sin reiniciar el servidor.

El huevo no es un huevo vanilla ni un huevo de cría. Es una herramienta de invocación de pruebas, ligada a una especie concreta. El clic derecho solicita al servidor la invocación por ID; el cliente nunca decide qué entidad aparece.

## Seguridad y aislamiento
- Permiso: `aetherium.architect.zoologico`.
- Todas las acciones se validan en Paper; Fabric solo mejora la interfaz.
- No comerciable, no vendible y sin drop para jugadores.
- Respeta WorldGuard, límites de mundo, permisos y reglas de spawn.
- Las instancias de prueba no generan propiedad/tame, reproducción, botín, progreso, contratos ni datos permanentes.
- Debe existir una acción para retirar las entidades de prueba y un límite configurable por Arquitecto.
- No habilitar el huevo de una especie hasta que exista un adaptador Paper real y una política de limpieza segura.

## Estado inicial
El catálogo contiene 40 entradas distribuidas por hábitat. El Arquitecto puede obtener un huevo administrativo para cada entrada; el huevo identifica la especie y queda protegido contra drops, colocación y traslado a contenedores. Su invocación permanece deshabilitada (`spawn_enabled=false`) hasta que exista un adaptador Paper temporal y una política de limpieza segura. Así se puede preparar y clasificar cada huevo sin fingir que una entidad de diseño ya existe en runtime.

## Integración pendiente
El repositorio de Control Center no está disponible en la conexión GitHub actual, por lo que esta entrega añade el contrato de datos y la especificación del Zoológico al Bestiario. Para que aparezca y funcione dentro del menú `/arquitecto`, el módulo de Control GUI debe leer este catálogo, renderizar sus categorías y conectar las acciones de huevo a un endpoint Paper autorizado.
