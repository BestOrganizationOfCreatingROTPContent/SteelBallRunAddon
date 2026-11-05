package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.ui;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinPowerType;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.ui.hud_power.Bars;
import com.github.standobyte.jojo.client.ui.hud_power.HudElement;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHud;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHudControlsElement;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.core.JojoMod;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.util.functions.MathUtil;
import com.github.standobyte.jojoimpl.powers.hamon.HamonPowerType;
import com.github.standobyte.v1_21_4_stuff.missingmethods.ARGB;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class SpinChargeBar extends HudElement {

    public static SpinChargeBar spinChargeBar;

    public SpinChargeBar(String name, int x0, int y0, int width, int height) {
        super(name, x0, y0, width, height);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void addHud(RegisterGuiLayersEvent event) {
        PowerHud.AbilityHud hud = PowerHud.abilityHUDInstance;
        if (hud != null) {
            hud.addElement(spinChargeBar = new SpinChargeBar("spin_charge", 81, 16, Bars.HORIZONTAL_LENGTH + 8, Bars.HORIZONTAL_WIDTH));
        }
    }

    @Override
    public boolean shouldRender() {
        if (hud.forContainerMenu.isTrue()) return false;
        SpinPowerType spin = AddonPlayerPowers.SPIN.get();
        return spin != null && PowerHudControlsElement.controlsHaveTypeAndAbility(PowerClass.PLAYER_POWER, spin);
    }
    @Override
    public void renderElement(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        SpinData spin = ClientPowerCache.getPower(PowerClass.PLAYER_POWER)
                .getCurTypeData(AddonPlayerPowers.SPIN).orElse(null);
        if (spin != null) {
//            float partialTick = ClientUtil.partialTick(deltaTracker, false);
            if (!(mc.cameraEntity instanceof LivingEntity performer)) return;
            ItemStack mainHandBall = performer.getItemInHand(InteractionHand.MAIN_HAND);
            ItemStack offHandBall = performer.getItemInHand(InteractionHand.OFF_HAND);
            ItemSpinCharge mainHandBallSpinCharge = mainHandBall.get(AddonItemComponents.SPIN_CHARGE.get());
            ItemSpinCharge offHandBallSpinCharge = offHandBall.get(AddonItemComponents.SPIN_CHARGE.get());
            float value = spin.getSpinCharge(mainHandBallSpinCharge, offHandBallSpinCharge);
            float maxValue = spin.getMaxSpinCharge(mainHandBallSpinCharge, offHandBallSpinCharge);
            if (maxValue <= 0) return;

            float valueInRegularBar = spin.getMaxSpinPossible();
            float barLength = maxValue / valueInRegularBar;

            float ratio = MathUtil.ratioSafe(value, maxValue);
            int x = getX() + 8;
            int y = getY();
            renderShrinkingHorizontalBar(guiGraphics.pose(), x, y,
                    ratio, barLength,
                    Bars.BAR_HORIZONTAL_FILL, HamonPowerType.UI_COLOR, 1);
        }
    }

    public static void renderShrinkingHorizontalBar(PoseStack poseStack, float x, float y,
                                                    float barFill, float barLengthFactor,
                                                    ResourceLocation barFillSprite, int fillTint, float alpha) {
        float length = Bars.HORIZONTAL_LENGTH;
        float width = Bars.HORIZONTAL_WIDTH;
        ResourceLocation barEmpty = Bars.BAR_HORIZONTAL_EMPTY;
        ResourceLocation barScale = Bars.BAR_HORIZONTAL_SCALE;
        int colorMain = ARGB.white(alpha);
        int colorFill = ARGB.color(alpha, fillTint);
        Minecraft mc = Minecraft.getInstance();

        float fullLength = length * barLengthFactor;

        // outside part
        float lengthLeft = Math.min(fullLength / 2, 6);
        float lengthRight = Math.min(length - lengthLeft, 6);
        float lengthMiddle = fullLength - lengthLeft - lengthRight;
        float x1 = 0;
        float x2 = fullLength - lengthRight;
        // left segment of the bar
        BlitFloat.blit(poseStack, mc, barEmpty,
                x, y, lengthLeft, width, 0,
                0, 0, lengthLeft, width, length, width,
                colorMain);
        // middle segment
        if (lengthMiddle > 0) {
            x1 += lengthLeft;
            BlitFloat.blit(poseStack, mc, barEmpty,
                    x + x1, y, lengthMiddle, width, 0,
                    lengthLeft, 0, lengthMiddle, width, length, width,
                    colorMain);
        }
        // right segment
        x1 = fullLength - lengthRight;
        BlitFloat.blit(poseStack, mc, barEmpty,
                x + x1, y, lengthRight, width, 0,
                length - lengthRight, 0, lengthRight, width, length, width,
                colorMain);

        // colored fill
        x1 = 0;
        float fillULength = (fullLength - 2) * barFill + 1;
        BlitFloat.blit(poseStack, mc, barFillSprite,
                x, y, fillULength, width, 0,
                0, 0, fillULength, width, length, width,
                colorFill);

        // translucent scale on top of the bar
        x1 = 0;
        BlitFloat.blit(poseStack, mc, barScale,
                x, y, fullLength, width, 0,
                0, 0, fullLength, width, length, width,
                colorMain);
    }
    
}
