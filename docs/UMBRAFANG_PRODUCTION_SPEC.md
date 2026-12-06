# Umbrafang, Lobo de Eclipse — ficha de producción

## Identidad
- ID estable: `aetherium:umbrafang`
- Nivel de catálogo: 22
- Mundo de origen: Nhal’Zur — Dominio Abisal
- Rol: montura terrestre nocturna.
- Salud de diseño: 210 (objetivo de balance, no runtime implementado).
- Afinidad: neutral; territorial, desconfiado y protector de su manada.

## Silueta y lenguaje visual
Umbrafang es un lobo de montura alto y musculoso, con pecho ancho, patas largas, hocico angular, orejas erguidas, melena en placas de sombra y cola articulada en tres segmentos. Lleva un sigilo lunar en el pecho y pequeñas espinas dorsales. Su paleta combina carbón azulado, violeta eclipse, plata fría y marcas de ceniza. Los ojos carmesí son pequeños y expresivos, con brillo pixelado; no deben convertirse en luces planas que oculten la expresión.

La representación Fabric en desarrollo utiliza estilo anime 3D dentro de Minecraft: geometría cúbica/facetada, planos de sombra, atlas pixel-art nítido y materiales diferenciados. El cliente es opcional y no controla atributos ni gameplay.

## Ecología y comportamiento propuestos
- Hábitat: bosques de coníferas oscuras, riscos y claros de Nhal’Zur.
- Actividad: crepuscular/nocturna; descansa en refugios rocosos durante el día.
- Conducta social: parejas o pequeños grupos; los adultos protegen a los juveniles y se comunican mediante aullidos cortos.
- Alimentación: carne de caza y frutos umbríos; no debe atacar ganado de jugadores dentro de zonas protegidas.
- Reacción: observa primero, retrocede ante ruido fuerte y defiende su territorio si se amenaza a un miembro de la manada.
- Aparición: límites por región y bioma, chequeos escalonados y sin búsquedas globales por tick.

## Vínculo y montura — diseño pendiente
1. El jugador debe observar a Umbrafang durante la noche y encontrar rastros de la manada.
2. Ofrécele una baya de eclipse; la primera interacción no garantiza domesticación.
3. Completa una prueba de confianza siguiendo su recorrido sin golpearlo ni invadir el refugio.
4. El servidor valida progreso, dueño UUID y persistencia; desconexión y cambio de dimensión no reinician ni duplican el vínculo.

Atributos de diseño:
- Salud objetivo: 210.
- Velocidad terrestre alta en terreno natural; menor en piedra lisa, nieve profunda o zonas iluminadas por santuarios solares.
- Resistencia propia para sprint y salto; recuperación al descansar en sombra.
- Habilidad futura: **Paso Umbrío**, un impulso terrestre breve con estela de partículas. Coste, cooldown, colisión y activación deben ser autoritativos en Paper. Fabric solo anima y dibuja el efecto.

No implementar vuelo, teletransporte, daño extra ni inmunidades hasta balancearlo. La montura debe funcionar con cliente vanilla mediante fallback.

## Estado coordinado
- Bestiario: ficha de producción y lore; Paper runtime aún no implementado.
- Mod Texturas 3D: blockout de 27 huesos y 30 cubos, seis clips (idle, walk, gallop, look, howl, pounce), atlas procedural 128×128 en preparación de empaquetado.
- Renderer Fabric: registrado sobre `WolfEntity`, activado solo para UUIDs con identidad Paper `aetherium:umbrafang`; lobos vanilla conservan su renderer vanilla. Paper todavía no envía esa identidad.
- EÓNARIS: campos de evidencias previstos (huellas nocturnas, aullido, refugio, alimentación y vínculo), no conectados a runtime.
- Estado de producción: `texturing`; no equivale a entidad jugable ni a validación en Minecraft.

## Pruebas obligatorias
- Revisar en Blockbench frontal, perfil, espalda, tres cuartos, pivotes, UV y silueta.
- Probar clips y evitar intersecciones de patas, mandíbula, melena y cola.
- Implementar Paper con persistencia UUID, límites ecológicos y validación de vínculo.
- Registrar renderer con compuerta por species_id y fallback vanilla.
- Probar servidor Paper 1.21.4 con cliente Fabric y vanilla simultáneos, chunk unload, reinicio, muerte y reconexión.
- No marcar `in_game_verified` hasta completar estas pruebas.
