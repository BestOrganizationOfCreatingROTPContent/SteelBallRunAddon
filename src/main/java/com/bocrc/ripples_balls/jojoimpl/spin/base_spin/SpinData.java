package com.bocrc.ripples_balls.jojoimpl.spin.base_spin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.init.AddonAchievements;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerData;
import com.github.standobyte.jojo.util.objects_java.Lerp;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class SpinData extends PlayerPowerData {

    public SpinData(){
        super(SpinPowerType.SPIN.get());
    }

    @Override
    public void onInit(Power<?> userPower) {
        AddonAchievements.grant(userPower.getUser(), "spin");
    }

    private final Lerp.FloatValue spinCharge = new Lerp.FloatValue();

    private final Lerp.FloatValue spinMastery = new Lerp.FloatValue();

    public void setSpinCharge(float spinCharge){
        this.spinCharge.set(spinCharge, true);
    }

    public float getSpinCharge(ItemSpinCharge ball1, ItemSpinCharge ball2) {
        float spinCharge = this.spinCharge.get();
        if (ball1 != null) spinCharge += ball1.getSpinCharge();
        if (ball2 != null) spinCharge += ball2.getSpinCharge();
        return spinCharge;
    }

    public float getMaxSpinPossible(){
        return 150;
    }

    public void consumeBodySpin(float spinCharge) {
        if (spinCharge < 0 && this.spinCharge.get() == 50) return;
        this.spinCharge.set(this.spinCharge.get() - spinCharge, true);
    }

    public float getMaxSpinCharge(ItemSpinCharge ball1, ItemSpinCharge ball2) {
        float maxSpinCharge = 50;
        if (ball1 != null) maxSpinCharge += ball1.getMaxSpinCharge();
        if (ball2 != null) maxSpinCharge += ball2.getMaxSpinCharge();
        return maxSpinCharge;
    }

    public void addSpinMastery(Entity user, float spinMastery){
        this.spinMastery.set(this.spinMastery.get() + spinMastery, true);
        if (user instanceof ServerPlayer player) {
            syncToPlayer(player);
        }
        RipplesAddon.getLogger().info("{}", this.spinMastery.get());
    }

    public void setSpinMastery(float spinMastery){
        this.spinMastery.set(spinMastery, true);
        RipplesAddon.getLogger().info("{}", this.spinMastery.get());
    }

    public float getSpinMastery() {
        return this.spinMastery.get();
    }

    public float getSpinMastery(float partialTick) {
        return this.spinMastery.lerp(partialTick);
    }

    public float getMaxSpinMasteryPossible() {
        return 5000;
    }

    @Override
    public void toBuf(FriendlyByteBuf buf, boolean isSentToTracking) {
        super.toBuf(buf, isSentToTracking);
        if (!isSentToTracking) {
            buf.writeFloat(spinMastery.get());
        }
    }

    @Override
    public void fromBuf(FriendlyByteBuf buf, boolean isSentToTracking) {
        super.fromBuf(buf, isSentToTracking);
        if (!isSentToTracking) {
            spinMastery.set(buf.readFloat(), true);
        }
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag nbt = super.serializeNBT(provider);
        nbt.putFloat("SpinMastery", spinMastery.get());
        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        super.deserializeNBT(provider, nbt);
        spinMastery.set(nbt.getFloat("SpinMastery"), false);
    }
}