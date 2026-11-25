package com.bocrc.ripples_balls.jojoimpl.stands.silent_way.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.OwnSoundEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.bocrc.ripples_balls.network.toServer.SelectOwnSoundScreenPacket;
import com.bocrc.ripples_balls.powersystem.standpower.type.DaWaeEntityStandType;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.client.ui.ScreenLetsUseWASD;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.client.ui.utils.tooltip.TooltipParams;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.core.JojoMod;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.v1_21_4_stuff.missingmethods.ARGB;
import com.mojang.blaze3d.platform.InputConstants;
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
    protected int hoveredSlotIndex = -1;

    @Nullable
    protected int[] mouseIgnorePos = null;

    public SelectSoundScreen() {
        super(Component.translatable("ripples_balls.screen.sound_selection_wheel"));
    }

    public static void openWheel() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) return;
        StandPower standPower = ClientPowerCache.getPower(PowerClass.STAND);
        if (standPower == null) {
            standPower = StandPower.get(mc.player);
        }
        if (standPower == null || !(standPower.getPowerType() instanceof DaWaeEntityStandType)) return;
        mc.setScreen(new SelectSoundScreen());
    }

    @Override
    protected void init() {
        standPower = ClientPowerCache.getPower(PowerClass.STAND);
        if (standPower == null) {
            Minecraft mc = Minecraft.getInstance();
            standPower = StandPower.get(mc.player);
        }
        if (standPower != null) {
            StandSkinsLoader skinLoader = StandSkinsLoader.getInstance();
            standSkin = skinLoader.getSkin(standPower);
            if (standSkin != null) {
                texture = standSkin.getTexture(DEFAULT_TEXTURE);
            }
        }
        if (texture == null) {
            texture = DEFAULT_TEXTURE;
        }

        mouseIgnorePos = new int[]{ClientUtil.getScreenMouseX(), ClientUtil.getScreenMouseY()};

        sounds.clear();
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

        float wheelSize = Math.min(320, this.height * 0.9f);
        float x = (this.width - wheelSize) / 2f;
        float y = (this.height - wheelSize) / 2f;
        PoseStack pose = guiGraphics.pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        hoveredSlotIndex = checkIsIgnoringMouse(mouseX, mouseY) ? -1 : getSlotIndexAt(mouseX, mouseY);

        Optional<OwnSoundEffect> optional = standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get());
        int currentSound = optional.map(ownSoundEffect -> ownSoundEffect.getInnerSound().ordinal()).orElse(-1);
        int n = sounds.size();
        float angle0 = 0;
        float fill = 1f / n;
        float angleStep = 2 * (float) Math.PI * fill;
        if (COUNTER_CLOCKWISE) {
            angleStep = -angleStep;
            fill = -fill;
        }

        for (int i = 0; i < n; i++) {
            DaSilentUtil.DaSoundsWae soundsWae = sounds.get(i);
            boolean highlight = i == hoveredSlotIndex;
            float alpha = highlight ? 0.5f : 0.25f;
            int sectorTint = i == currentSound ? ARGB.color(alpha, 0xFF7DFF7D) : ARGB.white(alpha);

            if (highlight) {
                pose.pushPose();
                pose.translate(this.width / 2f, this.height / 2f, 0);
                pose.scale(1.1f, 1.1f, 1);
                pose.translate(-this.width / 2f, -this.height / 2f, 10);
            }
            BlitFloat.blitRadial(pose, Minecraft.getInstance(), texture,
                    x, y, wheelSize, wheelSize, 0,
                    angle0, fill, sectorTint);
            angle0 += angleStep;
            if (highlight) {
                pose.popPose();
            }
            int[] iconPos = posAtSector(i, n, 75);

            guiGraphics.renderFakeItem(new ItemStack(DaSilentUtil.getSpriteItem(sounds.get(i))),iconPos[0], iconPos[1]);
        }
        RenderSystem.disableBlend();

        for (int i = 0; i < n; i++) {
            DaSilentUtil.DaSoundsWae soundsWae = sounds.get(i);
            int[] iconPos = posAtSector(i, n, wheelSize * 0.3f);
            if (i == hoveredSlotIndex) {
                pose.pushPose();
                pose.translate(iconPos[0], iconPos[1], 0);
                pose.scale(1.15f, 1.15f, 1);
                pose.translate(-iconPos[0], -iconPos[1], 0);
                guiGraphics.renderFakeItem(new ItemStack(DaSilentUtil.getSpriteItem(soundsWae)), iconPos[0] - 8, iconPos[1] - 8);
                pose.popPose();
            } else {
                guiGraphics.renderFakeItem(new ItemStack(DaSilentUtil.getSpriteItem(soundsWae)), iconPos[0] - 8, iconPos[1] - 8);
            }
        }

        renderHoveredSound(guiGraphics, mouseX, mouseY);
    }

    public boolean checkIsIgnoringMouse(int mouseX, int mouseY) {
        if (mouseIgnorePos != null && (mouseIgnorePos[0] != mouseX || mouseIgnorePos[1] != mouseY)) {
            mouseIgnorePos = null;
        }
        return mouseIgnorePos != null;
    }

    public int getSlotIndexAt(int mouseX, int mouseY) {
        if (sounds.isEmpty()) return -1;
        int xOffs = mouseX - this.width / 2;
        int yOffs = mouseY - this.height / 2;
        if (xOffs == 0 && yOffs == 0) return -1;

        double angle = Mth.atan2(xOffs, -yOffs);
        if (COUNTER_CLOCKWISE) {
            angle = 2 * Math.PI - angle;
        }
        if (angle < 0) angle += 2 * Math.PI;
        if (angle >= 2 * Math.PI) angle -= 2 * Math.PI;
        return Mth.floor(sounds.size() * angle / (2 * Math.PI));
    }

    protected int[] posAtSector(int index, int count, double distFromCenter) {
        double angle = (index + 0.5) * 2 * Math.PI / count;
        if (COUNTER_CLOCKWISE) {
            angle = 2 * Math.PI - angle;
        }
        double xpos = this.width / 2d + Math.sin(angle) * distFromCenter;
        double ypos = this.height / 2d - Math.cos(angle) * distFromCenter;
        return new int[]{(int) xpos, (int) ypos};
    }

    protected void renderHoveredSound(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        tooltip.clear();
        if (hoveredSlotIndex < 0 || hoveredSlotIndex >= sounds.size()) return;
        DaSilentUtil.DaSoundsWae soundsWae = sounds.get(hoveredSlotIndex);
        String component = "ripples_balls.wae.sounds.";
        component = component.concat(soundsWae.name().toLowerCase());
        tooltip.add(Component.translatable(component).withStyle(ChatFormatting.BLACK));
        if (soundsWae != DaSilentUtil.DaSoundsWae.NONE) {
            standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                String amount = "ripples_balls.sound_amount";
                tooltip.add(Component.translatable(amount, effect.getAmount(soundsWae)).withStyle(ChatFormatting.GRAY));
            });
        }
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

    public void confirmSelection() {
        if (hoveredSlotIndex >= 0 && hoveredSlotIndex < sounds.size()) {
            StandPower standPower = ClientPowerCache.getPower(PowerClass.STAND);
            if (standPower != null) {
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
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    }
}
