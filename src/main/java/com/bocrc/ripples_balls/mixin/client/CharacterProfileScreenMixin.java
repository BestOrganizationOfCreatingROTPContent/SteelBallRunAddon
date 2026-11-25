package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.github.standobyte.jojo.adventure.character.client.CharacterProfileScreen;
import com.github.standobyte.jojo.powersystem.standpower.StandInstance;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = CharacterProfileScreen.class, remap = false)
public class CharacterProfileScreenMixin {
    @Redirect(method = "renderContents", at = @At(value = "INVOKE", target = "Lcom/github/standobyte/jojo/powersystem/standpower/StandInstance;getStandName()Lnet/minecraft/network/chat/Component;"), remap = false)
    private Component ripples_balls$temporaryStandName(StandInstance stand, LivingEntity entity, GuiGraphics guiGraphics, int mouseX, int mouseY, LivingEntity user, boolean knownStand, boolean knownUser, boolean knownStats) {
        return CorpseData.withTemporaryMark(StandPower.get(entity), stand.getStandName());
    }
}