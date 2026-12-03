package net.aetherium.bestiary;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fox;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class SpeciesPilot {
    public static final String SPECIES_ID = "aetherium:jade_whisperfox";
    public static final String DISPLAY_NAME = "Zorrito Susurrante de Jade";
    public static final int LEVEL = 4;
    public static final double MAX_HEALTH = 28.0;

    private final NamespacedKey speciesKey;
    private final NamespacedKey versionKey;

    public SpeciesPilot(Plugin plugin) {
        this.speciesKey = new NamespacedKey(plugin, "species_id");
        this.versionKey = new NamespacedKey(plugin, "pilot_version");
    }

    public void mark(Fox fox) {
        fox.getPersistentDataContainer().set(speciesKey, PersistentDataType.STRING, SPECIES_ID);
        fox.getPersistentDataContainer().set(versionKey, PersistentDataType.INTEGER, 1);
    }

    public boolean isPilot(Entity entity) {
        return entity instanceof Fox fox
                && SPECIES_ID.equals(fox.getPersistentDataContainer()
                .get(speciesKey, PersistentDataType.STRING));
    }

    public String getSpeciesId(Entity entity) {
        if (!(entity instanceof Fox fox)) return null;
        return fox.getPersistentDataContainer().get(speciesKey, PersistentDataType.STRING);
    }
}
