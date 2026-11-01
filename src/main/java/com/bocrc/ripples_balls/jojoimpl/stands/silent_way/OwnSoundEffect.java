package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.bocrc.ripples_balls.powersystem.standpower.type.DaWaeEntityStandType;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.NotNull;

public class OwnSoundEffect extends StandEffectInstance {
    private DaSilentUtil.DaSoundsWae innerSound;
    public OwnSoundEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
    }

    @Override
    protected void start() {
        this.innerSound = DaSilentUtil.DaSoundsWae.NONE;
    }

    @Override
    protected void tick() {
        if(userPower != null){
            if(!(userPower.getPowerType() instanceof DaWaeEntityStandType)){
                this.remove();
            }
        }
    }

    @Override
    protected void stop() {

    }

    public void setInnerSound(DaSilentUtil.DaSoundsWae innerSound) {
        this.innerSound = innerSound;
    }

    public DaSilentUtil.DaSoundsWae getInnerSound() {
        return innerSound;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        this.innerSound = DaSilentUtil.DaSoundsWae.valueOf(nbt.getString("sound"));
    }

    @Override
    protected void writeAdditionalSaveData(CompoundTag nbt) {
        super.writeAdditionalSaveData(nbt);
        nbt.putString("sound",innerSound.name());
    }

    @Override
    public void readAdditionalPacketData(FriendlyByteBuf buf, boolean clientIsUser) {
        super.readAdditionalPacketData(buf, clientIsUser);
        this.innerSound = buf.readEnum(DaSilentUtil.DaSoundsWae.class);
    }

    @Override
    public void writeAdditionalPacketData(FriendlyByteBuf buf, boolean sendingToUser) {
        super.writeAdditionalPacketData(buf, sendingToUser);
        buf.writeEnum(this.innerSound);
    }
}