package net.aetherium.bestiary;

import org.bukkit.Bukkit;
import org.bukkit.Input;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Allay;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/** Paper-authoritative flight controller for adult Skyray. The calf is never mountable. */
public final class SkyrayFlightController implements Listener {
    public static final double MAX_ENERGY = 100.0;
    public static final double CRUISE_SPEED = 0.62;
    public static final double BOOST_SPEED = 0.88;
    public static final double ASCEND_SPEED = 0.34;
    public static final double DESCEND_SPEED = -0.34;
    public static final double MOVE_DRAIN = 0.28;
    public static final double ASCEND_DRAIN = 0.62;
    public static final double BOOST_DRAIN = 0.42;
    public static final double IDLE_REGEN = 0.24;

    private final Plugin plugin;
    private final SkyrayPilot pilot;
    private final NamespacedKey energyKey;
    private final BiConsumer<Allay, String> behaviorSink;
    private final Map<UUID, RiderInput> inputs = new ConcurrentHashMap<>();
    private final Map<UUID, FlightState> states = new ConcurrentHashMap<>();
    private BukkitTask ticker;

    public SkyrayFlightController(Plugin plugin, SkyrayPilot pilot,
                                  BiConsumer<Allay, String> behaviorSink) {
        this.plugin = plugin;
        this.pilot = pilot;
        this.behaviorSink = behaviorSink;
        this.energyKey = new NamespacedKey(plugin, "skyray_flight_energy");
    }

    public void start() {
        if (ticker == null) ticker = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
    }

    public void stop() {
        if (ticker != null) ticker.cancel();
        ticker = null;
        states.values().forEach(this::persist);
        states.clear();
        inputs.clear();
    }

    public void register(Allay ray) {
        if (!pilot.isAdult(ray)) return;
        double saved = ray.getPersistentDataContainer().getOrDefault(
                energyKey, PersistentDataType.DOUBLE, MAX_ENERGY);
        double energy = Double.isFinite(saved) ? Math.max(0.0, Math.min(MAX_ENERGY, saved)) : MAX_ENERGY;
        states.putIfAbsent(ray.getUniqueId(), new FlightState(ray, energy));
    }

    public String currentBehavior(Allay ray) {
        FlightState state = states.get(ray.getUniqueId());
        return state == null ? "idle_float" : state.behavior;
    }

    public double currentEnergy(Allay ray) {
        FlightState state = states.get(ray.getUniqueId());
        return state == null ? ray.getPersistentDataContainer().getOrDefault(
                energyKey, PersistentDataType.DOUBLE, MAX_ENERGY) : state.energy;
    }

    public boolean mount(Allay ray, Player rider) {
        if (!pilot.isAdult(ray) || !ray.isValid() || ray.isDead()
                || !pilot.isOwner(ray, rider) || rider.isInsideVehicle()
                || !ray.getPassengers().isEmpty()) return false;
        register(ray);
        ray.setAware(false);
        boolean added = ray.addPassenger(rider);
        if (added) {
            RiderInput input = snapshot(rider.getCurrentInput());
            inputs.put(rider.getUniqueId(), input);
            FlightState state = states.get(ray.getUniqueId());
            state.riderId = rider.getUniqueId();
            publish(ray, state, "idle_float");
        }
        return added;
    }

    @EventHandler
    public void onInput(PlayerInputEvent event) {
        Player player = event.getPlayer();
        if (player.getVehicle() instanceof Allay ray && pilot.isAdult(ray)) {
            inputs.put(player.getUniqueId(), snapshot(event.getInput()));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID riderId = event.getPlayer().getUniqueId();
        inputs.remove(riderId);
        for (FlightState state : states.values()) {
            if (riderId.equals(state.riderId)) {
                persist(state);
                state.riderId = null;
            }
        }
    }

    private void tick() {
        for (Map.Entry<UUID, FlightState> entry : states.entrySet()) {
            FlightState state = entry.getValue();
            Allay ray = state.ray;
            if (!ray.isValid() || ray.isDead() || !pilot.isAdult(ray)) {
                persist(state);
                states.remove(entry.getKey());
                continue;
            }
            if (--state.persistTicks <= 0) {
                persist(state);
                state.persistTicks = 20;
            }

            Player rider = ray.getPassengers().stream()
                    .filter(Player.class::isInstance).map(Player.class::cast).findFirst().orElse(null);
            if (rider == null || !rider.isOnline()) {
                if (state.riderId != null) inputs.remove(state.riderId);
                state.riderId = null;
                Vector velocity = ray.getVelocity();
                ray.setVelocity(new Vector(velocity.getX() * 0.72, velocity.getY() * 0.72,
                        velocity.getZ() * 0.72));
                state.energy = Math.min(MAX_ENERGY, state.energy + IDLE_REGEN);
                publish(ray, state, "idle_float");
                continue;
            }

            ray.setAware(false);
            RiderInput input = inputs.getOrDefault(rider.getUniqueId(), RiderInput.NONE);
            ray.setRotation(rider.getLocation().getYaw(), 0.0f);

            boolean propulsionAvailable = state.energy > 0.0;
            boolean horizontal = propulsionAvailable && (input.forward || input.left || input.right);
            boolean boosting = propulsionAvailable && input.sprint && input.forward && state.energy > 1.0;
            boolean ascending = input.jump && state.energy > 0.5;
            // S descends; Shift remains Minecraft's normal dismount key.
            boolean descending = input.backward || state.energy <= 0.5;
            double speed = boosting ? BOOST_SPEED : CRUISE_SPEED;
            Vector velocity = flightVelocity(rider.getLocation().getYaw(),
                    propulsionAvailable && input.forward, false,
                    propulsionAvailable && input.left, propulsionAvailable && input.right,
                    ascending, descending, propulsionAvailable ? speed : 0.0, ray.getVelocity());
            ray.setVelocity(velocity);

            if (horizontal || ascending || boosting) {
                double drain = (horizontal ? MOVE_DRAIN : 0.0)
                        + (ascending ? ASCEND_DRAIN : 0.0)
                        + (boosting ? BOOST_DRAIN : 0.0);
                state.energy = Math.max(0.0, state.energy - drain);
            } else {
                double regeneration = descending ? 0.12 : IDLE_REGEN;
                state.energy = Math.min(MAX_ENERGY, state.energy + regeneration);
            }

            if (state.actionbarTicks-- <= 0) {
                rider.sendActionBar("§bSkyray §8• §fEnergía de vuelo: §3" + Math.round(state.energy) + "%");
                state.actionbarTicks = 10;
            }

            String next = ascending ? "flap_up" : descending ? "dive"
                    : horizontal ? (input.left ? "turn_left" : input.right ? "turn_right" : "glide")
                    : "idle_float";
            publish(ray, state, next);
            if (state.energy <= 0.5 && !state.emptyNoticeSent) {
                rider.sendMessage("§bSkyray §8» §fEnergía agotada: planea o desciende para recuperarla.");
                state.emptyNoticeSent = true;
            } else if (state.energy > 20.0) {
                state.emptyNoticeSent = false;
            }
        }
    }

    static Vector flightVelocity(float yaw, boolean forward, boolean backward,
                                 boolean left, boolean right, boolean ascend,
                                 boolean descend, double horizontalSpeed, Vector previous) {
        double radians = Math.toRadians(yaw);
        Vector forwardVector = new Vector(-Math.sin(radians), 0, Math.cos(radians));
        Vector rightVector = new Vector(-Math.cos(radians), 0, -Math.sin(radians));
        Vector horizontal = new Vector(0, 0, 0);
        if (forward) horizontal.add(forwardVector);
        if (backward) horizontal.subtract(forwardVector);
        if (right) horizontal.add(rightVector);
        if (left) horizontal.subtract(rightVector);
        if (horizontal.lengthSquared() > 1.0) horizontal.normalize();
        horizontal.multiply(horizontalSpeed);

        double vertical = ascend ? ASCEND_SPEED : descend ? DESCEND_SPEED : previous.getY() * 0.55;
        vertical = Math.max(-0.48, Math.min(0.48, vertical));
        return new Vector(horizontal.getX(), vertical, horizontal.getZ());
    }

    private static RiderInput snapshot(Input input) {
        return new RiderInput(input.isForward(), input.isBackward(), input.isLeft(),
                input.isRight(), input.isJump(), input.isSprint());
    }

    private void persist(FlightState state) {
        state.ray.getPersistentDataContainer().set(energyKey, PersistentDataType.DOUBLE,
                Math.max(0.0, Math.min(MAX_ENERGY, state.energy)));
    }

    private void publish(Allay ray, FlightState state, String next) {
        if (next.equals(state.behavior)) return;
        state.behavior = next;
        behaviorSink.accept(ray, next);
    }

    private static final class RiderInput {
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

    private static final class FlightState {
        final Allay ray;
        double energy;
        int persistTicks = 20;
        int actionbarTicks;
        boolean emptyNoticeSent;
        UUID riderId;
        String behavior = "idle_float";

        FlightState(Allay ray, double energy) {
            this.ray = ray;
            this.energy = energy;
        }
    }
}
