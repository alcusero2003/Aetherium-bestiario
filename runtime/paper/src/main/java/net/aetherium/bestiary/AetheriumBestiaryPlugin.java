package net.aetherium.bestiary;

import org.bukkit.Bukkit;
import io.papermc.paper.event.player.PlayerTrackEntityEvent;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Fox;
import org.bukkit.entity.Allay;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class AetheriumBestiaryPlugin extends JavaPlugin implements Listener, PluginMessageListener {
    private static final String CHANNEL = "aetherium:codex_evidence";
    private static final String SPECIES_CHANNEL = "aetherium:entity_species";
    private static final String BEHAVIOR_CHANNEL = "aetherium:entity_behavior";
    private static final String AUDIO_CHANNEL = "aetherium:entity_audio";
    private static final String CODEX_REQUEST_CHANNEL = "aetherium:codex_request";
    private static final String CODEX_DATA_CHANNEL = "aetherium:codex_data";
    private final Map<UUID, BukkitTask> routines = new ConcurrentHashMap<>();
    private final Map<UUID, String> behaviorStates = new ConcurrentHashMap<>();
    private final Map<UUID, BukkitTask> solarynRoutines = new ConcurrentHashMap<>();
    private final Map<UUID, String> solarynBehaviorStates = new ConcurrentHashMap<>();
    private SpeciesPilot species;
    private SolarynPilot solaryn;
    private KirinJadePilot kirinJade;
    private UmbrafangPilot umbrafang;
    private UmbrafangMountController umbrafangMounts;
    private SkyrayPilot skyray;
    private SkyrayFlightController skyrayFlight;
    private SolarynMountController solarynMounts;
    private CodexDiscoveryStore discoveries;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        species = new SpeciesPilot(this);
        solaryn = new SolarynPilot(this);
        kirinJade = new KirinJadePilot(this);
        umbrafang = new UmbrafangPilot(this);
        skyray = new SkyrayPilot(this);
        skyrayFlight = new SkyrayFlightController(this, skyray, this::broadcastSkyrayBehavior);
        Bukkit.getPluginManager().registerEvents(skyrayFlight, this);
        skyrayFlight.start();
        solarynMounts = new SolarynMountController(this, solaryn, this::broadcastSolarynBehavior);
        Bukkit.getPluginManager().registerEvents(solarynMounts, this);
        solarynMounts.start();
        umbrafangMounts = new UmbrafangMountController(this, umbrafang, this::broadcastUmbrafangBehavior);
        Bukkit.getPluginManager().registerEvents(umbrafangMounts, this);
        umbrafangMounts.startTicker();
        discoveries = new CodexDiscoveryStore(this);
        Bukkit.getPluginManager().registerEvents(this, this);
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, SPECIES_CHANNEL);
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, BEHAVIOR_CHANNEL);
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, AUDIO_CHANNEL);
        Bukkit.getMessenger().registerIncomingPluginChannel(this, CODEX_REQUEST_CHANNEL, this);
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, CODEX_DATA_CHANNEL);
        getCommand("eonarisumbrafang").setExecutor((sender, command, label, args) -> {
            if (!sender.hasPermission("aetherium.bestiary.admin")) {
                sender.sendMessage("§cNo tienes permiso para administrar Umbrafang.");
                return true;
            }
            if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
                sender.sendMessage("§6EÓNARIS §8» §fUmbrafang, Lobo de Eclipse");
                sender.sendMessage("§7ID: §faetherium:umbrafang");
                sender.sendMessage("§7Estado: §amontura Paper; clic derecho para montar, Shift para bajar.");
                return true;
            }
            if (args[0].equalsIgnoreCase("spawn")) {
                Player target = sender instanceof Player player ? player : null;
                if (args.length > 1) target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("§cUso: /eonarisumbrafang spawn <jugador> (desde consola) o /eonarisumbrafang spawn.");
                    return true;
                }
                Wolf wolf = umbrafang.spawn(target.getLocation().add(
                        target.getLocation().getDirection().normalize().multiply(2)), target);
                if (wolf == null) {
                    sender.sendMessage("§cNo se pudo crear Umbrafang en esa ubicación.");
                    return true;
                }
                umbrafangMounts.register(wolf);
                sender.sendMessage("§aUmbrafang creado. Clic derecho para montar; Shift para desmontar. §7(UUID: " + wolf.getUniqueId() + ")");
                target.sendMessage("§5Has encontrado a Umbrafang, Lobo de Eclipse.");
                return true;
            }
            sender.sendMessage("§eUso: /eonarisumbrafang <spawn|info>");
            return true;
        });
        getCommand("eonarisskyray").setExecutor((sender, command, label, args) -> {
            if (!sender.hasPermission("aetherium.bestiary.admin")) {
                sender.sendMessage("§cNo tienes permiso para administrar Skyray.");
                return true;
            }
            if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
                sender.sendMessage("§bEÓNARIS §8» §fSkyray, Mantarraya Celeste");
                sender.sendMessage("§7Adulto: §faetherium:skyray §8• §7Cría: §faetherium:skyray_calf");
                sender.sendMessage("§7Estado: §aidentidad Paper y vuelo server-authoritative; clic derecho para montar.");
                return true;
            }
            if (args[0].equalsIgnoreCase("spawn")) {
                String kind = "adult";
                Player target = sender instanceof Player player ? player : null;
                if (args.length > 1) {
                    if (args[1].equalsIgnoreCase("adult") || args[1].equalsIgnoreCase("calf")) {
                        kind = args[1].toLowerCase(java.util.Locale.ROOT);
                        if (args.length > 2) target = Bukkit.getPlayerExact(args[2]);
                    } else {
                        target = Bukkit.getPlayerExact(args[1]);
                    }
                }
                if (target == null) {
                    sender.sendMessage("§cUso: /eonarisskyray spawn [adult|calf] [jugador].");
                    return true;
                }
                Location spawn = target.getLocation().add(target.getLocation().getDirection().normalize().multiply(2)).add(0, 2, 0);
                org.bukkit.entity.Entity created = "calf".equals(kind)
                        ? skyray.spawnCalf(spawn) : skyray.spawnAdult(spawn, target);
                if (created == null) {
                    sender.sendMessage("§cNo se pudo crear Skyray en esa ubicación.");
                    return true;
                }
                if (created instanceof Allay adult && skyray.isAdult(adult)) skyrayFlight.register(adult);
                String speciesId = skyray.getSpeciesId(created);
                sender.sendMessage("§aEntidad de prueba creada: §f" + speciesId
                        + " §7(UUID: " + created.getUniqueId() + ")");
                target.sendMessage("§bHas encontrado " + ("calf".equals(kind) ? "una Cría de Skyray." : "a Skyray, Mantarraya Celeste."));
                sender.sendMessage("§7".concat("adult".equals(kind)
                        ? "Montura: clic derecho para montar; WASD vuela, Espacio asciende, S desciende, sprint acelera y Shift desmonta."
                        : "La cría es fauna/compañía y no se puede montar."));
                return true;
            }
            sender.sendMessage("§eUso: /eonarisskyray <spawn|info>");
            return true;
        });
        getCommand("eonarisfox").setExecutor((sender, command, label, args) -> {
            if (!sender.hasPermission("aetherium.bestiary.admin")) {
                sender.sendMessage("§cNo tienes permiso para administrar el piloto de EÓNARIS.");
                return true;
            }
            if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
                sender.sendMessage("§6EÓNARIS §8» §fZorrito Susurrante de Jade");
                sender.sendMessage("§7ID: §faetherium:jade_whisperfox");
                sender.sendMessage("§7Estado: §asincronización de especie Paper → Fabric.");
                sender.sendMessage("§7Spawn natural: §f" + getConfig().getBoolean("pilot.natural-spawn-enabled", false));
                return true;
            }
            if (args[0].equalsIgnoreCase("reload")) {
                reloadConfig();
                sender.sendMessage("§aConfiguración del piloto recargada.");
                return true;
            }
            if (args[0].equalsIgnoreCase("spawn")) {
                Player target = sender instanceof Player player ? player : null;
                if (args.length > 1) target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("§cUso: /eonarisfox spawn <jugador> (desde consola) o /eonarisfox spawn.");
                    return true;
                }
                Fox fox = spawnPilot(target.getLocation().add(target.getLocation().getDirection().normalize().multiply(2)));
                if (fox == null) {
                    sender.sendMessage("§cNo se pudo crear el zorrito en esa ubicación.");
                    return true;
                }
                sender.sendMessage("§aZorrito Susurrante de Jade creado para pruebas. §7(UUID: " + fox.getUniqueId() + ")");
                target.sendMessage("§aHas encontrado un Zorrito Susurrante de Jade.");
                return true;
            }
            sender.sendMessage("§eUso: /eonarisfox <spawn|info|reload>");
            return true;
        });
        getCommand("eonariskirin").setExecutor((sender, command, label, args) -> {
            if (!sender.hasPermission("aetherium.bestiary.admin")) {
                sender.sendMessage("§cNo tienes permiso para administrar el Kirin de Jade.");
                return true;
            }
            if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
                sender.sendMessage("§6EÓNARIS §8» §fKirin de Jade");
                sender.sendMessage("§7ID: §faetherium:kirin_jade");
                sender.sendMessage("§7Estado: §apiloto Paper de identidad; renderer GeckoLib condicionado por species_id.");
                return true;
            }
            if (args[0].equalsIgnoreCase("spawn")) {
                Player target = sender instanceof Player player ? player : null;
                if (args.length > 1) target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("§cUso: /eonariskirin spawn <jugador> (desde consola) o /eonariskirin spawn.");
                    return true;
                }
                Horse horse = kirinJade.spawn(target.getLocation().add(
                        target.getLocation().getDirection().normalize().multiply(2)), target);
                if (horse == null) {
                    sender.sendMessage("§cNo se pudo crear el Kirin de Jade en esa ubicación.");
                    return true;
                }
                sender.sendMessage("§aKirin de Jade creado como montura Paper de prueba. §7(UUID: " + horse.getUniqueId() + ")");
                target.sendMessage("§aHas encontrado al Kirin de Jade.");
                startSolarynRoutine(horse);
                return true;
            }
            sender.sendMessage("§eUso: /eonariskirin <spawn|info>");
            return true;
        });
        getCommand("eonarissolaryn").setExecutor((sender, command, label, args) -> {
            if (!sender.hasPermission("aetherium.bestiary.admin")) {
                sender.sendMessage("§cNo tienes permiso para administrar Solaryn.");
                return true;
            }
            if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
                sender.sendMessage("§6EÓNARIS §8» §fSolaryn, Corcel del Alba");
                sender.sendMessage("§7ID: §faetherium:solaryn");
                sender.sendMessage("§7Estado: §aidentidad Paper activa; renderer Fabric registrado; gameplay de montura en desarrollo.");
                return true;
            }
            if (args[0].equalsIgnoreCase("spawn")) {
                Player target = sender instanceof Player player ? player : null;
                if (args.length > 1) target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    sender.sendMessage("§cUso: /eonarissolaryn spawn <jugador> (desde consola) o /eonarissolaryn spawn.");
                    return true;
                }
                org.bukkit.entity.Horse horse = solaryn.spawn(target.getLocation().add(
                        target.getLocation().getDirection().normalize().multiply(2)), target);
                if (horse == null) {
                    sender.sendMessage("§cNo se pudo crear Solaryn en esa ubicación.");
                    return true;
                }
                sender.sendMessage("§aSolaryn creado como montura Paper de prueba. §7(UUID: " + horse.getUniqueId() + ")");
                target.sendMessage("§6Has encontrado a Solaryn, Corcel del Alba.");
                solarynMounts.register(horse);
                startSolarynRoutine(horse);
                return true;
            }
            sender.sendMessage("§eUso: /eonarissolaryn <spawn|info>");
            return true;
        });
        // Reattach behavior routines to persisted pilot foxes after a server/plugin restart.
        // World#getEntities only visits currently loaded entities; it does not force chunk loads.
        for (org.bukkit.World world : Bukkit.getWorlds()) {
            for (org.bukkit.entity.Entity entity : world.getEntities()) {
                if (entity instanceof Fox fox && species.isPilot(fox)) {
                    startRoutine(fox);
                } else if (entity instanceof Horse horse && (solaryn.isPilot(horse) || kirinJade.isPilot(horse))) {
                    if (solaryn.isPilot(horse)) solarynMounts.register(horse);
                    startSolarynRoutine(horse);
                } else if (entity instanceof Wolf wolf && umbrafang.isPilot(wolf)) {
                    umbrafangMounts.register(wolf);
                } else if (entity instanceof Allay ray && skyray.isAdult(ray)) {
                    skyrayFlight.register(ray);
                }
            }
        }
        getLogger().info("EONARIS Paper pilot enabled. Natural spawning is disabled by default.");
    }

    @Override
    public void onDisable() {
        routines.values().forEach(BukkitTask::cancel);
        routines.clear();
        behaviorStates.clear();
        solarynRoutines.values().forEach(BukkitTask::cancel);
        solarynRoutines.clear();
        solarynBehaviorStates.clear();
        if (solarynMounts != null) solarynMounts.stop();
        if (umbrafangMounts != null) umbrafangMounts.stop();
        if (skyrayFlight != null) skyrayFlight.stop();
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(this, CHANNEL);
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(this, SPECIES_CHANNEL);
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(this, BEHAVIOR_CHANNEL);
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(this, AUDIO_CHANNEL);
        Bukkit.getMessenger().unregisterIncomingPluginChannel(this, CODEX_REQUEST_CHANNEL, this);
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(this, CODEX_DATA_CHANNEL);
    }

    private Fox spawnPilot(Location requested) {
        Location location = requested.getWorld().getHighestBlockAt(requested).getLocation().add(0.5, 1.0, 0.5);
        Fox fox = location.getWorld().spawn(location, Fox.class, entity -> {
            entity.setFoxType(Fox.Type.RED);
            entity.setAdult();
            entity.setPersistent(true);
            entity.setRemoveWhenFarAway(false);
            entity.setCustomName(getConfig().getString("pilot.display-name", SpeciesPilot.DISPLAY_NAME));
            entity.setCustomNameVisible(true);
            entity.setAware(true);
            entity.setSitting(false);
            entity.setSleeping(false);
            entity.setCrouching(false);
            entity.setInterested(false);
            entity.setInvulnerable(false);
            entity.getAttribute(Attribute.MAX_HEALTH).setBaseValue(getConfig().getDouble("pilot.max-health", SpeciesPilot.MAX_HEALTH));
            entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(getConfig().getDouble("pilot.movement-speed", 0.30));
            entity.setHealth(entity.getAttribute(Attribute.MAX_HEALTH).getValue());
            species.mark(entity);
        });
        startRoutine(fox);
        return fox;
    }

    private void startRoutine(Fox fox) {
        if (routines.containsKey(fox.getUniqueId())) return;
        long interval = Math.max(20L, getConfig().getLong("pilot.routine-interval-ticks", 40L));
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (!fox.isValid() || fox.isDead()) {
                BukkitTask old = routines.remove(fox.getUniqueId());
                if (old != null) old.cancel();
                behaviorStates.remove(fox.getUniqueId());
                return;
            }
            BambooForaging.tryForage(this, fox);
            fox.setSitting(false);
            double radius = getConfig().getDouble("pilot.flee-radius", 5.0);
            Player nearest = fox.getWorld().getNearbyPlayers(fox.getLocation(), radius).stream()
                    .min((a, b) -> Double.compare(a.getLocation().distanceSquared(fox.getLocation()),
                            b.getLocation().distanceSquared(fox.getLocation())))
                    .orElse(null);
            boolean threatened = nearest != null
                    && nearest.getLocation().distanceSquared(fox.getLocation()) < 9.0;

            if (threatened) {
                fox.setSleeping(false);
                fox.setCrouching(true);
                Vector escape = fox.getLocation().toVector().subtract(nearest.getLocation().toVector()).setY(0);
                if (escape.lengthSquared() > 0.01) {
                    fox.setVelocity(escape.normalize().multiply(getConfig().getDouble("pilot.flee-strength", 0.28))
                            .setY(0.12));
                }
            } else {
                fox.setCrouching(false);
                boolean quietDaytime = isQuietDaytime(fox);
                fox.setSleeping(quietDaytime);
                if (quietDaytime) {
                    fox.setInterested(false);
                } else if (ThreadLocalRandom.current().nextInt(5) == 0) {
                    fox.setVelocity(new Vector(
                            ThreadLocalRandom.current().nextDouble(-0.10, 0.10),
                            0.02,
                            ThreadLocalRandom.current().nextDouble(-0.10, 0.10)));
                }
            }
            updateBehaviorState(fox);
            long soundInterval = Math.max(80L, getConfig().getLong("pilot.ambient-sound-interval-ticks", 240L));
            if (ThreadLocalRandom.current().nextInt((int) Math.max(1L, soundInterval / interval)) == 0) {
                broadcastAudioEvent(fox, "jade_whisperfox.call");
                // Original positional sound is played by the optional Fabric client.
            }
        }, interval, interval);
        routines.put(fox.getUniqueId(), task);
    }

    /**
     * Foxes rest during the bright part of the day when the area is calm.
     * The routine never forces sleep while a nearby player is threatening the animal.
     */
    static boolean isQuietDaytime(long worldTime, boolean storming, boolean onGround,
                                  boolean hasNearbyPlayers) {
        long time = Math.floorMod(worldTime, 24_000L);
        return time >= 1_000L && time < 11_000L
                && !storming && onGround && !hasNearbyPlayers;
    }

    private boolean isQuietDaytime(Fox fox) {
        double restRadius = getConfig().getDouble("pilot.rest-player-radius", 8.0);
        boolean nearbyPlayers = !fox.getWorld().getNearbyPlayers(fox.getLocation(), restRadius).isEmpty();
        return isQuietDaytime(fox.getWorld().getTime(), fox.getWorld().hasStorm(),
                fox.isOnGround(), nearbyPlayers);
    }

    /**
     * Send the species identity whenever Paper begins tracking this entity for a player.
     * This also covers players who approach later and entities re-tracked after chunk reloads.
     */
    @EventHandler
    public void onPlayerTrackEntity(PlayerTrackEntityEvent event) {
        org.bukkit.entity.Entity entity = event.getEntity();
        if (species.isPilot(entity)) {
            sendEntitySpecies(event.getPlayer(), entity);
            sendEntityBehavior(event.getPlayer(), entity, behaviorState((Fox) entity));
            return;
        }
        if (kirinJade.isPilot(entity)) {
            sendEntitySpecies(event.getPlayer(), entity);
            sendEntityBehavior(event.getPlayer(), entity, solarynBehaviorState((Horse) entity));
            return;
        }
        if (solaryn.isPilot(entity)) {
            Horse horse = (Horse) entity;
            sendEntitySpecies(event.getPlayer(), entity);
            String current = solarynMounts != null && "dawn_step".equals(solarynMounts.currentBehavior(horse))
                    ? "dawn_step" : solarynBehaviorState(horse);
            sendEntityBehavior(event.getPlayer(), entity, current);
            return;
        }
        if (skyray != null && skyray.isPilot(entity)) {
            sendEntitySpecies(event.getPlayer(), entity);
            String state = skyray.isAdult(entity)
                    ? skyrayFlight.currentBehavior((Allay) entity) : "juvenile_idle";
            sendEntityBehavior(event.getPlayer(), entity, state);
            return;
        }
        if (umbrafang.isPilot(entity)) {
            Wolf wolf = (Wolf) entity;
            umbrafangMounts.register(wolf);
            sendEntitySpecies(event.getPlayer(), entity);
            sendEntityBehavior(event.getPlayer(), entity, umbrafangMounts.currentBehavior(wolf));
        }
    }

    /**
     * Solaryn behavior is resolved by Paper and sent only to clients tracking the mount.
     * The visual client never decides mount mechanics or activation conditions.
     */
    private void startSolarynRoutine(Horse horse) {
        UUID uuid = horse.getUniqueId();
        if (solarynRoutines.containsKey(uuid)) return;
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (!horse.isValid() || horse.isDead()) {
                BukkitTask old = solarynRoutines.remove(uuid);
                if (old != null) old.cancel();
                solarynBehaviorStates.remove(uuid);
                return;
            }
            String next = solaryn.isPilot(horse) && solarynMounts != null
                    && "dawn_step".equals(solarynMounts.currentBehavior(horse))
                    ? "dawn_step" : solarynBehaviorState(horse);
            String previous = solarynBehaviorStates.put(uuid, next);
            if (next.equals(previous)) return;
            for (Player viewer : horse.getTrackedBy()) {
                sendEntityBehavior(viewer, horse, next);
            }
        }, 1L, 10L);
        solarynRoutines.put(uuid, task);
    }

    private String solarynBehaviorState(Horse horse) {
        if (!horse.isOnGround()) return "gallop";
        double horizontalSpeedSquared = horse.getVelocity().setY(0).lengthSquared();
        if (horizontalSpeedSquared > 0.045) return "gallop";
        if (horizontalSpeedSquared > 0.0025) return "walk";
        if (horse.getPassengers().isEmpty()
                && !horse.getWorld().getNearbyPlayers(horse.getLocation(), 5.0).isEmpty()) return "look";
        return "idle";
    }

    private void broadcastSolarynBehavior(Horse horse, String state) {
        if (!horse.isValid() || horse.isDead()) return;
        for (Player viewer : horse.getTrackedBy()) {
            sendEntityBehavior(viewer, horse, state);
        }
    }

    private void broadcastSkyrayBehavior(Allay ray, String state) {
        if (!ray.isValid() || ray.isDead()) return;
        for (Player viewer : ray.getTrackedBy()) sendEntityBehavior(viewer, ray, state);
    }

    private void broadcastUmbrafangAudio(Wolf wolf, String eventId) {
        if (!umbrafang.isPilot(wolf) || !"umbrafang.howl".equals(eventId)) return;
        byte[] uuidBytes = wolf.getUniqueId().toString().getBytes(StandardCharsets.UTF_8);
        byte[] eventBytes = eventId.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        writeVarInt(bytes, uuidBytes.length);
        bytes.writeBytes(uuidBytes);
        writeVarInt(bytes, eventBytes.length);
        bytes.writeBytes(eventBytes);
        for (Player viewer : wolf.getTrackedBy()) {
            if (viewer.isOnline()) viewer.sendPluginMessage(this, AUDIO_CHANNEL, bytes.toByteArray());
        }
    }

    private void broadcastUmbrafangBehavior(Wolf wolf, String state) {
        if (!wolf.isValid() || wolf.isDead()) return;
        for (Player viewer : wolf.getTrackedBy()) {
            sendEntityBehavior(viewer, wolf, state);
        }
    }

    private void sendEntitySpecies(Player player, org.bukkit.entity.Entity entity) {
        String speciesId = species.getSpeciesId(entity);
        if (speciesId == null && solaryn.isPilot(entity)) speciesId = SolarynPilot.SPECIES_ID;
        if (speciesId == null && kirinJade.isPilot(entity)) speciesId = KirinJadePilot.SPECIES_ID;
        if (speciesId == null && umbrafang.isPilot(entity)) speciesId = UmbrafangPilot.SPECIES_ID;
        if (speciesId == null && skyray != null) speciesId = skyray.getSpeciesId(entity);
        if (speciesId == null || !player.isOnline() || !entity.isValid()) return;
        byte[] uuidBytes = entity.getUniqueId().toString().getBytes(StandardCharsets.UTF_8);
        byte[] speciesBytes = speciesId.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        writeVarInt(bytes, uuidBytes.length);
        bytes.writeBytes(uuidBytes);
        writeVarInt(bytes, speciesBytes.length);
        bytes.writeBytes(speciesBytes);
        player.sendPluginMessage(this, SPECIES_CHANNEL, bytes.toByteArray());
    }

    private String behaviorState(Fox fox) {
        return resolveBehaviorState(fox.isSleeping(), fox.isCrouching(), fox.isInterested(),
                fox.getVelocity().setY(0).lengthSquared() > 0.0025);
    }

    static String resolveBehaviorState(boolean sleeping, boolean crouching, boolean interested) {
        return resolveBehaviorState(sleeping, crouching, interested, false);
    }

    static String resolveBehaviorState(boolean sleeping, boolean crouching, boolean interested, boolean moving) {
        if (sleeping) return "rest";
        if (crouching) return "alert";
        if (interested) return "sniff";
        if (moving) return "walk";
        return "idle";
    }

    /** Broadcast only transitions; tracking players receive the current state on track start. */
    private void updateBehaviorState(Fox fox) {
        UUID uuid = fox.getUniqueId();
        String next = behaviorState(fox);
        String previous = behaviorStates.put(uuid, next);
        if (next.equals(previous)) return;
        String audioEvent = audioEventForBehaviorTransition(previous, next);
        if (audioEvent != null) broadcastAudioEvent(fox, audioEvent);
        // Use Paper's authoritative tracker set instead of a guessed radius. This keeps
        // state packets aligned with the exact clients that currently have this fox spawned.
        for (Player viewer : fox.getTrackedBy()) {
            sendEntityBehavior(viewer, fox, next);
        }
    }

    /** Sends a semantic audio cue only to clients currently tracking this creature. */
    void broadcastAudioEvent(Fox fox, String eventId) {
        if (!species.isPilot(fox) || !isSafeAudioEvent(eventId)) return;
        for (Player viewer : fox.getTrackedBy()) {
            if (!viewer.isOnline()) continue;
            byte[] uuidBytes = fox.getUniqueId().toString().getBytes(StandardCharsets.UTF_8);
            byte[] eventBytes = eventId.getBytes(StandardCharsets.UTF_8);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            writeVarInt(bytes, uuidBytes.length);
            bytes.writeBytes(uuidBytes);
            writeVarInt(bytes, eventBytes.length);
            bytes.writeBytes(eventBytes);
            viewer.sendPluginMessage(this, AUDIO_CHANNEL, bytes.toByteArray());
        }
    }

    private static boolean isSafeAudioEvent(String eventId) {
        return "jade_whisperfox.breath".equals(eventId)
                || "jade_whisperfox.sniff".equals(eventId)
                || "jade_whisperfox.call".equals(eventId)
                || "jade_whisperfox.forage".equals(eventId)
                || "jade_whisperfox.alert".equals(eventId);
    }

    static String audioEventForBehaviorTransition(String previous, String next) {
        if (next == null || next.equals(previous)) return null;
        return switch (next) {
            case "alert" -> "jade_whisperfox.alert";
            case "sniff" -> "jade_whisperfox.sniff";
            case "rest" -> "jade_whisperfox.breath";
            default -> null;
        };
    }

    private void sendEntityBehavior(Player player, org.bukkit.entity.Entity entity, String state) {
        if (!player.isOnline() || !entity.isValid()) return;
        byte[] uuidBytes = entity.getUniqueId().toString().getBytes(StandardCharsets.UTF_8);
        byte[] stateBytes = state.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        writeVarInt(bytes, uuidBytes.length);
        bytes.writeBytes(uuidBytes);
        writeVarInt(bytes, stateBytes.length);
        bytes.writeBytes(stateBytes);
        player.sendPluginMessage(this, BEHAVIOR_CHANNEL, bytes.toByteArray());
    }

    @EventHandler
    public void onUmbrafangHowl(org.bukkit.event.player.PlayerSwapHandItemsEvent event) {
        Player rider = event.getPlayer();
        if (!(rider.getVehicle() instanceof Wolf wolf) || !umbrafang.isPilot(wolf)) return;
        event.setCancelled(true);
        if (umbrafangMounts.howl(wolf, rider)) {
            broadcastUmbrafangAudio(wolf, "umbrafang.howl");
            rider.sendMessage("§5Umbrafang §8» §fAullido del Eclipse.");
        }
    }

    @EventHandler
    public void onTarget(EntityTargetLivingEntityEvent event) {
        if (species.isPilot(event.getEntity())) event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != org.bukkit.inventory.EquipmentSlot.HAND) return;
        if (skyray != null && skyray.isAdult(event.getRightClicked())) {
            event.setCancelled(true);
            Allay ray = (Allay) event.getRightClicked();
            Player rider = event.getPlayer();
            if (!skyray.isOwner(ray, rider)) {
                rider.sendMessage("§cSkyray aún no reconoce tu vínculo.");
                return;
            }
            if (skyrayFlight.mount(ray, rider)) {
                rider.sendMessage("§bSkyray §8» §fVínculo establecido. WASD vuela, Espacio asciende, S desciende, sprint acelera y Shift desmonta.");
            } else if (rider.getVehicle() != ray) {
                rider.sendMessage("§cNo puedes montar a Skyray en este momento.");
            }
            return;
        }
        if (umbrafang.isPilot(event.getRightClicked())) {
            event.setCancelled(true);
            Player rider = event.getPlayer();
            Wolf wolf = (Wolf) event.getRightClicked();
            if (wolf.getOwner() == null || !wolf.getOwner().getUniqueId().equals(rider.getUniqueId())) {
                rider.sendMessage("§cUmbrafang solo acepta a su vínculo elegido.");
                return;
            }
            if (umbrafangMounts.mount(wolf, rider)) {
                rider.sendMessage("§5Umbrafang §8» §fVínculo establecido. WASD dirige, Espacio salta y Shift desmonta.");
            } else if (rider.getVehicle() != wolf) {
                rider.sendMessage("§cNo puedes montar a Umbrafang ahora.");
            }
            return;
        }
        if (!species.isPilot(event.getRightClicked())) return;
        Player player = event.getPlayer();
        if (player.getLocation().distanceSquared(event.getRightClicked().getLocation())
                > Math.pow(getConfig().getDouble("codex.observe-radius", 4.0), 2)) return;
        String speciesId = species.getSpeciesId(event.getRightClicked());
        if (discoveries.recordFirstObservation(player.getUniqueId(), speciesId)) {
            player.sendMessage("§aEÓNARIS §8» §fNueva observación: §aZorrito Susurrante de Jade");
            sendEvidence(player, speciesId, getConfig().getString("codex.evidence-id", "jade_whisperfox_first_observation"));
        } else {
            player.sendMessage("§7EÓNARIS: ya registraste esta especie. Observa su conducta para futuras evidencias.");
        }
    }

    @EventHandler(priority = org.bukkit.event.EventPriority.MONITOR, ignoreCancelled = true)
    public void onJadeSeedPickup(org.bukkit.event.entity.EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        org.bukkit.inventory.ItemStack stack = event.getItem().getItemStack();
        if (!stack.hasItemMeta()) return;
        org.bukkit.NamespacedKey seedKey = new org.bukkit.NamespacedKey(this, "jade_bamboo_seed");
        if (!stack.getItemMeta().getPersistentDataContainer()
                .has(seedKey, org.bukkit.persistence.PersistentDataType.BYTE)) return;

        // Persist before notifying: duplicate pickup callbacks must not spam the player.
        if (!discoveries.recordEvidence(player.getUniqueId(),
                SpeciesPilot.SPECIES_ID, "jade_bamboo_seed_collected")) return;
        player.sendMessage("§aEÓNARIS §8» §fNueva evidencia archivada: Semilla de Bambú de Jade.");
        sendEvidence(player, SpeciesPilot.SPECIES_ID, "jade_bamboo_seed_collected");
    }

    @EventHandler
    public void onDamaged(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Fox fox) || !species.isPilot(fox)) return;
        if (event.getDamager() instanceof Player player) {
            Vector escape = fox.getLocation().toVector().subtract(player.getLocation().toVector()).setY(0);
            if (escape.lengthSquared() > 0.01) fox.setVelocity(escape.normalize().multiply(0.42).setY(0.18));
        }
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!CODEX_REQUEST_CHANNEL.equals(channel) || message.length > 64) return;
        String request = readPluginString(message);
        if (!"open".equals(request) || !player.isOnline()) return;
        sendCodexSnapshot(player);
    }

    private void sendCodexSnapshot(Player player) {
        String speciesId = SpeciesPilot.SPECIES_ID;
        boolean discovered = discoveries.hasObservation(player.getUniqueId(), speciesId);
        String evidence = String.join(",", discoveries.evidenceIds(player.getUniqueId(), speciesId));
        sendCodexData(player, speciesId, discovered, evidence);
    }

    private void sendCodexData(Player player, String speciesId, boolean discovered, String evidence) {
        byte[] speciesBytes = speciesId.getBytes(StandardCharsets.UTF_8);
        byte[] evidenceBytes = evidence.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        writeVarInt(bytes, speciesBytes.length);
        bytes.writeBytes(speciesBytes);
        bytes.write(discovered ? 1 : 0);
        writeVarInt(bytes, evidenceBytes.length);
        bytes.writeBytes(evidenceBytes);
        player.sendPluginMessage(this, CODEX_DATA_CHANNEL, bytes.toByteArray());
    }

    private void sendEvidence(Player player, String speciesId, String evidenceId) {
        byte[] speciesBytes = speciesId.getBytes(StandardCharsets.UTF_8);
        byte[] evidenceBytes = evidenceId.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        writeVarInt(bytes, speciesBytes.length);
        bytes.writeBytes(speciesBytes);
        writeVarInt(bytes, evidenceBytes.length);
        bytes.writeBytes(evidenceBytes);
        player.sendPluginMessage(this, CHANNEL, bytes.toByteArray());
    }

    private static String readPluginString(byte[] input) {
        int[] cursor = {0};
        int length = readVarInt(input, cursor);
        if (length < 0 || length > 32 || cursor[0] + length != input.length) return "";
        return new String(input, cursor[0], length, StandardCharsets.UTF_8);
    }

    private static int readVarInt(byte[] input, int[] cursor) {
        int result = 0;
        int position = 0;
        while (cursor[0] < input.length && position < 35) {
            int current = input[cursor[0]++] & 0xFF;
            result |= (current & 0x7F) << position;
            if ((current & 0x80) == 0) return result;
            position += 7;
        }
        return -1;
    }

    /** Mirrors Minecraft's PacketByteBuf.writeString UTF-8 length-prefix format. */
    private static void writeVarInt(ByteArrayOutputStream output, int value) {
        while ((value & 0xFFFFFF80) != 0) {
            output.write((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        output.write(value);
    }
}
