package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities.ChaseEntityAbility;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.sprites.AbilityIconSprites;
import com.github.standobyte.jojo.client.ui.skill_tree.DrawStandSkillIcon;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.powersystem.unlockableskill.UnlockableSkill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DrawStandSkillIcon.class, remap = false)
public class DrawStandSkillIconMixin {
    @Inject(method = "drawSkillIcon", at = @At("HEAD"), remap = false)
    private static void ripples_balls$sbrStandIcons(UnlockableSkill skill, AbilityIconSprites abilityIconSprites, StandSkin standSkin, GuiGraphics guiGraphics, int x, int y, boolean drawAsSilhouette, CallbackInfo ci) {
        if (standSkin.standTypeId.equals(AddonStands.TOMB_OF_THE_BOOM.getId())) {
            if (skill.skillName.equals("chase_target")) {
                ChaseEntityAbility.cl_renderStand(standSkin, Minecraft.getInstance().player, guiGraphics, x, y,
                        drawAsSilhouette ? 0x40000000 : BlitFloat.NO_TINT);
            }
        }
    }
}
