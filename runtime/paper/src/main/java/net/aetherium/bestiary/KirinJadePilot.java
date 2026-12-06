package net.aetherium.bestiary;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/** Paper-owned spawn identity pilot for the optional Fabric Kirin visuals. */
public final class KirinJadePilot {
    public static final String SPECIES_ID = "aetherium:kirin_jade";
    public static final String DISPLAY_NAME = "Kirin de Jade";
    public static final int LEVEL = 18;
    public static final double MAX_HEALTH = 160.0;
    public static final double MOVEMENT_SPEED = 0.33;

    private final NamespacedKey speciesKey;
    private final NamespacedKey versionKey;

    public KirinJadePilot(Plugin plugin) {
        speciesKey = new NamespacedKey(plugin, "species_id");
        versionKey = new NamespacedKey(plugin, "kirin_jade_version");
    }

    public Horse spawn(Location requested, Player owner) {
        if (requested.getWorld() == null) return null;
        Location safe = requested.getWorld().getHighestBlockAt(requested).getLocation().add(0.5, 1.0, 0.5);
        return safe.getWorld().spawn(safe, Horse.class, horse -> {
            horse.setAdult();
            horse.setTamed(true);
            horse.setOwner(owner);
            horse.setPersistent(true);
            horse.setRemoveWhenFarAway(false);
            horse.setCustomName(DISPLAY_NAME);
            horse.setCustomNameVisible(true);
            horse.setInvulnerable(false);
            horse.getAttribute(Attribute.MAX_HEALTH).setBaseValue(MAX_HEALTH);
            horse.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(MOVEMENT_SPEED);
            horse.setHealth(MAX_HEALTH);
            horse.getInventory().setSaddle(new ItemStack(Material.SADDLE));
            horse.getPersistentDataContainer().set(speciesKey, PersistentDataType.STRING, SPECIES_ID);
            horse.getPersistentDataContainer().set(versionKey, PersistentDataType.INTEGER, 1);
        });
    }

    public boolean isPilot(Entity entity) {
        return entity instanceof Horse horse && SPECIES_ID.equals(
                horse.getPersistentDataContainer().get(speciesKey, PersistentDataType.STRING));
    }
}
