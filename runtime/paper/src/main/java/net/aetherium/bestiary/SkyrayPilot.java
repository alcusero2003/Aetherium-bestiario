package net.aetherium.bestiary;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Allay;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/**
 * Safe Paper identity pilot for the Skyray adult and juvenile.
 * This class deliberately does not expose riding or flight until the
 * server-authoritative flight controller is implemented and tested.
 */
public final class SkyrayPilot {
    public static final String ADULT_ID = "aetherium:skyray";
    public static final String CALF_ID = "aetherium:skyray_calf";
    public static final String ADULT_NAME = "Skyray, Mantarraya Celeste";
    public static final String CALF_NAME = "Cría de Skyray";

    private final NamespacedKey speciesKey;
    private final NamespacedKey versionKey;
    private final NamespacedKey ownerKey;

    public SkyrayPilot(Plugin plugin) {
        speciesKey = new NamespacedKey(plugin, "species_id");
        versionKey = new NamespacedKey(plugin, "skyray_version");
        ownerKey = new NamespacedKey(plugin, "skyray_owner");
    }

    public Allay spawnAdult(Location requested) {
        return spawnAdult(requested, null);
    }

    public Allay spawnAdult(Location requested, Player owner) {
        if (requested == null || requested.getWorld() == null) return null;
        Location spawn = requested.clone();
        return spawn.getWorld().spawn(spawn, Allay.class, entity -> {
            entity.setPersistent(true);
            entity.setRemoveWhenFarAway(false);
            entity.setCustomName(ADULT_NAME);
            entity.setCustomNameVisible(true);
            entity.setCanDuplicate(false);
            entity.setCanPickupItems(false);
            entity.setAI(false);
            entity.setGravity(false);
            mark(entity, ADULT_ID);
            if (owner != null) entity.getPersistentDataContainer().set(
                    ownerKey, PersistentDataType.STRING, owner.getUniqueId().toString());
        });
    }

    public Bat spawnCalf(Location requested) {
        if (requested == null || requested.getWorld() == null) return null;
        Location spawn = requested.clone();
        return spawn.getWorld().spawn(spawn, Bat.class, entity -> {
            entity.setPersistent(true);
            entity.setRemoveWhenFarAway(false);
            entity.setCustomName(CALF_NAME);
            entity.setCustomNameVisible(true);
            entity.setAI(false);
            entity.setGravity(false);
            mark(entity, CALF_ID);
        });
    }

    private void mark(Entity entity, String speciesId) {
        entity.getPersistentDataContainer().set(speciesKey, PersistentDataType.STRING, speciesId);
        entity.getPersistentDataContainer().set(versionKey, PersistentDataType.INTEGER, 1);
    }

    public boolean isAdult(Entity entity) {
        return entity instanceof Allay && ADULT_ID.equals(getSpeciesId(entity));
    }

    public boolean isCalf(Entity entity) {
        return entity instanceof Bat && CALF_ID.equals(getSpeciesId(entity));
    }

    public boolean isOwner(Entity entity, Player player) {
        if (!isAdult(entity) || player == null) return false;
        String owner = entity.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING);
        return player.getUniqueId().toString().equals(owner);
    }

    public boolean isPilot(Entity entity) {
        return isAdult(entity) || isCalf(entity);
    }

    public String getSpeciesId(Entity entity) {
        if (entity == null) return null;
        return entity.getPersistentDataContainer().get(speciesKey, PersistentDataType.STRING);
    }
}
