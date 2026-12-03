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
        String path = "players." + playerId + ".species." + speciesId.replace(':', '.');
        if (data.getBoolean(path, false)) return false;
        data.set(path, true);
        try {
            data.save(file);
            return true;
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not persist EONARIS discovery: " + exception.getMessage());
            data.set(path, false);
            return false;
        }
    }
}
