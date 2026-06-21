package com.bocrc.ripples_balls.powersystem.standpower.act;

import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.network.FriendlyByteBuf;

public class ActDataStandEffect extends StandEffectInstance {

    private int currentAct = 0;
    private int maxUnlockedAct = 0;
    private int maxAct;


    public int getCurrentAct(){
        return currentAct;
    }

    public void setCurrentAct(int act){
        this.currentAct = act;
    }

    public void setMaxUnlockedAct(int act){
        this.maxUnlockedAct = act;
    }

    public int getMaxUnlockedAct(){
        return maxUnlockedAct;
    }

    public int getMaxAct(){
        return maxAct;
    }

    public ActDataStandEffect(EntityCustomEffectType<?> effectType) {
        super(effectType);
        if (userPower != null && userPower.getPowerType() instanceof ActedStandType actedStandType) {
            maxAct = actedStandType.getMaxAct();
        }
        else {
            maxAct = 0;
        }
    }
    @Override
    protected void start() {
    }
    @Override
    protected void tick() {
    }
    @Override
    protected void stop() {
    }

    @Override
    public void writeAdditionalPacketData(FriendlyByteBuf buf, boolean sendingToUser) {
        super.writeAdditionalPacketData(buf, sendingToUser);
        buf.writeInt(getCurrentAct());
        buf.writeInt(getMaxUnlockedAct());
        buf.writeInt(getMaxAct());
    }

    @Override
    public void readAdditionalPacketData(FriendlyByteBuf buf, boolean clientIsUser) {
        super.readAdditionalPacketData(buf, clientIsUser);
        int act = buf.readInt();
        int maxUnlockedAct = buf.readInt();
        int maxAct = buf.readInt();
        this.setCurrentAct(act);
        this.setMaxUnlockedAct(maxUnlockedAct);
        this.maxAct = maxAct;
        this.updateTarget(entity.level());
    }
}
