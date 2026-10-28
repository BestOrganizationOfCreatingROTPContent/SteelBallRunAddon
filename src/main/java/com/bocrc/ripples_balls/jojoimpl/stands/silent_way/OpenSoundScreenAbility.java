package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.client.SelectSoundScreen;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.util.functions.JojoModUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class OpenSoundScreenAbility extends StandEntityAbility {
    public OpenSoundScreenAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        usageGroup = AbilityUsageGroup.UTILITY;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if(standPower != null){
            if(standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).isPresent()){
                return super.checkSpecificConditions(context);
            }else {
                JojoModUtil.sendOverlayMsg(standPower.getUser(),ConditionCheck.message("balls.summon"));
            }
        }
        return ConditionCheck.NEGATIVE;
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, ActionInputBuffer.BufferingState bufferingState) {
        if(level.isClientSide && user == Minecraft.getInstance().player){
            SelectSoundScreen.openWheel();
        }
        return super.onKeyPress(level, user, extraClientInput, inputMethod, clickHoldResolveTime, bufferingState);
    }

    @Override
    public void renderAbilityIcon(Power<?> context, GuiGraphics guiGraphics, TextureAtlasSprite sprite, float x, float y, int color) {
        StandPower standPower = PowerClass.STAND.cast(context);
        if(standPower != null){
            Optional<OwnSoundEffect> optional = standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get());
            if(optional.isPresent()){
                OwnSoundEffect effect = optional.get();
                if(effect.getInnerSound() != DaSilentUtil.DaSoundsWae.NONE){
                    DaSilentUtil.renderSprite(guiGraphics,effect.getInnerSound(),Math.round(x),Math.round(y));
                    return;
                }
            }
        }
        super.renderAbilityIcon(context, guiGraphics, sprite, x, y, color);
    }
}