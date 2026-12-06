package net.aetherium.bestiary.client;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Server-authoritative evidence notification sent by the Paper plugin. */
public record EonarisEvidencePayload(String speciesId, String evidenceId) implements CustomPayload {
    public static final Id<EonarisEvidencePayload> ID =
            new Id<>(Identifier.of("aetherium", "codex_evidence"));

    public static final PacketCodec<RegistryByteBuf, EonarisEvidencePayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.STRING, EonarisEvidencePayload::speciesId,
                    PacketCodecs.STRING, EonarisEvidencePayload::evidenceId,
                    EonarisEvidencePayload::new
            );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
