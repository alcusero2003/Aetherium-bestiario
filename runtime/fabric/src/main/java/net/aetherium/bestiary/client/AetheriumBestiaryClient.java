package net.aetherium.bestiary.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

public final class AetheriumBestiaryClient implements ModInitializer, ClientModInitializer {
    @Override
    public void onInitialize() {
        // Register the same S2C payload type on both ends before the receiver is attached.
        PayloadTypeRegistry.playS2C().register(EonarisEvidencePayload.ID, EonarisEvidencePayload.CODEC);
    }

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(EonarisEvidencePayload.ID, (payload, context) -> {
            if (!isSafeIdentifier(payload.speciesId()) || !isSafeIdentifier(payload.evidenceId())) return;
            context.client().execute(() ->
                    context.client().setScreen(new EonarisEvidenceScreen(payload.speciesId(), payload.evidenceId()))
            );
        });
    }

    private static boolean isSafeIdentifier(String value) {
        return value != null && value.length() <= 128
                && value.matches("[a-z0-9_.:-]+");
    }
}
