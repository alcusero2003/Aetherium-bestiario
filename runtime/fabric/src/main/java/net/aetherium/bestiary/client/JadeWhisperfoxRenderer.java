package net.aetherium.bestiary.client;

import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.entity.passive.FoxEntity;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;

/** Replaces only the client renderer; Paper retains authoritative Fox AI and persistence. */
public final class JadeWhisperfoxRenderer extends GeoReplacedEntityRenderer<FoxEntity, JadeWhisperfoxAnimatable> {
    public JadeWhisperfoxRenderer(EntityRendererFactory.Context context) {
        super(context, new JadeWhisperfoxModel(), new JadeWhisperfoxAnimatable());
        withScale(0.92f);
    }
}
