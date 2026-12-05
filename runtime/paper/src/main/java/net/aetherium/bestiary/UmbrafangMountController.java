package net.aetherium.bestiary;

import org.bukkit.Bukkit;
import org.bukkit.Input;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * Paper-authoritative riding controls for the Umbrafang pilot.
 * Fabric receives semantic animation states only; it never drives movement.
 */
public final class UmbrafangMountController implements Listener {
    public static final double MAX_STAMINA = 100.0;
    public static final double WALK_SPEED = 0.38;
    public static final double SPRINT_SPEED = 0.56;
    public static final double BACKWARD_SPEED = 0.22;
    public static final double JUMP_VELOCITY = 0.68;
    public static final double JUMP_STAMINA_COST = 18.0;
    public static final double SPRINT_DRAIN_PER_TICK = 0.72;
    public static final double REGEN_PER_TICK = 0.42;
    public static final int JUMP_COOLDOWN_TICKS = 14;
    public static final int HOWL_DURATION_TICKS = 24;
    public static final int HOWL_COOLDOWN_TICKS = 100;

    private final Plugin plugin;
    private final UmbrafangPilot pilot;
    private final NamespacedKey staminaKey;
    private final BiConsumer<Wolf, String> behaviorSink;
    private final Map<UUID, RiderInput> inputs = new ConcurrentHashMap<>();
    private final Map<UUID, MountState> mounts = new ConcurrentHashMap<>();
    private BukkitTask ticker;

    public UmbrafangMountController(Plugin plugin, UmbrafangPilot pilot,
                                    BiConsumer<Wolf, String> behaviorSink) {
        this.plugin = plugin;
        this.pilot = pilot;
        this.staminaKey = new NamespacedKey(plugin, "umbrafang_stamina");
        this.behaviorSink = behaviorSink;
    }

    public void startTicker() {
        if (ticker != null) return;
        ticker = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
    }

    public void stop() {
        if (ticker != null) ticker.cancel();
        ticker = null;
        mounts.values().forEach(this::persist);
        mounts.clear();
        inputs.clear();
    }

    public void register(Wolf wolf) {
        if (!pilot.isPilot(wolf)) return;
        double stored = wolf.getPersistentDataContainer().getOrDefault(
                staminaKey, PersistentDataType.DOUBLE, MAX_STAMINA);
        double stamina = Double.isFinite(stored) ? Math.max(0.0, Math.min(MAX_STAMINA, stored)) : MAX_STAMINA;
        mounts.putIfAbsent(wolf.getUniqueId(), new MountState(wolf, stamina));
    }

    public String currentBehavior(Wolf wolf) {
        MountState state = mounts.get(wolf.getUniqueId());
        return state == null ? "idle" : state.behavior;
    }

    public boolean mount(Wolf wolf, Player rider) {
        if (!pilot.isPilot(wolf) || !wolf.isValid() || wolf.isDead()) return false;
        if (wolf.getOwner() == null || !wolf.getOwner().getUniqueId().equals(rider.getUniqueId())) return false;
        if (!wolf.getPassengers().isEmpty() || rider.isInsideVehicle()) return false;
        register(wolf);
        wolf.setSitting(false);
        wolf.setAware(false);
        boolean added = wolf.addPassenger(rider);
        if (added) {
            MountState state = mounts.get(wolf.getUniqueId());
            state.riderId = rider.getUniqueId();
            RiderInput currentInput = snapshot(rider.getCurrentInput());
            state.jumpWasDown = currentInput.jump;
            inputs.put(rider.getUniqueId(), currentInput);
            behaviorSink.accept(wolf, "idle");
        }
        return added;
    }

    public boolean howl(Wolf wolf, Player rider) {
        if (!pilot.isPilot(wolf) || !wolf.isValid() || wolf.isDead()) return false;
        if (!wolf.getPassengers().contains(rider) || wolf.getOwner() == null
                || !wolf.getOwner().getUniqueId().equals(rider.getUniqueId())) return false;
        MountState state = mounts.get(wolf.getUniqueId());
        if (state == null || state.howlCooldown > 0) return false;
        state.howlTicks = HOWL_DURATION_TICKS;
        state.howlCooldown = HOWL_COOLDOWN_TICKS;
        publishBehavior(wolf, state, "howl");
        return true;
    }

    @EventHandler
    public void onPlayerInput(PlayerInputEvent event) {
        Player player = event.getPlayer();
        Entity vehicle = player.getVehicle();
        if (!(vehicle instanceof Wolf wolf) || !pilot.isPilot(wolf)) return;
        inputs.put(player.getUniqueId(), snapshot(event.getInput()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        inputs.remove(event.getPlayer().getUniqueId());
    }

    private void tick() {
        for (Map.Entry<UUID, MountState> entry : mounts.entrySet()) {
            Wolf wolf = entry.getValue().wolf;
            if (!wolf.isValid() || wolf.isDead() || !pilot.isPilot(wolf)) {
                persist(entry.getValue());
                mounts.remove(entry.getKey());
                continue;
            }
            MountState state = entry.getValue();
            if (--state.persistTicks <= 0) {
                persist(state);
                state.persistTicks = 20;
            }
            Player rider = wolf.getPassengers().stream()
                    .filter(Player.class::isInstance).map(Player.class::cast).findFirst().orElse(null);
            if (rider == null || !rider.isOnline()) {
                if (entry.getValue().riderId != null) inputs.remove(entry.getValue().riderId);
                entry.getValue().riderId = null;
                wolf.setAware(true);
                double autonomousSpeed = wolf.getVelocity().setY(0).lengthSquared();
                String autonomousState = autonomousSpeed > 0.045 ? "gallop"
                        : autonomousSpeed > 0.0025 ? "walk" : "idle";
                publishBehavior(wolf, entry.getValue(), autonomousState);
                continue;
            }

            wolf.setAware(false);
            wolf.setSitting(false);
            if (state.howlCooldown > 0) state.howlCooldown--;
            RiderInput input = inputs.getOrDefault(rider.getUniqueId(), RiderInput.NONE);
            wolf.setRotation(rider.getLocation().getYaw(), 0.0f);

            Vector direction = movementDirection(rider.getLocation().getYaw(), input);
            boolean moving = direction.lengthSquared() > 0.001;
            boolean sprinting = moving && input.sprint && input.forward && state.stamina > 1.0;
            double speed = sprinting ? SPRINT_SPEED : input.backward ? BACKWARD_SPEED : WALK_SPEED;

            Vector oldVelocity = wolf.getVelocity();
            if (moving) {
                direction.normalize().multiply(speed);
                wolf.setVelocity(new Vector(direction.getX(), oldVelocity.getY(), direction.getZ()));
            } else {
                wolf.setVelocity(new Vector(oldVelocity.getX() * 0.55, oldVelocity.getY(),
                        oldVelocity.getZ() * 0.55));
            }

            if (sprinting) {
                state.stamina = Math.max(0.0, state.stamina - SPRINT_DRAIN_PER_TICK);
            } else {
                state.stamina = Math.min(MAX_STAMINA, state.stamina + REGEN_PER_TICK);
            }
            if (state.actionbarTicks <= 0) {
                rider.sendActionBar("§5Umbrafang §8• §fEnergía: §d" + Math.round(state.stamina) + "%");
                state.actionbarTicks = 10;
            } else {
                state.actionbarTicks--;
            }

            boolean jumpPressed = input.jump && !state.jumpWasDown;
            state.jumpWasDown = input.jump;
            if (jumpPressed && wolf.isOnGround() && state.jumpCooldown == 0
                    && state.stamina >= JUMP_STAMINA_COST) {
                Vector leap = wolf.getVelocity();
                if (moving) leap.add(direction.clone().normalize().multiply(0.18));
                wolf.setVelocity(leap.setY(JUMP_VELOCITY));
                state.stamina -= JUMP_STAMINA_COST;
                state.jumpCooldown = JUMP_COOLDOWN_TICKS;
                publishBehavior(wolf, state, "pounce");
            } else if (state.jumpCooldown > 0) {
                state.jumpCooldown--;
            }

            if (state.howlTicks > 0) {
                state.howlTicks--;
                publishBehavior(wolf, state, "howl");
            } else if (state.jumpCooldown == 0 || !input.jump) {
                String next = sprinting ? "gallop" : moving ? "walk" : "idle";
                publishBehavior(wolf, state, next);
            }
        }
    }

    private static RiderInput snapshot(Input input) {
        return new RiderInput(input.isForward(), input.isBackward(), input.isLeft(), input.isRight(),
                input.isJump(), input.isSprint());
    }

    private void persist(MountState state) {
        state.wolf.getPersistentDataContainer().set(
                staminaKey, PersistentDataType.DOUBLE, Math.max(0.0, Math.min(MAX_STAMINA, state.stamina)));
    }

    private void publishBehavior(Wolf wolf, MountState state, String next) {
        if (next.equals(state.behavior)) return;
        state.behavior = next;
        behaviorSink.accept(wolf, next);
    }

    static Vector movementDirection(float yaw, RiderInput input) {
        double radians = Math.toRadians(yaw);
        Vector forward = new Vector(-Math.sin(radians), 0, Math.cos(radians));
        Vector right = new Vector(-Math.cos(radians), 0, -Math.sin(radians));
        Vector result = new Vector(0, 0, 0);
        if (input.forward) result.add(forward);
        if (input.backward) result.subtract(forward);
        if (input.right) result.add(right);
        if (input.left) result.subtract(right);
        return result;
    }

    static final class RiderInput {
        static final RiderInput NONE = new RiderInput(false, false, false, false, false, false);
        final boolean forward, backward, left, right, jump, sprint;

        RiderInput(boolean forward, boolean backward, boolean left, boolean right,
                   boolean jump, boolean sprint) {
            this.forward = forward;
            this.backward = backward;
            this.left = left;
            this.right = right;
            this.jump = jump;
            this.sprint = sprint;
        }
    }

    private static final class MountState {
        final Wolf wolf;
        double stamina = MAX_STAMINA;
        int jumpCooldown;
        int howlTicks;
        int howlCooldown;
        int actionbarTicks;
        boolean jumpWasDown;
        UUID riderId;
        String behavior = "idle";

        int persistTicks = 20;

        MountState(Wolf wolf, double stamina) {
            this.wolf = wolf;
            this.stamina = stamina;
        }
    }
}
