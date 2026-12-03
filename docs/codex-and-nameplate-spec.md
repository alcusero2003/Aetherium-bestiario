# Especificación funcional — Placa de criatura y Códice

## Placa sobre cada criatura

Formato base (orientativo):

```text
        [NOMBRE DE LA CRIATURA]
                 NIV. 24
        ████████████░░░░  172/220
```

### Reglas de presentación
- La placa es un billboard 3D anclado al punto superior del hitbox, no un texto fijo en pantalla.
- El nombre aparece siempre que la entidad sea visible y esté dentro del rango de presentación.
- El nivel aparece debajo del nombre, con tipografía compacta.
- La barra refleja la vida real del servidor y cambia suavemente solo como interpolación visual; el valor autoritativo no se modifica en cliente.
- La barra indica vida actual/máxima al apuntar o al recibir/causar daño; fuera de combate puede ocultar el número para reducir ruido.
- La placa se oculta detrás de paredes, cuando la entidad está fuera del rango, o si la opción de accesibilidad del jugador la desactiva.
- Criaturas élite muestran un emblema pequeño; jefes usan además barra de jefe opcional en la parte superior de la pantalla, sin sustituir la placa sobre su cuerpo.
- Monturas aliadas conservan nombre y nivel, pero muestran vínculo/energía de montura en lugar de una barra roja hostil.
- Colores y símbolos no serán el único indicador: nombre, nivel y vida deben seguir siendo legibles con daltonismo y en distintas condiciones de brillo.

### Datos enviados por el servidor
`entity_uuid`, `species_id`, `display_name_key`, `level`, `health_current`, `health_max`, `faction_state`, `elite_or_boss`, `mount_owner_uuid`.
No enviar actualizaciones redundantes por tick. Sincronizar cambios relevantes y limitar actualizaciones a una frecuencia configurable.

## EÓNARIS — El Atlas de las Almas y los Mundos Perdidos

### Identidad y persistencia
- ID de objeto: `aetherium:codex_eonaris`.
- Progreso por UUID de jugador guardado en servidor.
- El libro es un visor de datos; nunca es la autoridad de descubrimiento.
- Copiar o intercambiar el libro no copia el progreso de otro jugador.
- Si se pierde el objeto, el jugador puede recuperar su códice personal desde un archivista/estación autorizada.

### Estados de conocimiento
1. **Rumor** — el jugador ha encontrado una pista, pero no conoce la especie.
2. **Avistada** — vio la especie; se revela nombre, silueta, nivel aproximado y mundo.
3. **Estudiada** — investigó una muestra o usó herramienta; se revela hábitat, comportamiento y pistas de debilidad.
4. **Abatida** — derrotó al ejemplar; se añade el registro de victoria, materiales y fecha.
5. **Vinculada** — consiguió establecer vínculo con una montura.

Un jugador puede estudiar sin matar. La ficha no debe bloquear el lore básico detrás de una muerte.

### Diseño de ficha
- Encabezado con ilustración/silueta, nombre, nivel y categoría.
- Mundo de origen con emblema y breve descripción geográfica.
- Lore dividido en fragmentos; los fragmentos se desbloquean por exploración, libros, ruinas y eventos.
- Hábitat, horarios y condiciones de aparición solo al estudiarla.
- Comportamiento y habilidades observadas.
- Historial personal: primer avistamiento, veces encontrada, derrotas, muestras, vínculo.
- Botín conocido: solo materiales que el jugador haya visto obtener o investigado.
- No mostrar coordenadas exactas ni información que revele criaturas aún no descubiertas.

### Pestañas
- Monturas
- Hostiles
- Neutrales (preparada para futuras especies)
- Mundos
- Descubrimientos
- Leyendas

### Ejemplo de entrada desbloqueada
**Acechante del Velo · NIV. 24**
- Estado: Estudiada
- Mundo: Nhal’Zur — Dominio Abisal
- Hábitat: bosques oscuros y grietas sin luz
- Registro: «Huellas que empiezan y terminan en mitad del camino».
- Observación: «La luz intensa revela su silueta antes del salto».
- Lore: «En Nhal’Zur cazaban a quienes cruzaban fronteras prohibidas. No tienen rostro fijo: adoptan la silueta de aquello que la presa teme encontrar al volver la mirada».

## Eventos que escriben en el códice
- Primera observación válida.
- Uso de herramienta de estudio.
- Obtención de muestra o rastro.
- Derrota confirmada por el servidor.
- Domesticación/vínculo confirmado.
- Hallazgo de diario, mural o ruina que revele fragmento de lore.

Cada evento debe ser idempotente: reconectar, duplicar paquetes o volver a cargar una región no debe conceder descubrimientos repetidos ni duplicar recompensas.
