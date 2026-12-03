package net.aetherium.bestiary.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.util.Identifier;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

public final class AetheriumBestiaryClient implements ModInitializer, ClientModInitializer {
    public static final Identifier CODEX_EVIDENCE = Identifier.of("aetherium", "codex_evidence");

    @Override
    public void onInitialize() {
        // The server remains authoritative. This client never grants discoveries.
    }

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(CODEX_EVIDENCE, (client, handler, buffer, responseSender) -> {
            byte[] bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            String speciesId;
            String evidenceId;
            try (DataInputStream input = new DataInputStream(new ByteArrayInputStream(bytes))) {
                speciesId = input.readUTF();
                evidenceId = input.readUTF();
            } catch (IOException malformedPayload) {
                return;
            }
            final String receivedSpecies = speciesId;
            final String receivedEvidence = evidenceId;
            client.execute(() -> client.setScreen(new EonarisEvidenceScreen(receivedSpecies, receivedEvidence)));
        });
    }
}
