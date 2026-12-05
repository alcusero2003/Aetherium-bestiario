# AETHERIUM — Identidad visual, animación y sonido por especie

Este documento convierte las 20 especies base de `data/species-v1.json` en encargos artísticos individuales. No se permite resolver una especie como simple recolor de otra.

## Reglas comunes
- Silueta distinta en vista frontal, lateral y contraluz.
- Cada criatura necesita al menos tres materiales visualmente distinguibles.
- Las texturas deben tener lectura a distancia y detalle cercano; no ruido aleatorio.
- Cada rig se diseña desde su anatomía y locomoción. No compartir un rig entre familias incompatibles.
- Animaciones con anticipación, peso, recuperación y microgestos.
- Audio posicional con firma tímbrica por especie; evitar reutilizar el mismo rugido para toda la colección.
- Los sonidos deben ser grabaciones/síntesis originales encargadas para AETHERIUM, no copias de audio comercial ni simples cambios de pitch de sonidos vanilla.
- Paper conserva la autoridad de comportamiento y progresión; Fabric reproduce modelos, animaciones y audio sincronizados.

## Perfiles individuales
### Zorrito Susurrante de Jade (`aetherium:jade_whisperfox`)

- **Silueta:** zorro pequeño de pecho bajo, orejas-hoja altas y dos colas finas articuladas.
- **Materiales:** pelaje jade mate, vientre marfil cálido, placas de jade pulido, nervaduras de oro viejo.
- **Paleta:** jade profundo, verde bambú, menta, marfil, oro tenue.
- **Animaciones propias:** respiración y orejas que escuchan; olfateo con hocico bajo; recolección de semillas; salto entre raíces; sueño enroscado con colas como abanico.
- **Firma sonora:** tres notas de madera hueca y cristal suave; capas: pasos acolchados sobre hojas; olfateo corto; llamada doble distante; campanilla de jade al descubrir una reliquia.
- **Conducta característica:** Busca bambú, recoge semillas tras una pausa de olfateo, evita multitudes y se acerca a claros tranquilos..

### Solaryn, Corcel del Alba (`aetherium:solaryn`)

- **Silueta:** equino esbelto de cuello alto, crin en placas de luz y pezuñas finas.
- **Materiales:** pelaje marfil, crin solar en capas, oro cepillado.
- **Paleta:** marfil, ámbar, oro pálido, ocre.
- **Animaciones propias:** crin que despierta al amanecer; trote elástico; relincho con elevación del pecho; reposo apoyado en una pata.
- **Firma sonora:** cuerno de madera cálido y campanas altas; capas: relincho armónico; pezuñas resonantes; crin crepitante suave.
- **Conducta característica:** Guía pequeñas manadas al amanecer y dispersa semillas luminosas en praderas..

### Kirin de Jade (`aetherium:kirin_jade`)

- **Silueta:** cérvido equino con cuello serpentino, cuerno ramificado y melena de hojas.
- **Materiales:** escamas de jade, cerámica verde, oro imperial.
- **Paleta:** jade oscuro, esmeralda, celadón, oro, marfil.
- **Animaciones propias:** cuerno vibra ante reliquias; paso ceremonial; sacudida de melena; inclinación ante santuario restaurado.
- **Firma sonora:** campana ritual y flauta de bambú; capas: pasos huecos de madera; resonancia cristalina del cuerno; exhalación grave.
- **Conducta característica:** Patrulla jardines, evita santuarios profanados y reacciona a restauración ecológica..

### Umbrafang, Lobo de Eclipse (`aetherium:umbrafang`)

- **Silueta:** lobo alto y anguloso, hombros elevados y cola de humo segmentada.
- **Materiales:** pelaje carbón, placas de obsidiana, humo umbrío.
- **Paleta:** carbón, índigo, violeta apagado, plata fría.
- **Animaciones propias:** aullido doble separado por silencio; acecho con hombros bajos; giro de cabeza antes de desaparecer tras sombra.
- **Firma sonora:** dos aullidos graves con cola espectral; capas: uñas sobre pizarra; respiración de pecho; eco nocturno distante.
- **Conducta característica:** Sigue rastros al anochecer y recuerda rutas compartidas con aliados..

### Skyray, Mantarraya Celeste (`aetherium:skyray`)

- **Silueta:** disco volador ancho con cola larga y aletas como velas.
- **Materiales:** membrana azul, bordes nacarados, marcas de corriente.
- **Paleta:** azul cielo, turquesa, perla, plata.
- **Animaciones propias:** aleteo ondulante; planeo con giro espiral; aleteo corto al tomar corriente; descanso suspendido.
- **Firma sonora:** silbido de viento y cuenco de cristal; capas: membrana vibrante; llamada aérea lejana; corriente ascendente.
- **Conducta característica:** Migra en grupos siguiendo viento y lluvia, transporta semillas entre islas..

### Dracónido Ónice (`aetherium:drakeling_onyx`)

- **Silueta:** dragón juvenil compacto, alas membranosas y cola pesada equilibradora.
- **Materiales:** escama de obsidiana, membrana volcánica, grietas térmicas.
- **Paleta:** negro ónice, basalto, rojo brasa, cobre.
- **Animaciones propias:** vapor oscuro antes de planear; aleteo de prueba; golpe de cola; acurrucarse junto a roca caliente.
- **Firma sonora:** resonancia de horno con chasquido de piedra; capas: resoplido de vapor; aleteo grave; rugido juvenil rasposo.
- **Conducta característica:** Comparte refugios juveniles, busca respiraderos templados y evita volcanes activos..

### Mossback, Coloso Musgoso (`aetherium:mossback`)

- **Silueta:** tortuga cuadrúpeda masiva con lomo-jardín y patas columnares.
- **Materiales:** corteza, musgo húmedo, piedra cubierta de líquenes, flores.
- **Paleta:** musgo, oliva, tierra, gris granito, flor estacional.
- **Animaciones propias:** respiración lenta del caparazón; sacudida de lluvia que libera esporas; pasos pesados; pequeñas flores abren.
- **Firma sonora:** madera grave, hojas y gotas; capas: paso amortiguado; crujido de raíces; zumbido de insectos refugiados.
- **Conducta característica:** Transporta semillas, crea microhábitats y se detiene para que aniden criaturas pequeñas..

### Ciervo Espejo (`aetherium:mirrordeer`)

- **Silueta:** ciervo fino de patas largas y astas facetadas como vidrio.
- **Materiales:** pelaje plateado, astas espejo, nácar.
- **Paleta:** plata, azul lunar, blanco perla, violeta tenue.
- **Animaciones propias:** reflejo cambia por un instante; orejas giran hacia ruidos; salto lateral silencioso; grupo bebe en lago quieto.
- **Firma sonora:** cristal frotado y gotas; capas: pasos casi inaudibles; resoplido tenue; resonancia de astas.
- **Conducta característica:** Evita multitudes y ruidos; dispersa semillas nocturnas cerca de lagos..

### Astado del Trueno (`aetherium:thunderstag`)

- **Silueta:** ciervo robusto con astas ramificadas como pararrayos.
- **Materiales:** pelaje tormenta, astas minerales, chispas contenidas.
- **Paleta:** azul tormenta, gris pizarra, blanco eléctrico, cobre.
- **Animaciones propias:** astas se cargan antes de tormenta; golpe de pezuña; carrera en zigzag; sacudida que descarga estática.
- **Firma sonora:** trueno distante y crujido eléctrico; capas: pezuñas sobre roca; chisporroteo corto; bramido grave.
- **Conducta característica:** Se reúne en crestas antes de tormentas y evita zonas con árboles partidos..

### Hipocampo Abisal (`aetherium:abyssal_seahorse`)

- **Silueta:** caballito marino grande con placas segmentadas y cola prensil.
- **Materiales:** escama nacarada, coral oscuro, aletas translúcidas.
- **Paleta:** azul abisal, turquesa, magenta coral, perla.
- **Animaciones propias:** aleteo vertical; cola se enrolla al dormir; cambio de flotabilidad; danza de pareja.
- **Firma sonora:** burbujas afinadas y caracola; capas: clics acuáticos; llamada resonante bajo el agua; aleteo suave.
- **Conducta característica:** Vive en parejas, ancla su cola a coral y protege jardines de algas..

### Grifo de Bronce Astral (`aetherium:clockwork_griffin`)

- **Silueta:** cuerpo felino, pecho de ave y alas segmentadas de bronce.
- **Materiales:** plumas metálicas, bronce envejecido, cuero oscuro.
- **Paleta:** bronce, oro viejo, crema, azul astral.
- **Animaciones propias:** alas se despliegan por segmentos; picotazo de limpieza; giro de cabeza de ave; despegue pesado.
- **Firma sonora:** engranaje afinado y llamada de rapaz; capas: plumas metálicas; batida de ala; clics del mecanismo dorsal.
- **Conducta característica:** Repara su plumaje con fragmentos metálicos y vigila rutas elevadas..

### El Coro Hueco (`aetherium:the_hollow_choir`)

- **Silueta:** enjambre vertical de máscaras flotantes unidas por cintas espectrales.
- **Materiales:** cerámica rota, velo, humo frío.
- **Paleta:** marfil sucio, gris ceniza, azul espectral, negro.
- **Animaciones propias:** máscaras giran en canon; cintas se tensan antes de atacar; se dispersa y recompone.
- **Firma sonora:** coro susurrado sin palabras inteligibles; capas: respiraciones superpuestas; cerámica vibrando; eco invertido.
- **Conducta característica:** Se desplaza en formación y reacciona al ruido; el silencio rompe su coordinación..

### Acechante del Velo (`aetherium:veil_stalker`)

- **Silueta:** cuadrúpedo largo con patas delanteras demasiado altas y membrana dorsal.
- **Materiales:** piel mate, membrana de sombra, garras de vidrio.
- **Paleta:** gris humo, negro azulado, violeta frío.
- **Animaciones propias:** se aplana contra pared; paso entre sombras; cabeza rota escucha; salto breve.
- **Firma sonora:** fricción de tela y respiración filtrada; capas: uñas raspando piedra; inhalación hueca; desplazamiento susurrado.
- **Conducta característica:** Acecha desde cobertura y pierde interés si el jugador mantiene distancia y luz..

### Oráculo Hambriento (`aetherium:starved_oracle`)

- **Silueta:** figura encorvada con tórax abierto y corona de ojos flotantes.
- **Materiales:** hueso, tela ritual, cristal opaco.
- **Paleta:** hueso amarillento, ciruela, negro, oro gastado.
- **Animaciones propias:** ojos orbitan al detectar movimiento; se inclina para escuchar; temblor antes de profecía.
- **Firma sonora:** campanillas desafinadas y voz granular; capas: susurro invertido; crujido de articulaciones; pulso grave.
- **Conducta característica:** Sigue rastros de reliquias y anticipa movimientos solo tras observar al objetivo..

### Fauces de la Grieta (`aetherium:riftmaw`)

- **Silueta:** bestia baja con mandíbula desproporcionada y placas de roca flotantes.
- **Materiales:** basalto fracturado, tejido de grieta, cristal interdimensional.
- **Paleta:** basalto, rojo oscuro, cian de grieta, negro.
- **Animaciones propias:** mandíbula se abre en etapas; placas orbitan antes de embestir; repliegue tras fallo.
- **Firma sonora:** piedra quebrándose y subgrave; capas: chasquido de placas; rugido de vacío; impacto seco.
- **Conducta característica:** Se alimenta de minerales expuestos y embiste solo tras un aviso sísmico..

### Coloso de Ceniza (`aetherium:ashen_colossus`)

- **Silueta:** gigante de hombros volcánicos, brazos asimétricos y núcleo torácico.
- **Materiales:** escoria, basalto, grietas de magma.
- **Paleta:** gris ceniza, negro vidrio, naranja brasa, rojo magma.
- **Animaciones propias:** hombros cargan peso; puño anunciado; lluvia de brasas; núcleo expuesto por fases.
- **Firma sonora:** tambor de roca y horno; capas: pasos sísmicos; crujido de escoria; latido de núcleo.
- **Conducta característica:** Permanece dentro de la caldera y altera el terreno solo durante fases anunciadas..

### Matriarca Sin Luna (`aetherium:moonless_matron`)

- **Silueta:** entidad vegetal alta con corona de raíces y pétalos cerrados.
- **Materiales:** corteza negra, pétalo ceroso, espinas, savia oscura.
- **Paleta:** negro vegetal, ciruela, verde venenoso, plata lunar.
- **Animaciones propias:** flores giran hacia ella; raíces se retraen con agua; abraza el nido; abre corona para invocar.
- **Firma sonora:** semillas secas y tallos tensándose; capas: susurro de pétalos; raíz bajo tierra; pulso de nido.
- **Conducta característica:** Protege su nido, coordina crías y evita agua limpia..

### Espectro Coralino (`aetherium:coral_wraith`)

- **Silueta:** figura acuática irregular formada por ramas de coral y velo.
- **Materiales:** coral calcificado, perla velada, membrana acuosa.
- **Paleta:** coral pálido, azul profundo, turquesa espectral, perla.
- **Animaciones propias:** fragmentación coralina al girar; deslizamiento bajo agua; recomposición lenta.
- **Firma sonora:** burbujas, concha y roce de coral; capas: clic coralino; eco sumergido; oleaje amortiguado.
- **Conducta característica:** Patrulla arrecifes y se vuelve menos móvil en aguas poco profundas..

### Salmista de Hierro (`aetherium:iron_psalmist`)

- **Silueta:** guardián blindado con caja torácica mecánica y campana dorsal.
- **Materiales:** hierro ennegrecido, bronce remachado, cerámica sonora.
- **Paleta:** hierro, bronce, óxido, ámbar.
- **Animaciones propias:** compás dorsal antes de blindarse; martillo anunciado; mecanismo expuesto en recuperación.
- **Firma sonora:** campana industrial en compás irregular; capas: pasos metálicos; remaches tensándose; resonancia de caja torácica.
- **Conducta característica:** Patrulla en parejas y sincroniza ataques con campanas mecánicas cercanas..

### Peregrino de los Mil Ojos (`aetherium:many_eyed_pilgrim`)

- **Silueta:** serpiente bípeda de manto astral con ojos orbitando en órbitas desiguales.
- **Materiales:** piel estelar, cristal negro, tela cósmica.
- **Paleta:** azul noche, índigo, plata, magenta oscuro.
- **Animaciones propias:** ojos se encienden en secuencia; paso imposible; manto se pliega antes de descarga.
- **Firma sonora:** armónicos espaciales y pulsos de cristal; capas: clics oculares; zumbido astral; eco desplazado.
- **Conducta característica:** Busca fronteras débiles entre mundos; pierde su marca al romperse la línea de visión..

### Titán de la Cicatriz (`aetherium:worldscar_titan`)

- **Silueta:** coloso geológico con placas continentales superpuestas y núcleo visible.
- **Materiales:** roca estratificada, cristal de grieta, mineral intermundos.
- **Paleta:** pizarra, ocre mineral, cian fractura, blanco incandescente.
- **Animaciones propias:** pulsos concéntricos antes de cambiar fase; placas continentales se separan; núcleo respira; paso con arrastre geológico.
- **Firma sonora:** resonancia tectónica de gran escala; capas: roca desplazándose; pulso subgrave; cristal fracturado; silencio de fase.
- **Conducta característica:** Único; los animales cercanos cambian rutas y refugios cuando despierta..


## Entrega por criatura
1. Blockbench: modelo, rig, UV y clips exportados.
2. Krita: atlas PNG y hoja de paleta/materiales.
3. Audio: archivos OGG mono/estéreo según el uso, loop points revisados, normalización y variantes aleatorias; no reproducir sonidos ambientales en cada tick.
4. Paper: estados y transiciones con cooldowns, límites de población y persistencia.
5. Fabric: renderer, animaciones y sonido espacial; LOD y efectos limitados por distancia.
6. EÓNARIS: página que desbloquea evidencia real de sonido, huellas, hábitat y conducta.
7. Aprobación: revisión visual en juego, pruebas de sincronización y perfil de rendimiento.

## Estado de audio
Este encargo define el diseño sonoro original, pero no incluye todavía grabaciones ni archivos OGG. No se marcará el audio como terminado hasta que existan assets originales integrados y se prueben dentro del cliente.
