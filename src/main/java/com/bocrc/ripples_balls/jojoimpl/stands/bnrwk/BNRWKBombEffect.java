package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk;

import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class BNRWKBombEffect extends StandEffectInstance {

    private int ticksUntilBombSpawn;
    private Vec3 position;

    public BNRWKBombEffect(@NotNull EntityCustomEffectType<?> effectType, int ticksUntilBombSpawn) {
        super(effectType);
        this.ticksUntilBombSpawn = ticksUntilBombSpawn;
        needsTarget = true;
        removeOnUserLogout = false;
        position = Vec3.ZERO;
    }
    @Override
    protected void start() {

    }

    @Override
    protected void tick() {
        if (getTarget() != null) position = getTarget().position().add(0, getTarget().getBbHeight()*0.5, 0);
        ticksUntilBombSpawn--;
        if (ticksUntilBombSpawn == 0 || getTarget() == null || !getTarget().isAlive()) {
            BombUtil.spawnBomb(level, position, getStandUser(), BombUtil.maxTicksBeforeExplosion, getTarget() != null && getTarget().isAlive() ? getTarget() : null);
            if (!level.isClientSide()) remove();
        }
    }

    @Override
    public void writeAdditionalPacketData(FriendlyByteBuf buf, boolean sendingToUser) {
        super.writeAdditionalPacketData(buf, sendingToUser);
        buf.writeInt(ticksUntilBombSpawn);
    }

    @Override
    public void readAdditionalPacketData(FriendlyByteBuf buf, boolean clientIsUser) {
        super.readAdditionalPacketData(buf, clientIsUser);
        ticksUntilBombSpawn = buf.readInt();
    }

    @Override
    protected void stop() {

    }
}
