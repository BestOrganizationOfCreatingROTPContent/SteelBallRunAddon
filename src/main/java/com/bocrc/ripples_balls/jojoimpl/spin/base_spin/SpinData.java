package com.bocrc.ripples_balls.jojoimpl.spin.base_spin;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerType;
import com.github.standobyte.jojo.powersystem.playerpower.PowerData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public class SpinData extends PowerData {

    private float spinCharge = 0;

    public void setSpinCharge(float spinCharge){
        this.spinCharge = spinCharge;
    }

    public float getSpinCharge(ItemSpinCharge ball1, ItemSpinCharge ball2){
        float spinCharge = this.spinCharge;
        if (ball1 != null) spinCharge += ball1.getSpinCharge();
        if (ball2 != null) spinCharge += ball2.getSpinCharge();
        return spinCharge;
    }

    public void consumeBodySpin(float spinCharge){
        this.spinCharge -= spinCharge;
    }

    public float getMaxSpinCharge(ItemSpinCharge ball1, ItemSpinCharge ball2){
        float maxSpinCharge = 50;
        if (ball1 != null) maxSpinCharge += ball1.getMaxSpinCharge();
        if (ball2 != null) maxSpinCharge += ball2.getMaxSpinCharge();
        return maxSpinCharge;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag nbt = new CompoundTag();
        nbt.putFloat("SpinCharge", spinCharge);
        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        spinCharge = nbt.getFloat("SpinCharge");
    }

    @Override
    public void syncToPlayer(ServerPlayer user) {

    }

    @Override
    public void syncToTracking(ServerPlayer player) {

    }

    @Override
    public PlayerPowerType<?> getType() {
        return SpinPowerType.SPIN.get();
    }
}