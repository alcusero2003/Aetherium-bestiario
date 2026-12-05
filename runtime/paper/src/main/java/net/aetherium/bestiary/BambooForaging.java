package net.aetherium.bestiary;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Biome;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Fox;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Bounded, interval-based foraging behavior for the Jade Whisperfox.
 * Samples a small number of nearby blocks and never loads a neighboring chunk.
 */
public final class BambooForaging {
    private static final long FORAGE_COOLDOWN_TICKS = 1_200L;
    private static final long SEARCH_RETRY_TICKS = 200L;
    private static final int SAMPLE_COUNT = 12;

    private BambooForaging() {}

    static boolean isCooldownActive(long now, long last, long cooldown) {
        return last > 0L && now >= last && now - last < cooldown;
    }

    static boolean isSearchRetryActive(long now, long lastSearch) {
        return isCooldownActive(now, lastSearch, SEARCH_RETRY_TICKS);
    }

    public static void tryForage(JavaPlugin plugin, Fox fox) {
        if (!fox.isValid() || fox.isDead()) return;
        World world = fox.getWorld();
        Biome biome = world.getBiome(fox.getLocation());
        if (biome != Biome.BAMBOO_JUNGLE && biome != Biome.JUNGLE) return;

        NamespacedKey forageKey = new NamespacedKey(plugin, "jade_fox_last_forage");
        NamespacedKey searchKey = new NamespacedKey(plugin, "jade_fox_last_search");
        long now = world.getFullTime();
        long lastForage = fox.getPersistentDataContainer().getOrDefault(
                forageKey, PersistentDataType.LONG, 0L);
        long lastSearch = fox.getPersistentDataContainer().getOrDefault(
                searchKey, PersistentDataType.LONG, 0L);
        if (isCooldownActive(now, lastForage, FORAGE_COOLDOWN_TICKS)
                || isSearchRetryActive(now, lastSearch)) return;

        Location origin = fox.getLocation();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < SAMPLE_COUNT; i++) {
            int x = origin.getBlockX() + random.nextInt(-3, 4);
            int y = origin.getBlockY() + random.nextInt(-1, 2);
            int z = origin.getBlockZ() + random.nextInt(-3, 4);

            // Avoid accidental chunk loads when the fox is beside an unloaded border.
            if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;

            Block candidate = world.getBlockAt(x, y, z);
            if (candidate.getType() != Material.BAMBOO) continue;

            fox.setInterested(true);
            fox.setCrouching(false);
            org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (fox.isValid() && !fox.isDead()) fox.setInterested(false);
            }, 50L);

            // Store a non-zero sentinel: world time can legitimately be zero on a new world.
            fox.getPersistentDataContainer().set(
                    forageKey, PersistentDataType.LONG, Math.max(1L, now));

            Location seedLocation = candidate.getLocation().add(0.5, 0.15, 0.5);
            world.dropItemNaturally(seedLocation, createJadeBambooSeed(plugin));
            if (plugin instanceof AetheriumBestiaryPlugin bestiary) {
                bestiary.broadcastAudioEvent(fox, "jade_whisperfox.forage");
            }
            // Temporary vanilla cue. Replace only when the original AETHERIUM OGG is integrated.
            world.playSound(seedLocation, org.bukkit.Sound.BLOCK_BAMBOO_HIT, 0.28f, 1.45f);
            return;
        }

        // No bamboo found: back off briefly instead of scanning 12 blocks every routine tick.
        fox.getPersistentDataContainer().set(
                searchKey, PersistentDataType.LONG, Math.max(1L, now));
    }

    private static ItemStack createJadeBambooSeed(JavaPlugin plugin) {
        ItemStack seed = new ItemStack(Material.PAPER);
        ItemMeta meta = seed.getItemMeta();
        if (meta == null) return seed;

        meta.setDisplayName("§aSemilla de Bambú de Jade");
        meta.setLore(List.of(
                "§7Recogida por un Zorrito Susurrante de Jade.",
                "§8Una pequeña memoria de los bosques de Shenzhōu.",
                "§eObjeto de investigación de EÓNARIS"
        ));
        meta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, "jade_bamboo_seed"),
                PersistentDataType.BYTE, (byte) 1);
        seed.setItemMeta(meta);
        return seed;
    }
}
