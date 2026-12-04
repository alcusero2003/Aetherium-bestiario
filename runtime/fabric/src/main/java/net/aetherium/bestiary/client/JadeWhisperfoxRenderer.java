package net.aetherium.bestiary.client;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.FoxEntityRenderer;
import net.minecraft.client.render.entity.state.FoxEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.FoxEntity;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;

import java.util.UUID;

/** Uses the synced server species ID; ordinary foxes retain the vanilla renderer. */
public final class JadeWhisperfoxRenderer extends FoxEntityRenderer {
    private final GeoReplacedEntityRenderer<FoxEntity, JadeWhisperfoxAnimatable> jadeRenderer;

    public JadeWhisperfoxRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.jadeRenderer = new GeoReplacedEntityRenderer<>(
                context, new JadeWhisperfoxModel(), new JadeWhisperfoxAnimatable());
        this.jadeRenderer.withScale(0.92f);
    }

    @Override
    public JadeRenderState createRenderState() {
        return new JadeRenderState();
    }

    @Override
    public void updateRenderState(FoxEntity entity, FoxEntityRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        if (state instanceof JadeRenderState jadeState) {
            UUID uuid = entity.getUuid();
            jadeState.jadeWhisperfox = AetheriumBestiaryClient.JADE_WHISPERFOX.equals(
                    AetheriumBestiaryClient.ENTITY_SPECIES.get(uuid));
        }
    }

    @Override
    public void render(FoxEntityRenderState state, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        if (state instanceof JadeRenderState jadeState && jadeState.jadeWhisperfox) {
            jadeRenderer.render(state, matrices, vertexConsumers, light);
            return;
        }
        super.render(state, matrices, vertexConsumers, light);
    }

    public static final class JadeRenderState extends FoxEntityRenderState {
        private boolean jadeWhisperfox;
    }
}
