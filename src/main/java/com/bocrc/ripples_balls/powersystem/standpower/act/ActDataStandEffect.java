package com.bocrc.ripples_balls.powersystem.standpower.act;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectsClass;
import com.github.standobyte.jojo.entityattachment.custom_effect.TrEntityCustomEffectsPacket;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.Optional;

public class ActDataStandEffect extends StandEffectInstance {
    private int currentAct = 0;
    private int maxUnlockedAct = 0;
    private int maxAct;

    @Nullable
    public static ActDataStandEffect get(StandPower standPower) {
        if (standPower == null || !(standPower.getPowerType() instanceof ActedStandType)) return null;

        LivingEntity user = standPower.getUser();
        if (user == null) return null;

        if (user.level().isClientSide()) {
            Optional<ActDataStandEffect> data = standPower.userStandEffects.getEffectOfType(AddonStandEffects.ACT_DATA.get());
            return data.map(d -> (ActDataStandEffect) d.withStand(standPower)).orElse(null);
        }
        return (ActDataStandEffect) standPower.userStandEffects.getOrCreateEffect(AddonStandEffects.ACT_DATA.get()).withStand(standPower);
    }

    public static int currentAct(StandPower standPower) {
        ActDataStandEffect actData = get(standPower);
        return actData != null ? actData.getCurrentAct() : 0;
    }

    public static int maxUnlockedAct(StandPower standPower) {
        ActDataStandEffect actData = get(standPower);
        return actData != null ? actData.getMaxUnlockedAct() : 0;
    }


    public int getCurrentAct(){
        return currentAct;
    }

    public void setCurrentAct(int act){
        this.currentAct = act;
    }

    public void setMaxUnlockedAct(int act){
        this.maxUnlockedAct = act;
        resync(); // should be as intended there, I suppose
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

    public void resync() {
        Entity entity = getEntity();
        if (entity == null || level == null || level.isClientSide()) return;

        PacketDistributor.sendToPlayersTrackingEntity(entity,
                TrEntityCustomEffectsPacket.add(EntityCustomEffectsClass.STAND_EFFECT, this, false));
        if (entity instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player,
                    TrEntityCustomEffectsPacket.add(EntityCustomEffectsClass.STAND_EFFECT, this, true));
        }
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

    @Override
    protected void writeAdditionalSaveData(CompoundTag nbt, HolderLookup.Provider registries) {
        super.writeAdditionalSaveData(nbt, registries);
        nbt.putInt("CurrentAct", currentAct);
        nbt.putInt("MaxUnlockedAct", maxUnlockedAct);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt, HolderLookup.Provider registries) {
        super.readAdditionalSaveData(nbt, registries);
        this.currentAct = nbt.getInt("CurrentAct");
        this.maxUnlockedAct = nbt.getInt("MaxUnlockedAct");
    }
}
