package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.CreamStarterData;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.client.standskin.text.StandSkinComponent;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ChangeModeAbility extends CreamStarterAbility{

    public ChangeModeAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        this.usageGroup = AbilityUsageGroup.SPECIAL;
        setDefaultPhaseLength(ActionPhase.RECOVERY, 10);
        this.damage = Component.translatable("ripples_balls.mode.damage");
        this.heal = Component.translatable("ripples_balls.mode.healing");
        this.healing = this.spriteName+"_heal";
        this.damaging = this.spriteName+"_damage";

    }


    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, ActionInputBuffer.BufferingState bufferingState) {
        ItemStack stack = CreamStarterUtil.hasCreamStarterOnHand(user);
        if(!stack.isEmpty()){
            CreamStarterData data = stack.get(AddonItemComponents.CREAM_STARTER);
            if(data != null){
                data.setHealing(!data.isHealing());
            }
            if(level.isClientSide){
                user.level().playLocalSound(user,
                        ClientsideSoundsHelper.withStandSkin(AddonSoundEvents.SHAKE.get(), StandPower.get(user)),user.getSoundSource(),1,1);

            }
        }
        return super.onKeyPress(level, user, extraClientInput, inputMethod, clickHoldResolveTime, bufferingState);
    }
    

    protected Component heal;
    protected Component damage;


    @Override
    public Component getName(Power<?> context) {
        if(context.getUser() instanceof LivingEntity user){
            ItemStack stack = CreamStarterUtil.hasCreamStarterOnHand(user);
            if(!stack.isEmpty()){
                CreamStarterData data = stack.get(AddonItemComponents.CREAM_STARTER);
                if(data != null){
                    return StandSkinComponent.translatable(context, "jojo_ripples.ability.cs_mode", data.isHealing() ? heal : damage);
                }
            }
        }
        return StandSkinComponent.translatable(context, "jojo_ripples.skill.cs_mode");
    }

    protected String healing;
    protected String damaging;

    @Override
    public String getSpriteName(Power<?> context) {
        if(context.getUser() instanceof LivingEntity user){
            ItemStack stack = CreamStarterUtil.hasCreamStarterOnHand(user);
            if(!stack.isEmpty()){
                CreamStarterData data = stack.get(AddonItemComponents.CREAM_STARTER);
                if(data != null){
                    return data.isHealing()?healing:damaging;
                }
            }
        }
        return super.getSpriteName(context);
    }
}
