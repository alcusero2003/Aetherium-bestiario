package net.aetherium.bestiary;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.attribute.Attribute;
import org.bukkit.DyeColor;

public final class UmbrafangPilot {
    public static final String SPECIES_ID = "aetherium:umbrafang";
    public static final String DISPLAY_NAME = "Umbrafang, Lobo de Eclipse";
    public static final int LEVEL = 22;
    public static final double MAX_HEALTH = 120.0;
    public static final double MOVEMENT_SPEED = 0.36;

    private final NamespacedKey speciesKey;
    private final NamespacedKey versionKey;

    public UmbrafangPilot(Plugin plugin) {
        speciesKey = new NamespacedKey(plugin, "species_id");
        versionKey = new NamespacedKey(plugin, "umbrafang_version");
    }

    public Wolf spawn(Location requested, Player owner) {
        if (requested.getWorld() == null) return null;
        Location safe = requested.getWorld().getHighestBlockAt(requested).getLocation().add(0.5, 1.0, 0.5);
        return safe.getWorld().spawn(safe, Wolf.class, wolf -> {
            wolf.setAdult();
            wolf.setTamed(true);
            wolf.setOwner(owner);
            wolf.setCollarColor(DyeColor.PURPLE);
            wolf.setPersistent(true);
            wolf.setRemoveWhenFarAway(false);
            wolf.setCustomName(DISPLAY_NAME);
            wolf.setCustomNameVisible(true);
            wolf.setAware(true);
            wolf.setSitting(false);
            wolf.getAttribute(Attribute.MAX_HEALTH).setBaseValue(MAX_HEALTH);
            wolf.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(MOVEMENT_SPEED);
            wolf.setHealth(MAX_HEALTH);
            wolf.getPersistentDataContainer().set(speciesKey, PersistentDataType.STRING, SPECIES_ID);
            wolf.getPersistentDataContainer().set(versionKey, PersistentDataType.INTEGER, 1);
        });
    }

    public boolean isPilot(Entity entity) {
        return entity instanceof Wolf wolf && SPECIES_ID.equals(
                wolf.getPersistentDataContainer().get(speciesKey, PersistentDataType.STRING));
    }
}
