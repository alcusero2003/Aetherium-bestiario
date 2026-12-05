package net.aetherium.bestiary;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class CodexDiscoveryStore {
    private final JavaPlugin plugin;
    private final File file;
    private YamlConfiguration data;

    public CodexDiscoveryStore(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "discoveries.yml");
        load();
    }

    private void load() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data directory.");
        }
        this.data = YamlConfiguration.loadConfiguration(file);
    }

    public boolean recordFirstObservation(UUID playerId, String speciesId) {
        String path = speciesPath(playerId, speciesId);
        if (path == null || data.getBoolean(path, false)
                || data.getBoolean(path + ".discovered", false)) return false;
        data.set(path + ".discovered", true);
        return saveOrRollback(path + ".discovered");
    }

    /**
     * Persists a distinct field observation once per player and species.
     * Repeated pickups or duplicate plugin events cannot farm or spam EÓNARIS.
     */
    public boolean recordEvidence(UUID playerId, String speciesId, String evidenceId) {
        String species = speciesPath(playerId, speciesId);
        if (species == null || evidenceId == null
                || !evidenceId.matches("[a-z0-9_.-]{1,64}")) return false;

        String path = species + ".evidence." + evidenceId;
        if (data.getBoolean(path, false)) return false;
        data.set(path, true);
        return saveOrRollback(path);
    }

    public boolean hasObservation(UUID playerId, String speciesId) {
        String path = speciesPath(playerId, speciesId);
        return path != null && data.getBoolean(path + ".discovered", false);
    }

    public java.util.Set<String> evidenceIds(UUID playerId, String speciesId) {
        String path = speciesPath(playerId, speciesId);
        if (path == null) return java.util.Set.of();
        return java.util.Collections.unmodifiableSet(
                new java.util.TreeSet<>(data.getConfigurationSection(path + ".evidence") == null
                        ? java.util.Set.of()
                        : data.getConfigurationSection(path + ".evidence").getKeys(false)));
    }

    private String speciesPath(UUID playerId, String speciesId) {
        if (playerId == null || speciesId == null
                || !speciesId.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) return null;
        return "players." + playerId + ".species."
                + speciesId.replace(':', '.').replace('/', '.');
    }

    private boolean saveOrRollback(String path) {
        try {
            data.save(file);
            return true;
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not persist EONARIS progress: " + exception.getMessage());
            data.set(path, false);
            return false;
        }
    }
}
