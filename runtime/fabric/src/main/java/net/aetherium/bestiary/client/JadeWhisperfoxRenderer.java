package net.aetherium.bestiary.client;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.FoxEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.FoxEntity;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;

/**
 * Preserves vanilla rendering for ordinary foxes and swaps only the Paper pilot.
 * The custom name is currently the cross-loader visible marker; a dedicated synced
 * species marker/UUID handshake is still required before production release.
 */
public final class JadeWhisperfoxRenderer extends FoxEntityRenderer {
    private static final String PILOT_NAME = "Zorrito Susurrante de Jade";
    private final GeoReplacedEntityRenderer<FoxEntity, JadeWhisperfoxAnimatable> jadeRenderer;

    public JadeWhisperfoxRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.jadeRenderer = new GeoReplacedEntityRenderer<>(
                context, new JadeWhisperfoxModel(), new JadeWhisperfoxAnimatable());
        this.jadeRenderer.withScale(0.92f);
    }

    @Override
    public void render(FoxEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        if (entity.getCustomName() != null
                && PILOT_NAME.equals(entity.getCustomName().getString())) {
            jadeRenderer.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
            return;
        }
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }
}
