package net.aetherium.bestiary.client;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

/** Server-authoritative species identity for a tracked entity. */
public record EntitySpeciesPayload(String entityUuid, String speciesId) implements CustomPayload {
    public static final Id<EntitySpeciesPayload> ID =
            new Id<>(Identifier.of("aetherium", "entity_species"));

    public static final PacketCodec<RegistryByteBuf, EntitySpeciesPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.STRING, EntitySpeciesPayload::entityUuid,
                    PacketCodecs.STRING, EntitySpeciesPayload::speciesId,
                    EntitySpeciesPayload::new
            );

    public UUID parsedUuid() {
        return UUID.fromString(entityUuid);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
