package com.bocrc.ripples_balls.client.ui;

import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.ActSelectAbility;
import com.bocrc.ripples_balls.network.toServer.SelectActPacket;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.bocrc.ripples_balls.powersystem.standpower.act.client.ClientActCache;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderState;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.client.standskin.StandSkinsScreen;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.client.ui.ScreenLetsUseWASD;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.client.ui.utils.tooltip.TooltipParams;
import com.github.standobyte.jojo.core.JojoMod;
import com.github.standobyte.jojo.powersystem.Moveset;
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
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ActSelectionWheel extends Screen implements ScreenLetsUseWASD {
    protected static final ResourceLocation DEFAULT_TEXTURE = JojoMod.resLoc("textures/ability_wheel.png");
    protected static final boolean COUNTER_CLOCKWISE = true;
    protected final List<ActSelectAbility> acts = new ArrayList<>();
    protected final List<Component> tooltipLines = new ArrayList<>(2);
    protected StandSkin standSkin;
    protected StandPower standPower;
    @Nullable protected int[] mouseIgnorePos = null;
    protected int hoveredIndex = -1;

    public ActSelectionWheel() {
        super(Component.translatable("ripples_balls.screen.act_selection_wheel"));
    }

    public static void openWheel() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) return;
        StandPower standPower = ClientPowerCache.getPower(PowerClass.STAND);
        if (standPower == null || !(standPower.getPowerType() instanceof ActedStandType)) return;
        mc.setScreen(new ActSelectionWheel());
    }

    @Override
    protected void init() {
        standPower = ClientPowerCache.getPower(PowerClass.STAND);
        if (standPower == null || !(standPower.getPowerType() instanceof ActedStandType)) return;

        standSkin = StandSkinsLoader.getInstance().getSkin(standPower);
        mouseIgnorePos = new int[]{ClientUtil.getScreenMouseX(), ClientUtil.getScreenMouseY()};

        acts.clear();
        Moveset moveset = standPower.getMoveset();
        if (moveset != null) {
            moveset.abilities.values().stream()
                    .filter(ActSelectAbility.class::isInstance)
                    .map(ActSelectAbility.class::cast)
                    .sorted(Comparator.comparingInt(ActSelectAbility::getAct))
                    .forEach(acts::add);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (standPower == null || acts.isEmpty()) {
            onClose();
            return;
        }
        if (!summonKeyDown()) {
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

        hoveredIndex = checkIsIgnoringMouse(mouseX, mouseY) ? -1 : getIndexAt(mouseX, mouseY);

        int currentAct = ActDataStandEffect.currentAct(standPower);
        int maxUnlockedAct = ActDataStandEffect.canChangeAct(standPower) ? ActDataStandEffect.maxUnlockedAct(standPower) : 0;
        int n = acts.size();
        float angle0 = 0;
        float fill = 1f / n;
        float angleStep = 2 * (float) Math.PI * fill;
        if (COUNTER_CLOCKWISE) {
            angleStep = -angleStep;
            fill = -fill;
        }

        for (int i = 0; i < n; i++) {
            int act = acts.get(i).getAct();
            boolean locked = act > maxUnlockedAct;
            boolean highlight = i == hoveredIndex && !locked;
            float alpha = locked ? 0.15f : highlight ? 0.5f : 0.25f;
            int sectorTint = act == currentAct ? ARGB.color(alpha, 0xFF7DFF7D) : ARGB.white(alpha);

            if (highlight) {
                pose.pushPose();
                pose.translate(this.width / 2, this.height / 2, 0);
                pose.scale(1.1f, 1.1f, 1);
                pose.translate(-this.width / 2, -this.height / 2, 10);
            }
            BlitFloat.blitRadial(pose, Minecraft.getInstance(), DEFAULT_TEXTURE,
                    x, y, wheelSize, wheelSize, 0,
                    angle0, fill, sectorTint);
            angle0 += angleStep;
            if (highlight) {
                pose.popPose();
            }
        }
        RenderSystem.disableBlend();

        for (int i = 0; i < n; i++) {
            int act = acts.get(i).getAct();
            int[] modelPos = posAtSector(i, n, wheelSize * 0.3f);
            float modelScale = wheelSize * 0.08f * (i == hoveredIndex ? 1.15f : 1);
            renderActModel(guiGraphics, act, modelPos[0], modelPos[1], modelScale, act > maxUnlockedAct);
        }

        renderHoveredActName(guiGraphics, mouseX, mouseY, maxUnlockedAct);
    }

    protected void renderActModel(GuiGraphics guiGraphics, int act, int centerX, int centerY, float scale, boolean locked) {
        if (!(standPower.getPowerType() instanceof ActedStandType standType)) return;

        int tint = locked ? 0xFF404040 : BlitFloat.NO_TINT;
        ClientActCache.act = act;
        try {
            StandSkinsScreen.renderStandModel(guiGraphics, centerX, centerY + 1 * scale,
                    scale, 1, 0, 0, 0, 0,
                    standType, standSkin,
                    (StandEntityRenderer<?, StandEntityRenderState, ?> renderer, StandEntityRenderState renderState) ->
                            renderer.extractSkinMenuRenderState(renderState, standSkin, standType.getId(),
                                    0, tint, StandEntityRenderer.MenuType.STAND_SKINS));
        } finally {
            ClientActCache.act = -1;
        }
    }

    protected void renderHoveredActName(GuiGraphics guiGraphics, int mouseX, int mouseY, int maxUnlockedAct) {
        tooltipLines.clear();
        if (hoveredIndex < 0 || hoveredIndex >= acts.size()) return;

        ActSelectAbility act = acts.get(hoveredIndex);
        MutableComponent name = act.getName(standPower).copy().withStyle(ChatFormatting.BLACK);
        if (((ActedStandType) standPower.getPowerType()).getMaxAct() == 0) {
            name.withStyle(ChatFormatting.OBFUSCATED);
        }
        tooltipLines.add(name);
        if (act.getAct() > maxUnlockedAct) {
            tooltipLines.add(Component.translatable("ripples_balls.act_wheel.locked").withStyle(ChatFormatting.DARK_GRAY));
        }
        TooltipParams.set(TooltipParams.paperStyle());
        guiGraphics.renderComponentTooltip(font, tooltipLines, mouseX, mouseY);
    }

    protected boolean summonKeyDown() {
        InputConstants.Key summonKey = InputHandler.getInstance().vanillaKeybinds.summonStand.getKey();
        if (summonKey == null) return true;

        long window = minecraft.getWindow().getWindow();
        if (summonKey.getType() == InputConstants.Type.KEYSYM) {
            return InputConstants.isKeyDown(window, summonKey.getValue());
        }
        if (summonKey.getType() == InputConstants.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(window, summonKey.getValue()) == GLFW.GLFW_PRESS;
        }
        return true;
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

    public boolean checkIsIgnoringMouse(int mouseX, int mouseY) {
        if (mouseIgnorePos != null && (mouseIgnorePos[0] != mouseX || mouseIgnorePos[1] != mouseY)) {
            mouseIgnorePos = null;
        }
        return mouseIgnorePos != null;
    }

    public int getIndexAt(int mouseX, int mouseY) {
        if (acts.isEmpty()) return -1;
        int xOffs = mouseX - this.width / 2;
        int yOffs = mouseY - this.height / 2;
        if (xOffs == 0 && yOffs == 0) return -1;

        double angle = Mth.atan2(xOffs, -yOffs);
        if (COUNTER_CLOCKWISE) {
            angle = 2 * Math.PI - angle;
        }
        if (angle < 0) angle += 2 * Math.PI;
        if (angle >= 2 * Math.PI) angle -= 2 * Math.PI;
        return Mth.floor(acts.size() * angle / (2 * Math.PI));
    }

    public void confirmSelection() {
        if (hoveredIndex >= 0 && hoveredIndex < acts.size()) {
            selectAct(acts.get(hoveredIndex));
        }
        onClose();
    }

    protected void selectAct(ActSelectAbility ability) {
        int act = ability.getAct();
        if (act > ActDataStandEffect.maxUnlockedAct(standPower) || act == ActDataStandEffect.currentAct(standPower) || !ActDataStandEffect.canChangeAct(standPower)) return;

        PacketDistributor.sendToServer(new SelectActPacket(act));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;

        switch (button) {
            case InputConstants.MOUSE_BUTTON_LEFT -> {
                hoveredIndex = getIndexAt((int) mouseX, (int) mouseY);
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

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    }
}
