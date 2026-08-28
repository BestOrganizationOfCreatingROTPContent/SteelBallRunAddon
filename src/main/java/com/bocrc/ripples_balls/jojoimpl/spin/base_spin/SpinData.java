package com.bocrc.ripples_balls.jojoimpl.spin.base_spin;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerData;
import com.github.standobyte.jojo.util.objects_java.Lerp;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

public class SpinData extends PlayerPowerData {

    public SpinData(){
        super(SpinPowerType.SPIN.get());
    }

    private Lerp.FloatValue spinCharge = new Lerp.FloatValue();

    public void setSpinCharge(float spinCharge){
        this.spinCharge.set(spinCharge, true);
    }

    public float getSpinCharge(ItemSpinCharge ball1, ItemSpinCharge ball2){
        float spinCharge = this.spinCharge.get();
        if (ball1 != null) spinCharge += ball1.getSpinCharge();
        if (ball2 != null) spinCharge += ball2.getSpinCharge();
        return spinCharge;
    }

    public float getMaxSpinPossible(){
        return 170;
    }

    public void consumeBodySpin(float spinCharge){
        this.spinCharge.set(this.spinCharge.get() - spinCharge, true);
    }

    public float getMaxSpinCharge(ItemSpinCharge ball1, ItemSpinCharge ball2){
        float maxSpinCharge = 50;
        if (ball1 != null) maxSpinCharge += ball1.getMaxSpinCharge();
        if (ball2 != null) maxSpinCharge += ball2.getMaxSpinCharge();
        return maxSpinCharge;
    }

    public void tick(Power<?> userPower) {

    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag nbt = new CompoundTag();
        nbt.putFloat("SpinCharge", spinCharge.get());
        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        spinCharge.set(nbt.getFloat("SpinCharge"), false);
    }
}