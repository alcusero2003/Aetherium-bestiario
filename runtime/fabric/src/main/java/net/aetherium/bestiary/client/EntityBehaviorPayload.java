package net.aetherium.bestiary.client;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

/** Server-authoritative animation state for a tracked bestiary entity. */
public record EntityBehaviorPayload(String entityUuid, String behaviorState) implements CustomPayload {
    public static final Id<EntityBehaviorPayload> ID =
            new Id<>(Identifier.of("aetherium", "entity_state"));

    public static final PacketCodec<RegistryByteBuf, EntityBehaviorPayload> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.STRING, EntityBehaviorPayload::entityUuid,
                    PacketCodecs.STRING, EntityBehaviorPayload::behaviorState,
                    EntityBehaviorPayload::new
            );

    public UUID parsedUuid() {
        return UUID.fromString(entityUuid);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
