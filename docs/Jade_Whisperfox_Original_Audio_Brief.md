# Encargo de audio original — Zorrito Susurrante de Jade

## Firma acústica
Identidad de Shenzhōu: madera hueca, aire entre hojas de bambú y una resonancia de jade muy breve. Debe ser delicado, orgánico y reconocible; nunca un zorro vanilla con pitch alterado.

## Capas requeridas
- `jade_fox_idle_01.ogg`, `jade_fox_idle_02.ogg`: respiración y pequeños sonidos de curiosidad.
- `jade_fox_sniff.ogg`: inhalación doble suave, cercana.
- `jade_fox_call_distant.ogg`: llamada de tres notas, dos notas de madera y una cola cristalina.
- `jade_fox_forage.ogg`: hojas rozándose, semilla que cae y toque de jade.
- `jade_fox_alert.ogg`: chasquido corto de orejas/placas, no rugido.
- `jade_fox_sleep.ogg`: exhalación baja; no loop audible constante.

## Mezcla y reproducción
- Audio posicional, volumen bajo y atenuación por distancia.
- Variantes aleatorias para idle; cooldowns por entidad y por jugador.
- Nunca reproducir idle en cada actualización de IA.
- Evitar superponer llamadas de más de dos individuos cercanos.
- Permitir reducción de sonidos ambientales desde ajustes del mod.
- Mantener un margen dinámico para no competir con música o avisos del juego.

## Assets y licencia
Todos los OGG deben ser grabados o sintetizados específicamente para AETHERIUM. Guardar fuente/proyecto, autoría, fecha y licencia en `assets/audio/credits.yml`. No tomar samples de juegos, películas, música comercial o vídeos sin licencia explícita.

## Estado
Especificación lista para producción; archivos OGG originales pendientes. El prototipo Paper actual aún usa un sonido vanilla temporal para la conducta de forrajeo, claramente marcado como placeholder.
