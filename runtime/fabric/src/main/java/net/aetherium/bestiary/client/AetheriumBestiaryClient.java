package net.aetherium.bestiary.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.entity.EntityType;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class AetheriumBestiaryClient implements ClientModInitializer {
    static final String JADE_WHISPERFOX = "aetherium:jade_whisperfox";
    static final ConcurrentMap<UUID, String> ENTITY_SPECIES = new ConcurrentHashMap<>();
    static final ConcurrentMap<UUID, String> ENTITY_BEHAVIOR = new ConcurrentHashMap<>();

    @Override
    public void onInitializeClient() {
        PayloadTypeRegistry.playS2C().register(EonarisEvidencePayload.ID, EonarisEvidencePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(EntitySpeciesPayload.ID, EntitySpeciesPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(EntityBehaviorPayload.ID, EntityBehaviorPayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(EonarisEvidencePayload.ID, (payload, context) -> {
            if (!isSafeIdentifier(payload.speciesId()) || !isSafeIdentifier(payload.evidenceId())) return;
            context.client().execute(() ->
                    context.client().setScreen(new EonarisEvidenceScreen(payload.speciesId(), payload.evidenceId()))
            );
        });

        ClientPlayNetworking.registerGlobalReceiver(EntitySpeciesPayload.ID, (payload, context) -> {
            if (payload.entityUuid() == null || payload.entityUuid().length() > 36
                    || !JADE_WHISPERFOX.equals(payload.speciesId())) return;
            try {
                UUID entityUuid = payload.parsedUuid();
                context.client().execute(() -> ENTITY_SPECIES.put(entityUuid, payload.speciesId()));
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed identity packets rather than interrupting the client network thread.
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(EntityBehaviorPayload.ID, (payload, context) -> {
            if (payload.entityUuid() == null || payload.entityUuid().length() > 36
                    || !isSafeBehavior(payload.behaviorState())) return;
            try {
                UUID entityUuid = payload.parsedUuid();
                context.client().execute(() -> ENTITY_BEHAVIOR.put(entityUuid, payload.behaviorState()));
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed state packets.
            }
        });

        ClientEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
            ENTITY_SPECIES.remove(entity.getUuid());
            ENTITY_BEHAVIOR.remove(entity.getUuid());
        });

        EntityRendererRegistry.register(EntityType.FOX, JadeWhisperfoxRenderer::new);
    }

    private static boolean isSafeBehavior(String value) {
        return "idle".equals(value) || "walk".equals(value) || "alert".equals(value)
                || "rest".equals(value) || "sniff".equals(value);
    }

    private static boolean isSafeIdentifier(String value) {
        return value != null && value.length() <= 128 && value.matches("[a-z0-9_.:-]+");
    }
}
