package com.aetherium.bestiary.runtime;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Allay;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Paper-side identity bridge for the optional AETHERIUM Fabric visual client.
 *
 * Vanilla hostile remasters are renderer layers keyed by vanilla EntityType and
 * require no server payload. Custom species use stable PDC identity and two
 * custom-payload channels whose wire format matches PacketCodecs.STRING pairs
 * in the Fabric client.
 */
public final class AetheriumBestiaryRuntimePlugin extends JavaPlugin {
    public static final String SPECIES_CHANNEL = "aetherium:entity_species";
    public static final String BEHAVIOR_CHANNEL = "aetherium:entity_behavior";
    // Stay inside the usual Paper entity tracking range so identity arrives with the carrier.
    private static final double TRACK_RADIUS = 32.0;
    private static final String JADE_WHISPERFOX = "aetherium:jade_whisperfox";
    private static final String SOLARYN = "aetherium:solaryn";
    private static final String KIRIN_JADE = "aetherium:kirin_jade";
    private static final String UMBRAFANG = "aetherium:umbrafang";
    private static final String SKYRAY = "aetherium:skyray";
    private static final String SKYRAY_CALF = "aetherium:skyray_calf";

    private NamespacedKey speciesKey;
    private NamespacedKey behaviorKey;
    private BukkitTask syncTask;
    private final Map<UUID, Map<UUID, String>> knownByPlayer = new HashMap<>();

    @Override
    public void onEnable() {
        speciesKey = new NamespacedKey(this, "species_id");
        behaviorKey = new NamespacedKey(this, "behavior_state");
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, SPECIES_CHANNEL);
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, BEHAVIOR_CHANNEL);
        syncTask = Bukkit.getScheduler().runTaskTimer(this, this::syncNearbyPlayers, 20L, 20L);
        getLogger().info("Aetherium Bestiary visual identity bridge enabled (Paper 1.21.4 / Java 21).");
    }

    @Override
    public void onDisable() {
        if (syncTask != null) syncTask.cancel();
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(this, SPECIES_CHANNEL);
        Bukkit.getMessenger().unregisterOutgoingPluginChannel(this, BEHAVIOR_CHANNEL);
        knownByPlayer.clear();
    }

    /** Public bridge entry point for other AETHERIUM Paper plugins. */
    public void tagVisualEntity(Entity entity, String speciesId, String behaviorState) {
        if (entity == null || !validSpecies(speciesId) || !validCarrier(entity, speciesId) || !validBehavior(behaviorState)) {
            throw new IllegalArgumentException("Unsupported AETHERIUM visual identity or behavior.");
        }
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        pdc.set(speciesKey, PersistentDataType.STRING, speciesId);
        pdc.set(behaviorKey, PersistentDataType.STRING, behaviorState);
        syncEntityToNearbyPlayers(entity, true);
    }

    /** Update only the animation state; Paper remains authoritative over gameplay. */
    public void setVisualBehavior(Entity entity, String behaviorState) {
        if (entity == null || !validBehavior(behaviorState)) {
            throw new IllegalArgumentException("Unsupported AETHERIUM visual behavior.");
        }
        if (!entity.getPersistentDataContainer().has(speciesKey, PersistentDataType.STRING)) return;
        entity.getPersistentDataContainer().set(behaviorKey, PersistentDataType.STRING, behaviorState);
        syncEntityToNearbyPlayers(entity, false);
    }

    private void syncNearbyPlayers() {
        Set<UUID> online = new HashSet<>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            online.add(player.getUniqueId());
            Set<UUID> currentlyVisible = new HashSet<>();
            for (Entity entity : player.getWorld().getNearbyEntities(
                    player.getLocation(), TRACK_RADIUS, TRACK_RADIUS, TRACK_RADIUS)) {
                if (!entity.isValid()) continue;
                String species = entity.getPersistentDataContainer().get(speciesKey, PersistentDataType.STRING);
                if (!validSpecies(species)) continue;
                currentlyVisible.add(entity.getUniqueId());
                Map<UUID, String> known = knownByPlayer.computeIfAbsent(player.getUniqueId(), ignored -> new HashMap<>());
                String behavior = entity.getPersistentDataContainer().get(behaviorKey, PersistentDataType.STRING);
                String previous = known.get(entity.getUniqueId());
                if (previous == null) {
                    sendStringPair(player, SPECIES_CHANNEL, entity.getUniqueId().toString(), species);
                    sendStringPair(player, BEHAVIOR_CHANNEL, entity.getUniqueId().toString(),
                            validBehavior(behavior) ? behavior : defaultBehavior(species));
                    known.put(entity.getUniqueId(), validBehavior(behavior) ? behavior : defaultBehavior(species));
                } else if (!previous.equals(behavior) && validBehavior(behavior)) {
                    sendStringPair(player, BEHAVIOR_CHANNEL, entity.getUniqueId().toString(), behavior);
                    known.put(entity.getUniqueId(), behavior);
                }
            }
            Map<UUID, String> known = knownByPlayer.get(player.getUniqueId());
            if (known != null) known.keySet().retainAll(currentlyVisible);
        }
        knownByPlayer.keySet().retainAll(online);
    }

    private void syncEntityToNearbyPlayers(Entity entity, boolean includeSpecies) {
        if (entity == null || !entity.isValid()) return;
        String species = entity.getPersistentDataContainer().get(speciesKey, PersistentDataType.STRING);
        String behavior = entity.getPersistentDataContainer().get(behaviorKey, PersistentDataType.STRING);
        for (Player player : entity.getWorld().getPlayers()) {
            if (player.getLocation().distanceSquared(entity.getLocation()) > TRACK_RADIUS * TRACK_RADIUS) continue;
            if (includeSpecies) sendStringPair(player, SPECIES_CHANNEL, entity.getUniqueId().toString(), species);
            if (validBehavior(behavior)) sendStringPair(player, BEHAVIOR_CHANNEL, entity.getUniqueId().toString(), behavior);
            knownByPlayer.computeIfAbsent(player.getUniqueId(), ignored -> new HashMap<>())
                    .put(entity.getUniqueId(), validBehavior(behavior) ? behavior : defaultBehavior(species));
        }
    }

    private void sendStringPair(Player player, String channel, String first, String second) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writePacketString(out, first);
        writePacketString(out, second);
        player.sendPluginMessage(this, channel, out.toByteArray());
    }

    /** Minecraft PacketCodecs.STRING = VarInt UTF-8 byte length followed by UTF-8 bytes. */
    private static void writePacketString(ByteArrayOutputStream out, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        int length = bytes.length;
        while ((length & 0xFFFFFF80) != 0) {
            out.write((length & 0x7F) | 0x80);
            length >>>= 7;
        }
        out.write(length);
        out.writeBytes(bytes);
    }

    private static boolean validSpecies(String value) {
        return Set.of(JADE_WHISPERFOX, SOLARYN, KIRIN_JADE, UMBRAFANG, SKYRAY, SKYRAY_CALF).contains(value);
    }


    private static boolean validCarrier(Entity entity, String species) {
        return switch (species) {
            case JADE_WHISPERFOX -> entity.getType() == EntityType.FOX;
            case SOLARYN, KIRIN_JADE -> entity.getType() == EntityType.HORSE;
            case UMBRAFANG -> entity.getType() == EntityType.WOLF;
            case SKYRAY -> entity.getType() == EntityType.ALLAY;
            case SKYRAY_CALF -> entity.getType() == EntityType.BAT;
            default -> false;
        };
    }

    private static boolean validBehavior(String value) {
        return Set.of("idle", "walk", "gallop", "alert", "rest", "sniff", "look", "dawn_step",
                "howl", "pounce", "idle_float", "glide", "flap_up", "turn_left", "turn_right",
                "dive", "land", "juvenile_idle", "juvenile_swim").contains(value);
    }

    private static String defaultBehavior(String species) {
        if (SKYRAY_CALF.equals(species)) return "juvenile_idle";
        if (SKYRAY.equals(species)) return "idle_float";
        return "idle";
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("aetherium.bestiary.admin")) {
            sender.sendMessage("§cNo tienes permiso.");
            return true;
        }
        if (args.length == 0 || "info".equalsIgnoreCase(args[0])) {
            sender.sendMessage("§dAetherium Bestiary Runtime §7| canales: entity_species, entity_behavior");
            sender.sendMessage("§7Vanilla remasters: capas Fabric locales; Skyray: identidad Paper sincronizada.");
            return true;
        }
        if (!"spawn".equalsIgnoreCase(args[0]) || args.length < 2) {
            sender.sendMessage("§e/abestiary spawn <skyray|calf> [jugador] | /abestiary info");
            return true;
        }
        Player target = args.length >= 3 ? Bukkit.getPlayerExact(args[2])
                : (sender instanceof Player player ? player : null);
        if (target == null) {
            sender.sendMessage("§cIndica un jugador conectado: /abestiary spawn skyray <jugador>");
            return true;
        }
        String kind = args[1].toLowerCase();
        Location at = target.getLocation().clone().add(1.5, 0.2, 0.0);
        Entity entity;
        String species;
        String behavior;
        if ("skyray".equals(kind)) {
            entity = target.getWorld().spawnEntity(at, EntityType.ALLAY);
            species = SKYRAY;
            behavior = "idle_float";
        } else if ("calf".equals(kind)) {
            entity = target.getWorld().spawnEntity(at, EntityType.BAT);
            species = SKYRAY_CALF;
            behavior = "juvenile_idle";
        } else {
            sender.sendMessage("§cTipo no válido. Usa skyray o calf.");
            return true;
        }
        if (entity instanceof LivingEntity living) {
            living.setAI(false);
            living.setInvulnerable(true);
            living.setSilent(true);
            living.setRemoveWhenFarAway(false);
            living.setCustomName("§b" + ("skyray".equals(kind) ? "Skyray — Mantarraya Celeste" : "Cría de Skyray"));
            living.setCustomNameVisible(true);
            living.setGravity(false);
        }
        tagVisualEntity(entity, species, behavior);
        sender.sendMessage("§aEntidad visual creada: §f" + species + " §7(UUID " + entity.getUniqueId() + ")");
        return true;
    }
}
