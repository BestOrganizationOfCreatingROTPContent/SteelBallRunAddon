package com.bocrc.ripples_balls.jojoimpl.stands.silent_way.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.OwnSoundEffect;
import com.bocrc.ripples_balls.network.toServer.SelectOwnSoundScreenPacket;
import com.bocrc.ripples_balls.powersystem.standpower.type.DaWaeEntityStandType;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.client.ui.ScreenLetsUseWASD;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.client.ui.utils.tooltip.TooltipParams;
import com.github.standobyte.jojo.core.JojoMod;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.v1_21_4_stuff.missingmethods.ARGB;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class SelectSoundScreen extends Screen implements ScreenLetsUseWASD {
    protected static final ResourceLocation DEFAULT_TEXTURE = JojoMod.resLoc("textures/ability_wheel.png");
    protected ResourceLocation texture;
    protected final List<DaSilentUtil.DaSoundsWae> sounds = new ArrayList<>();
    protected final List<Component> tooltip = new ArrayList<>(2);
    protected StandPower standPower;
    protected StandSkin standSkin;

    protected static final boolean COUNTER_CLOCKWISE = true;
    protected int hoveredSlotIndex;

    @Nullable
    protected int[] mouseIgnorePos = null;

    public SelectSoundScreen() {
        super(Component.translatable("ripples_balls.screen.sound_selection_wheel"));
    }

    public static void openWheel() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) return;
        StandPower standPower = ClientPowerCache.getPower(PowerClass.STAND);
        if(standPower == null){
            standPower = StandPower.get(mc.player);
        }
        if (standPower == null || !(standPower.getPowerType() instanceof DaWaeEntityStandType)) return;
        mc.setScreen(new SelectSoundScreen());
    }

    @Override
    protected void init() {
        standPower = ClientPowerCache.getPower(PowerClass.STAND);
        if(standPower == null){
            Minecraft mc = Minecraft.getInstance();
            standPower = StandPower.get(mc.player);
        }
        if (standPower != null) {
            StandSkinsLoader skinLoader = StandSkinsLoader.getInstance();
            standSkin = skinLoader.getSkin(standPower);
            if (standSkin != null) {
                texture = standSkin.getTexture(DEFAULT_TEXTURE);
            }
            Optional<OwnSoundEffect> optional = standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get());
            hoveredSlotIndex = optional.map(ownSoundEffect -> ownSoundEffect.getInnerSound().ordinal()).orElse(-1);

        }else {
            hoveredSlotIndex = -1;
        }
        if (texture == null) {
            texture = DEFAULT_TEXTURE;
        }


        sounds.clear();
        // AM I GONNA ADD A FILTER FOR "BROKEN SOUNDS"??!!
        sounds.addAll(Arrays.stream(DaSilentUtil.DaSoundsWae.values()).toList());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (standPower == null || sounds.isEmpty()) {
            onClose();
            return;
        }
        if (!isAbilityKeyDown()) {
            confirmSelection();
            return;
        }
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        float width = 256;
        float height = 256;
        float x = (this.width - width) / 2f;
        float y = (this.height - height) / 2f;
        PoseStack pose = guiGraphics.pose();
        ResourceLocation texture = DEFAULT_TEXTURE;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int textColor = standSkin != null ? standSkin.getColors().secondary(): 0xFFFFFFFF;
        boolean ignoreMouse = checkIsIgnoringMouse(mouseX, mouseY);

        Optional<OwnSoundEffect> optional = standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get());
        int slotIndex = optional.map(ownSoundEffect -> ownSoundEffect.getInnerSound().ordinal()).orElse(-1);
        hoveredSlotIndex = ignoreMouse ? slotIndex : getSlotIndexAt(mouseX, mouseY);
        int n = sounds.size();
        float angle0 = 0;
        float fill = 1f / n;
        float angleStep = 2 * (float) Math.PI * fill;
        if (COUNTER_CLOCKWISE) {
            angleStep = -angleStep;
            fill = -fill;
        }
        for (int i = 0; i < n; i++){
            DaSilentUtil.DaSoundsWae soundsWae = sounds.get(i);
            boolean highlight = i == hoveredSlotIndex;
            float alpha =  highlight ? 0.5f : 0.05f;
            if (highlight) {
                pose.pushPose();
                pose.translate((float) this.width / 2, (float) this.height / 2, 0);
                pose.scale(1.1f, 1.1f, 1);
                pose.translate((float) -this.width / 2, (float) -this.height / 2, 10);
            }
            BlitFloat.blitRadial(pose, Minecraft.getInstance(), texture,
                    x, y, width, height, 0,
                    angle0, fill, ARGB.color(alpha,textColor));
            angle0 += angleStep;
            if (highlight) {
                pose.popPose();
            }
            int[] iconPos = posAtSector(i, n, 75);

            guiGraphics.renderFakeItem(new ItemStack(DaSilentUtil.getSpriteItem(soundsWae)),iconPos[0], iconPos[1]);
        }
        RenderSystem.disableBlend();
        renderHoveredSound(guiGraphics,mouseX,mouseY);


    }

    public boolean checkIsIgnoringMouse(int mouseX, int mouseY) {
//		long window = minecraft.getWindow().getWindow();
        if (mouseIgnorePos != null && (mouseIgnorePos[0] != mouseX || mouseIgnorePos[1] != mouseY)) {
            mouseIgnorePos = null;
        }
        return mouseIgnorePos != null;
    }

    public int getSlotIndexAt(int mouseX, int mouseY) {
        int xCenter = this.width / 2;
        int yCenter = this.height / 2;
        if (xCenter == mouseX && yCenter == mouseY) {
            return -1;
        }
        int xOffs = mouseX - xCenter;
        int yOffs = mouseY - yCenter;
        double angle = Mth.atan2(xOffs, -yOffs); // [0; 2*PI)
        if (COUNTER_CLOCKWISE) {
            angle = 2 * Math.PI - angle;
        }
        if (angle < 0) angle += 2 * Math.PI;
        if (angle >= 2 * Math.PI) angle -= 2 * Math.PI;
        return Mth.floor(sounds.size() * angle / (2 * Math.PI));
    }

    protected int[] posAtSector(int index, int count, double distFromCenter) {
        Window window = minecraft.getWindow();
        double angle = (index + 0.5) * 2 * Math.PI / count;
        if (COUNTER_CLOCKWISE) {
            angle = 2 * Math.PI - angle;
        }
        double width = window.getGuiScaledWidth();
        double height = window.getGuiScaledHeight();
        double xpos = width / 2 + Math.sin(angle) * distFromCenter;
        double ypos = height / 2 - Math.cos(angle) * distFromCenter;
        return new int[] { (int) xpos-7, (int) ypos-7 };
    }

    protected void renderHoveredSound(GuiGraphics guiGraphics, int mouseX, int mouseY){
        tooltip.clear();
        if (hoveredSlotIndex < 0) return;
        DaSilentUtil.DaSoundsWae soundsWae = sounds.get(hoveredSlotIndex);
        String component = "ripples_balls.wae.sounds.";
        component = component.concat(soundsWae.name().toLowerCase());
        tooltip.add(Component.translatable(component).withStyle(ChatFormatting.BLACK));
        standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
            String amount = "ripples_balls.sound_amount";
            tooltip.add(Component.translatable(amount,effect.getAmount(soundsWae)).withStyle(ChatFormatting.GRAY));
        });
        TooltipParams.set(TooltipParams.paperStyle());
        guiGraphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;

        switch (button) {
            case InputConstants.MOUSE_BUTTON_LEFT -> {
                hoveredSlotIndex = getSlotIndexAt((int) mouseX, (int) mouseY);
                confirmSelection();
                return true;
            }
            case InputConstants.MOUSE_BUTTON_RIGHT -> {
                onClose();
                return true;
            }
        }

        return false;
    }

    public void confirmSelection(){
        if(hoveredSlotIndex >= 0 && hoveredSlotIndex<sounds.size()){
            StandPower standPower = ClientPowerCache.getPower(PowerClass.STAND);
            if(standPower != null){
                standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(ownSoundEffect -> ownSoundEffect.setInnerSound(sounds.get(hoveredSlotIndex)));
                PacketDistributor.sendToServer(new SelectOwnSoundScreenPacket(sounds.get(hoveredSlotIndex)));
            }
        }
        onClose();
    }

    protected boolean isAbilityKeyDown() {
        InputConstants.Key abilityKey = InputHandler.getInstance().vanillaKeybinds.useAbility.getKey();
        if (abilityKey == null) return true;

        long window = minecraft.getWindow().getWindow();
        if (abilityKey.getType() == InputConstants.Type.KEYSYM) {
            return InputConstants.isKeyDown(window, abilityKey.getValue());
        }
        if (abilityKey.getType() == InputConstants.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, abilityKey.getValue()) == GLFW.GLFW_PRESS;
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {}

}