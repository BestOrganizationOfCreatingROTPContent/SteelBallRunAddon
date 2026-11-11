package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.client.SelectSoundScreen;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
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
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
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
                    ItemStack stack = new ItemStack(DaSilentUtil.getSpriteItem(effect.getInnerSound()));
                    Minecraft mc = Minecraft.getInstance();
                    BakedModel model = mc.getItemRenderer().getModel(stack, null, null, 0);

                    PoseStack pose = guiGraphics.pose();
                    pose.pushPose();
                    pose.translate(Math.round(x) + 8, Math.round(y) + 8, 150);
                    pose.scale(16, -16, 16);

                    boolean flatLight = !model.usesBlockLight();
                    if (flatLight) {
                        Lighting.setupForFlatItems();
                    }

                    RenderSystem.setShaderColor(FastColor.ARGB32.red(color) / 255f,
                            FastColor.ARGB32.green(color) / 255f,
                            FastColor.ARGB32.blue(color) / 255f,
                            FastColor.ARGB32.alpha(color) / 255f);
                    mc.getItemRenderer().render(stack, ItemDisplayContext.GUI, false, pose,
                            renderType -> guiGraphics.bufferSource().getBuffer(renderType == Sheets.cutoutBlockSheet() ? Sheets.translucentItemSheet() : renderType),
                            0xF000F0, OverlayTexture.NO_OVERLAY, model);
                    guiGraphics.flush();

                    RenderSystem.setShaderColor(1, 1, 1, 1);
                    if (flatLight) {
                        Lighting.setupFor3DItems();
                    }

                    pose.popPose();
                    RenderSystem.enableBlend();
                    RenderSystem.defaultBlendFunc();
                    return;
                }
            }
        }
        super.renderAbilityIcon(context, guiGraphics, sprite, x, y, color);
    }
}