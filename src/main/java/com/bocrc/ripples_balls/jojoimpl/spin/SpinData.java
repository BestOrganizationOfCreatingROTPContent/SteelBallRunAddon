package com.bocrc.ripples_balls.jojoimpl.spin;

import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerType;
import com.github.standobyte.jojo.powersystem.playerpower.PowerData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public class SpinData extends PowerData {

    private int spinCharge = 0;

    public void setSpinCharge(int spinCharge){
        this.spinCharge = spinCharge;
    }

    public int getSpinCharge(){
        return spinCharge;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag nbt = new CompoundTag();
        nbt.putInt("SpinCharge", spinCharge);
        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        spinCharge = nbt.getInt("SpinCharge");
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