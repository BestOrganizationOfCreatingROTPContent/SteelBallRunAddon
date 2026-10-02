package com.bocrc.ripples_balls.jojoimpl.spin.base_spin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerData;
import com.github.standobyte.jojo.util.objects_java.Lerp;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class SpinData extends PlayerPowerData {

    public SpinData(){
        super(SpinPowerType.SPIN.get());
    }

    private Lerp.FloatValue spinCharge = new Lerp.FloatValue();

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

    public float getMaxSpinCharge(ItemSpinCharge ball1, ItemSpinCharge ball2){
        float maxSpinCharge = 50;
        if (ball1 != null) maxSpinCharge += ball1.getMaxSpinCharge();
        if (ball2 != null) maxSpinCharge += ball2.getMaxSpinCharge();
        return maxSpinCharge;
    }

//    public void tick(Power<?> userPower) {
//        ItemStack mainHandBall = userPower.getUser().getItemInHand(InteractionHand.MAIN_HAND);
//        ItemStack offHandBall = userPower.getUser().getItemInHand(InteractionHand.OFF_HAND);
//        ItemSpinCharge mainHandBallSpinCharge = mainHandBall.get(AddonItemComponents.SPIN_CHARGE.get());
//        ItemSpinCharge offHandBallSpinCharge = offHandBall.get(AddonItemComponents.SPIN_CHARGE.get());
////        RipplesAddon.getLogger().info("{}", getSpinCharge(mainHandBallSpinCharge, offHandBallSpinCharge));
//    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag nbt = super.serializeNBT(provider);
//        nbt.putFloat("SpinCharge", spinCharge.get());
        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        super.deserializeNBT(provider, nbt);
//        spinCharge.set(nbt.getFloat("SpinCharge"), false);
    }
}