package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk;

import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public class BNRWKBombEffect extends StandEffectInstance {

    public BNRWKBombEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
    }
    @Override
    protected void start() {
        if (!level.isClientSide() || this.entity == ClientProxy.getClientPlayer()) {
            LivingEntity targetEntity = getTargetLiving();
        }
    }

    @Override
    protected void tick() {

    }

    @Override
    protected void stop() {

    }
}
