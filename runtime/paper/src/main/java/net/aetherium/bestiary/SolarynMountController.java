package net.aetherium.bestiary;

import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/** Paper-authoritative Paso del Alba ability. F (swap hand) triggers the dash; Fabric only animates it. */
public final class SolarynMountController implements Listener {
    public static final double MAX_STAMINA = 100.0;
    public static final double COST = 28.0;
    public static final int COOLDOWN_TICKS = 160;
    public static final double DASH_SPEED = 1.18;

    private final Plugin plugin;
    private final SolarynPilot pilot;
    private final NamespacedKey staminaKey;
    private final BiConsumer<Horse, String> behaviorSink;
    private final Map<UUID, MountState> states = new ConcurrentHashMap<>();
    private BukkitTask ticker;

    public SolarynMountController(Plugin plugin, SolarynPilot pilot,
                                  BiConsumer<Horse, String> behaviorSink) {
        this.plugin = plugin;
        this.pilot = pilot;
        this.behaviorSink = behaviorSink;
        this.staminaKey = new NamespacedKey(plugin, "solaryn_stamina");
    }

    public void start() {
        if (ticker == null) ticker = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
    }

    public void stop() {
        if (ticker != null) ticker.cancel();
        ticker = null;
        states.values().forEach(this::persist);
        states.clear();
    }

    public String currentBehavior(Horse horse) {
        MountState state = states.get(horse.getUniqueId());
        return state == null ? "idle" : state.behavior;
    }

    public void register(Horse horse) {
        if (!pilot.isPilot(horse)) return;
        double saved = horse.getPersistentDataContainer().getOrDefault(
                staminaKey, PersistentDataType.DOUBLE, MAX_STAMINA);
        double stamina = Double.isFinite(saved) ? Math.max(0.0, Math.min(MAX_STAMINA, saved)) : MAX_STAMINA;
        states.putIfAbsent(horse.getUniqueId(), new MountState(horse, stamina));
    }

    @EventHandler
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (!(player.getVehicle() instanceof Horse horse) || !pilot.isPilot(horse)) return;
        event.setCancelled(true);
        register(horse);
        MountState state = states.get(horse.getUniqueId());
        if (!canActivate(isOwnerRiding(horse, player), horse.isOnGround(),
                state.cooldown, state.stamina)) {
            player.sendActionBar("§6Solaryn §8• §fPaso del Alba no disponible §7("
                    + Math.max(0, state.cooldown / 20) + "s · " + Math.round(state.stamina) + "%)");
            return;
        }

        horse.setVelocity(dashVelocity(player.getLocation().getYaw(), horse.getVelocity()));
        state.stamina -= COST;
        state.cooldown = COOLDOWN_TICKS;
        persist(state); // Commit the energy cost immediately, not only on the periodic save.
        state.effectTicks = 18;
        publish(horse, state, "dawn_step");
        horse.getWorld().spawnParticle(Particle.END_ROD,
                horse.getLocation().add(0, 0.65, 0), 22, 0.45, 0.25, 0.45, 0.025);
        horse.getWorld().spawnParticle(Particle.FLAME,
                horse.getLocation().add(0, 0.15, 0), 12, 0.3, 0.08, 0.3, 0.01);
        horse.getWorld().playSound(horse.getLocation(), Sound.ENTITY_HORSE_GALLOP, 0.9f, 1.45f);
        player.sendActionBar("§6✦ Paso del Alba §8• §fEnergía: §e" + Math.round(state.stamina) + "%");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        // The horse retains its stamina in PDC; rider state is not cached.
    }

    private void tick() {
        for (MountState state : states.values()) {
            Horse horse = state.horse;
            if (!horse.isValid() || horse.isDead() || !pilot.isPilot(horse)) {
                persist(state);
                states.remove(horse.getUniqueId());
                continue;
            }
            if (--state.persistTicks <= 0) {
                persist(state);
                state.persistTicks = 20;
            }
            if (state.cooldown > 0) state.cooldown--;
            if (state.effectTicks > 0) {
                state.effectTicks--;
                if (state.effectTicks == 0) publish(horse, state, "idle");
            }
            if (state.cooldown == 0 && state.stamina < MAX_STAMINA) {
                state.stamina = Math.min(MAX_STAMINA, state.stamina + 0.35);
            }
        }
    }

    static boolean canActivate(boolean ownerRiding, boolean onGround, int cooldown, double stamina) {
        return ownerRiding && onGround && cooldown <= 0
                && Double.isFinite(stamina) && stamina >= COST;
    }

    static Vector dashVelocity(float yaw, Vector currentVelocity) {
        double radians = Math.toRadians(yaw);
        double x = -Math.sin(radians) * DASH_SPEED;
        double z = Math.cos(radians) * DASH_SPEED;
        return new Vector(x, Math.max(0.34, currentVelocity.getY()), z);
    }

    private boolean isOwnerRiding(Horse horse, Player player) {
        return horse.getPassengers().contains(player) && horse.getOwner() != null
                && horse.getOwner().getUniqueId().equals(player.getUniqueId());
    }

    private void persist(MountState state) {
        state.horse.getPersistentDataContainer().set(staminaKey, PersistentDataType.DOUBLE,
                Math.max(0.0, Math.min(MAX_STAMINA, state.stamina)));
    }

    private void publish(Horse horse, MountState state, String behavior) {
        if (behavior.equals(state.behavior)) return;
        state.behavior = behavior;
        behaviorSink.accept(horse, behavior);
    }

    private static final class MountState {
        final Horse horse;
        double stamina;
        int cooldown;
        int effectTicks;
        int persistTicks = 20;
        String behavior = "idle";

        MountState(Horse horse, double stamina) {
            this.horse = horse;
            this.stamina = stamina;
        }
    }
}
