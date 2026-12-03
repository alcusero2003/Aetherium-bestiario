# EÓNARIS + Bestiario: contrato de integración Paper/Fabric

Objetivo: Minecraft Java 1.21.4, Java 21, Paper y cliente Fabric oficial.

## Estado honesto

Este repositorio aún no contiene un proyecto Gradle compilable de plugin Paper ni de mod Fabric. Este contrato prepara la integración, pero no declara entidades, HUD, libro ni animaciones como funcionales.

## Autoridad

- Paper: registro, UUID, atributos, nivel, vida, IA, daño, spawn, población, domesticación, familias, investigación y persistencia.
- Fabric: modelos propios, renderers, animaciones, sonidos posicionales, nameplate, HUD y lector ilustrado EÓNARIS.
- Resource pack: texturas y sonidos versionados.
- Ningún desbloqueo, daño, spawn o recompensa se acepta por una afirmación del cliente.

## Mensajes de protocolo v1

| Mensaje | Dirección | Función |
|---|---|---|
| aetherium:codex_open | C2S | Solicitar abrir EÓNARIS |
| aetherium:codex_snapshot | S2C | Snapshot paginado del progreso |
| aetherium:codex_page_request | C2S | Solicitar una ficha |
| aetherium:codex_page | S2C | Enviar ficha y etapa de estudio |
| aetherium:codex_evidence | S2C | Notificar evidencia validada |
| aetherium:entity_state | S2C | Estado visual compacto de entidad |
| aetherium:entity_interaction | C2S | Solicitar acción contextual |
| aetherium:mount_state | S2C | Vínculo y stamina |
| aetherium:journal_note_save | C2S | Guardar nota privada |

Todos los mensajes incluyen protocol_version=1; las solicitudes llevan request_id. El servidor valida jugador, entidad, distancia, permisos, tamaño y frecuencia.

## Sincronización y pantalla

1. Al abrir el libro, Fabric solicita un snapshot; Paper devuelve progreso y cursor, no todo el catálogo.
2. Las páginas se solicitan bajo demanda y se cachean por species_id + revision.
3. Los descubrimientos envían deltas; reconexión o cambio de dimensión no duplica evidencias.
4. HUD sincroniza solo cambios significativos; nunca envía vida cada tick.
5. La barra interpola en cliente, pero la vida real siempre pertenece a Paper.
6. La pantalla dedicada incluye pestañas, índice, anterior/siguiente, búsqueda local y filtros.
7. Páginas bloqueadas muestran pistas vagas, nunca coordenadas de especies raras.
8. Accesibilidad: reducir animaciones, silenciar libro, escala UI y alto contraste.

## Nameplate

- Mostrar nombre, nivel, vida y distintivo élite/jefe según proceda.
- Ocultar fuera de rango, tras obstáculos o sin línea de visión.
- Fauna pequeña: placa compacta solo al apuntar o estar cerca.
- Crías: indicador familiar discreto, no una barra agresiva.
- Reutilizar buffers y modelos; no crear objetos por frame.

## Implementación por etapas

1. Core Paper del protocolo y persistencia por UUID.
2. Pantalla Fabric EÓNARIS conectada a snapshot y deltas reales.
3. Nameplate/HUD compartido.
4. Piloto completo: Zorrito Susurrante de Jade, con modelo, animación, sonido, IA, spawn y ficha.
5. Validación dentro de Paper + Fabric 1.21.4.
6. Replicar rigs adecuados y completar las colecciones.

## Aceptación

No declarar una especie lista por existir en JSON o pasar CI. Exigir builds Paper/Fabric, spawn, IA estable, modelo no recoloreado, animaciones, sonidos, sincronización de nivel/vida, persistencia tras reinicio y prueba de carga para 20–30 jugadores.