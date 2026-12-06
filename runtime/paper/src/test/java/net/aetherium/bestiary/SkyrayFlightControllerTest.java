package net.aetherium.bestiary;

import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SkyrayFlightControllerTest {
    @Test
    void forwardFlightFollowsRiderYaw() {
        Vector velocity = SkyrayFlightController.flightVelocity(
                0.0f, true, false, false, false, false, false,
                SkyrayFlightController.CRUISE_SPEED, new Vector());
        assertEquals(0.0, velocity.getX(), 1.0E-9);
        assertEquals(SkyrayFlightController.CRUISE_SPEED, velocity.getZ(), 1.0E-9);
    }

    @Test
    void diagonalFlightDoesNotExceedConfiguredSpeed() {
        Vector velocity = SkyrayFlightController.flightVelocity(
                45.0f, true, false, false, true, false, false,
                SkyrayFlightController.BOOST_SPEED, new Vector());
        assertEquals(SkyrayFlightController.BOOST_SPEED,
                velocity.clone().setY(0).length(), 1.0E-9);
    }

    @Test
    void jumpAndSneakControlVerticalFlight() {
        Vector up = SkyrayFlightController.flightVelocity(
                0.0f, false, false, false, false, true, false, 0.0, new Vector());
        Vector down = SkyrayFlightController.flightVelocity(
                0.0f, false, false, false, false, false, true, 0.0, new Vector());
        assertEquals(SkyrayFlightController.ASCEND_SPEED, up.getY(), 1.0E-9);
        assertEquals(SkyrayFlightController.DESCEND_SPEED, down.getY(), 1.0E-9);
    }

    @Test
    void neutralInputDampensVerticalDrift() {
        Vector velocity = SkyrayFlightController.flightVelocity(
                0.0f, false, false, false, false, false, false, 0.0,
                new Vector(0.0, 0.4, 0.0));
        assertEquals(0.22, velocity.getY(), 1.0E-9);
    }
}
