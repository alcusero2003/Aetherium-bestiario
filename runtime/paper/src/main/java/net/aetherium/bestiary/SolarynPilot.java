package net.aetherium.bestiary;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.inventory.ItemStack;

public final class SolarynPilot {
    public static final String SPECIES_ID = "aetherium:solaryn";
    public static final String DISPLAY_NAME = "Solaryn, Corcel del Alba";
    public static final int LEVEL = 12;
    public static final double MAX_HEALTH = 180.0;
    public static final double MOVEMENT_SPEED = 0.34;

    private final NamespacedKey speciesKey;
    private final NamespacedKey versionKey;

    public SolarynPilot(Plugin plugin) {
        speciesKey = new NamespacedKey(plugin, "species_id");
        versionKey = new NamespacedKey(plugin, "solaryn_version");
    }

    public Horse spawn(Location requested, Player owner) {
        if (requested.getWorld() == null) return null;
        Location safe = requested.getWorld().getHighestBlockAt(requested).getLocation().add(0.5, 1.0, 0.5);
        Horse horse = safe.getWorld().spawn(safe, Horse.class, entity -> {
            entity.setAdult();
            entity.setTamed(true);
            entity.setOwner(owner);
            entity.setPersistent(true);
            entity.setRemoveWhenFarAway(false);
            entity.setCustomName(DISPLAY_NAME);
            entity.setCustomNameVisible(true);
            entity.setInvulnerable(false);
            entity.getAttribute(Attribute.MAX_HEALTH).setBaseValue(MAX_HEALTH);
            entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(MOVEMENT_SPEED);
            entity.setHealth(MAX_HEALTH);
            entity.getInventory().setSaddle(new ItemStack(Material.SADDLE));
            entity.getPersistentDataContainer().set(speciesKey, PersistentDataType.STRING, SPECIES_ID);
            entity.getPersistentDataContainer().set(versionKey, PersistentDataType.INTEGER, 1);
        });
        return horse;
    }

    public boolean isPilot(Entity entity) {
        return entity instanceof Horse horse && SPECIES_ID.equals(
                horse.getPersistentDataContainer().get(speciesKey, PersistentDataType.STRING));
    }
}
