package net.aetherium.bestiary.client;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.FoxEntity;
import software.bernie.geckolib.animatable.GeoReplacedEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Client-only animation carrier. The real server-side entity remains a vanilla Fox. */
public final class JadeWhisperfoxAnimatable implements GeoReplacedEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.jade_whisperfox.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.jade_whisperfox.walk");
    private static final RawAnimation ALERT = RawAnimation.begin().thenPlay("animation.jade_whisperfox.alert");
    private static final RawAnimation SLEEP = RawAnimation.begin().thenLoop("animation.jade_whisperfox.sleep");
    private static final RawAnimation SNIFF = RawAnimation.begin().thenPlay("animation.jade_whisperfox.sniff");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 3, state -> {
            Entity renderedEntity = state.getData(DataTickets.ENTITY);
            FoxEntity fox = renderedEntity instanceof FoxEntity foxEntity ? foxEntity : null;
            if (fox == null) {
                return state.setAndContinue(state.isMoving() ? WALK : IDLE);
            }

            // The replaced vanilla fox is supplied per render instance by GeckoLib.
            // Never keep mutable behavior flags on this singleton animatable.
            if (fox.isSleeping()) {
                return state.setAndContinue(SLEEP);
            }
            if (fox.isInSneakingPose() || fox.isChasing()) {
                return state.setAndContinue(ALERT);
            }
            if (fox.isRollingHead()) {
                return state.setAndContinue(SNIFF);
            }
            return state.setAndContinue(state.isMoving() ? WALK : IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public EntityType<?> getReplacingEntityType() {
        return EntityType.FOX;
    }
}
