package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHud;
import com.github.standobyte.jojo.client.ui.utils.GuiIcon;
import com.github.standobyte.jojo.powersystem.PowerType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PowerHud.class, remap = false)
public class PowerHudMixin {
    @Redirect(method = "renderStandIcon",
            at = @At(value = "INVOKE", target = "Lcom/github/standobyte/jojo/client/standskin/StandSkin;getStandIcon()Lcom/github/standobyte/jojo/client/ui/utils/GuiIcon;"),
            remap = false)
    private static GuiIcon ripples_balls$textureByType(StandSkin skin) {
        GuiIcon icon = skin.getStandIcon();
        StandPower standPower = StandPower.get(ClientProxy.getClientPlayer());
        if (standPower == null) return icon;

        if (standPower.getPowerType() instanceof ActedStandType) {
            int act = ActDataStandEffect.currentAct(standPower) + 1;
            ResourceLocation actTex = skin.getTexture(skin.standTypeId.withPath("textures/ability/select_act_" + act + ".png"), icon.file);
            return actTex.equals(icon.file) ? icon : new GuiIcon(actTex, 16, 16);
        }
        if (!(standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand) || stand.isFullForm()) return icon;

        ResourceLocation hybridTex = skin.getTexture(skin.standTypeId.withPath("textures/stand_icon_hybrid.png"), icon.file);
        return hybridTex.equals(icon.file) ? icon : new GuiIcon(hybridTex, 16, 16);
    }
}
