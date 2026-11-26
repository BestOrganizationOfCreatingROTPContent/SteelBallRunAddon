package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.client.entityanim._animbase.FirstPersonParts;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;

public class SpinActionAbility extends EntityActionAbility implements FirstPersonParts {
    public SpinActionAbility(AbilityType<?> abilityType, AbilityId abilityId, Function<EntityActionType, ? extends EntityActionInstance> createActionObj) {
        super(abilityType, abilityId, createActionObj);
    }

    public int cooldown;

    protected boolean requireSpinChargedItem(){
        return false;
    }

    protected boolean requireSteelBall(){
        return false;
    }

    public void gainSpinMastery(LivingEntity owner, float spinMastery) {
        SpinData data = PlayerPower.get(owner).getCurTypeData(AddonPlayerPowers.SPIN).orElse(null);
        if (data == null) return;
        data.addSpinMastery(owner, spinMastery);
    }

    public static ItemStack getChargedBall(LivingEntity user) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = user.getItemInHand(hand);
            ItemSpinCharge charge = stack.get(AddonItemComponents.SPIN_CHARGE.get());
            if (stack.getItem() instanceof SteelBallItem && charge != null && charge.getSpinCharge() > 0) return stack;
        }
        return ItemStack.EMPTY;
    }

    public static class SpinAction extends EntityActionInstance {
        public SpinAction(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onSetPhase(ActionPhase newPhase) {
            if (newPhase == ActionPhase.RECOVERY && performer instanceof Player && ability instanceof SpinActionAbility spinAbility && spinAbility.cooldown > 0) {
                AbilityCooldownTracker.setCooldown(performer, spinAbility.getAbilityId(), spinAbility.cooldown);
            }
        }
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        ItemStack mainHandtem = power.getUser().getMainHandItem();
        ItemStack offHandItem = power.getUser().getOffhandItem();
        if ((mainHandtem.getItem() instanceof SteelBallItem || offHandItem.getItem() instanceof SteelBallItem || !requireSteelBall())
                && (mainHandtem.get(AddonItemComponents.SPIN_CHARGE.get()) != null || offHandItem.get(AddonItemComponents.SPIN_CHARGE.get()) != null || !requireSpinChargedItem())){
            return super.checkSpecificConditions(power);
        }
        return ConditionCheck.NEGATIVE;
    }

    // Just to overwrite on each movement if it's needed
    public boolean canBothHands(){
        return true;
    }

    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        LivingEntity livingEntity = action.getPowerUser();
        if(livingEntity != null){
            switch (livingEntity.getData(AddonDataAttachmentTypes.ANIM_ID)){
                case 1 ->{
                    return ActionAnimIdentifier.getOrCreate(abilityId.nameInMoveset().concat("_r"),false);
                }
                case 2 ->{
                    return ActionAnimIdentifier.getOrCreate(abilityId.nameInMoveset().concat("_l"),false);
                }
                case 3 ->{
                    return ActionAnimIdentifier.getOrCreate(abilityId.nameInMoveset().concat("_b"),false);
                }
            }
        }
        return super.getEntityAnim(action);
    }

    protected ActionAnimIdentifier sideAnim(boolean right) {
        return ActionAnimIdentifier.getOrCreate(abilityId.nameInMoveset().concat(right ? "_r" : "_l"), false);
    }

    protected ActionAnimIdentifier ballHandAnim(EntityActionInstance action) {
        LivingEntity user = action.getPowerUser();
        if (user == null) return super.getEntityAnim(action);
        int hand = TightenSkinAbility.getHandBall(user, false);
        if (hand == 0) return sideAnim(user.getMainArm() == HumanoidArm.RIGHT);
        return sideAnim(hand == 1);
    }

    /*
        0 None
        1 Right
        2 Left
        3 Both
        * */

}
