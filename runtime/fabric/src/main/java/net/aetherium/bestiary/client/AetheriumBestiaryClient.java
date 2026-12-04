package net.aetherium.bestiary.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.entity.EntityType;

public final class AetheriumBestiaryClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PayloadTypeRegistry.playS2C().register(EonarisEvidencePayload.ID, EonarisEvidencePayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(EonarisEvidencePayload.ID, (payload, context) -> {
            if (!isSafeIdentifier(payload.speciesId()) || !isSafeIdentifier(payload.evidenceId())) return;
            context.client().execute(() ->
                    context.client().setScreen(new EonarisEvidenceScreen(payload.speciesId(), payload.evidenceId()))
            );
        });

        // Paper owns the Fox entity and its AI; Fabric replaces only its client renderer.
        EntityRendererRegistry.register(EntityType.FOX, JadeWhisperfoxRenderer::new);
    }

    private static boolean isSafeIdentifier(String value) {
        return value != null && value.length() <= 128 && value.matches("[a-z0-9_.:-]+");
    }
}
