package net.aetherium.bestiary;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpeciesPilotTest {
    @Test
    void pilotIdentityIsStableAndNamespaced() {
        assertEquals("aetherium:jade_whisperfox", SpeciesPilot.SPECIES_ID);
        assertTrue(SpeciesPilot.SPECIES_ID.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"));
    }

    @Test
    void pilotHasPositiveProgressionValues() {
        assertTrue(SpeciesPilot.LEVEL > 0);
        assertTrue(SpeciesPilot.MAX_HEALTH > 0);
        assertEquals("Zorrito Susurrante de Jade", SpeciesPilot.DISPLAY_NAME);
    }


    @Test
    void solarynPilotIdentityAndMountStatsAreStable() {
        assertEquals("aetherium:solaryn", SolarynPilot.SPECIES_ID);
        assertTrue(SolarynPilot.SPECIES_ID.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"));
        assertEquals("Solaryn, Corcel del Alba", SolarynPilot.DISPLAY_NAME);
        assertEquals(12, SolarynPilot.LEVEL);
        assertEquals(180.0, SolarynPilot.MAX_HEALTH);
        assertEquals(0.34, SolarynPilot.MOVEMENT_SPEED);
    }

    @Test
    void solarynDawnStepRequiresOwnerGroundCooldownAndEnoughStamina() {
        assertTrue(SolarynMountController.canActivate(true, true, 0, 28.0));
        assertFalse(SolarynMountController.canActivate(false, true, 0, 100.0));
        assertFalse(SolarynMountController.canActivate(true, false, 0, 100.0));
        assertFalse(SolarynMountController.canActivate(true, true, 1, 100.0));
        assertFalse(SolarynMountController.canActivate(true, true, 0, 27.99));
        assertFalse(SolarynMountController.canActivate(true, true, 0, Double.NaN));
    }

    @Test
    void solarynDawnStepDashFollowsRiderYawAndPreservesSafeVerticalVelocity() {
        var south = SolarynMountController.dashVelocity(0.0f, new org.bukkit.util.Vector(0, -0.2, 0));
        assertEquals(0.0, south.getX(), 1.0E-9);
        assertEquals(1.18, south.getZ(), 1.0E-9);
        assertEquals(0.34, south.getY(), 1.0E-9);

        var west = SolarynMountController.dashVelocity(90.0f, new org.bukkit.util.Vector(0, 0.8, 0));
        assertEquals(-1.18, west.getX(), 1.0E-9);
        assertEquals(0.0, west.getZ(), 1.0E-9);
        assertEquals(0.8, west.getY(), 1.0E-9);
    }

    @Test
    void umbrafangPilotIdentityAndMountStatsAreStable() {
        assertEquals("aetherium:umbrafang", UmbrafangPilot.SPECIES_ID);
        assertTrue(UmbrafangPilot.SPECIES_ID.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"));
        assertEquals("Umbrafang, Lobo de Eclipse", UmbrafangPilot.DISPLAY_NAME);
        assertEquals(22, UmbrafangPilot.LEVEL);
        assertEquals(120.0, UmbrafangPilot.MAX_HEALTH);
        assertEquals(0.36, UmbrafangPilot.MOVEMENT_SPEED);
    }

    @Test
    void umbrafangMountHasBalancedMovementAndStaminaValues() {
        assertEquals(100.0, UmbrafangMountController.MAX_STAMINA);
        assertTrue(UmbrafangMountController.SPRINT_SPEED > UmbrafangMountController.WALK_SPEED);
        assertTrue(UmbrafangMountController.WALK_SPEED > UmbrafangMountController.BACKWARD_SPEED);
        assertTrue(UmbrafangMountController.JUMP_STAMINA_COST > 0.0);
        assertTrue(UmbrafangMountController.JUMP_COOLDOWN_TICKS > 0);
        assertTrue(UmbrafangMountController.HOWL_DURATION_TICKS > 0);
        assertTrue(UmbrafangMountController.HOWL_COOLDOWN_TICKS
                > UmbrafangMountController.HOWL_DURATION_TICKS);
    }

    @Test
    void umbrafangForwardInputFollowsRiderYaw() {
        var forwardSouth = UmbrafangMountController.movementDirection(0.0f,
                new UmbrafangMountController.RiderInput(true, false, false, false, false, false));
        assertEquals(0.0, forwardSouth.getX(), 1.0E-9);
        assertEquals(1.0, forwardSouth.getZ(), 1.0E-9);

        var forwardWest = UmbrafangMountController.movementDirection(90.0f,
                new UmbrafangMountController.RiderInput(true, false, false, false, false, false));
        assertEquals(-1.0, forwardWest.getX(), 1.0E-9);
        assertEquals(0.0, forwardWest.getZ(), 1.0E-9);
    }

    @Test
    void umbrafangDiagonalInputCombinesForwardAndStrafe() {
        var diagonal = UmbrafangMountController.movementDirection(0.0f,
                new UmbrafangMountController.RiderInput(true, false, false, true, false, false));
        assertEquals(-1.0, diagonal.getX(), 1.0E-9);
        assertEquals(1.0, diagonal.getZ(), 1.0E-9);
    }

    @Test
    void forageCooldownWorksWhenWorldTimeStartsAtZero() {
        assertFalse(BambooForaging.isCooldownActive(0L, 0L, 1_200L));
        assertTrue(BambooForaging.isCooldownActive(40L, 1L, 1_200L));
        assertFalse(BambooForaging.isCooldownActive(1_201L, 1L, 1_200L));
    }

    @Test
    void forageCooldownDoesNotTreatClockRollbackAsActive() {
        assertFalse(BambooForaging.isCooldownActive(10L, 100L, 1_200L));
    }

    @Test
    void unsuccessfulForageSearchUsesShortRetryWindow() {
        assertTrue(BambooForaging.isSearchRetryActive(199L, 1L));
        assertFalse(BambooForaging.isSearchRetryActive(201L, 1L));
        assertFalse(BambooForaging.isSearchRetryActive(10L, 100L));
    }

    @Test
    void foxBehaviorStateUsesServerPriority() {
        assertEquals("rest", AetheriumBestiaryPlugin.resolveBehaviorState(true, true, true));
        assertEquals("alert", AetheriumBestiaryPlugin.resolveBehaviorState(false, true, true));
        assertEquals("sniff", AetheriumBestiaryPlugin.resolveBehaviorState(false, false, true));
        assertEquals("sniff", AetheriumBestiaryPlugin.resolveBehaviorState(false, false, true, true));
        assertEquals("walk", AetheriumBestiaryPlugin.resolveBehaviorState(false, false, false, true));
        assertEquals("idle", AetheriumBestiaryPlugin.resolveBehaviorState(false, false, false));
    }

    @Test
    void behaviorTransitionsMapToDistinctAudioCuesWithoutRepeatingUnchangedState() {
        assertEquals("jade_whisperfox.alert", AetheriumBestiaryPlugin.audioEventForBehaviorTransition("walk", "alert"));
        assertEquals("jade_whisperfox.sniff", AetheriumBestiaryPlugin.audioEventForBehaviorTransition("idle", "sniff"));
        assertEquals("jade_whisperfox.breath", AetheriumBestiaryPlugin.audioEventForBehaviorTransition("walk", "rest"));
        assertNull(AetheriumBestiaryPlugin.audioEventForBehaviorTransition("alert", "alert"));
        assertNull(AetheriumBestiaryPlugin.audioEventForBehaviorTransition("walk", "idle"));
    }

    @Test
    void foxRestsOnlyDuringCalmDaytimeConditions() {
        assertTrue(AetheriumBestiaryPlugin.isQuietDaytime(6_000L, false, true, false));
        assertFalse(AetheriumBestiaryPlugin.isQuietDaytime(18_000L, false, true, false));
        assertFalse(AetheriumBestiaryPlugin.isQuietDaytime(6_000L, true, true, false));
        assertFalse(AetheriumBestiaryPlugin.isQuietDaytime(6_000L, false, false, false));
        assertFalse(AetheriumBestiaryPlugin.isQuietDaytime(6_000L, false, true, true));
    }
}
