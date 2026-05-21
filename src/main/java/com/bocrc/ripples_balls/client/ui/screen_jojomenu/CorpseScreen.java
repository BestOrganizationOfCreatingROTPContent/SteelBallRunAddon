package com.bocrc.ripples_balls.client.ui.screen_jojomenu;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entityrenderer.CorpseRenderer;
import com.bocrc.ripples_balls.client.ui.screen_widget.CorpseSlot;
import com.bocrc.ripples_balls.entity.CorpseEntity;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseHolder;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.IJojoMenuScreen;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.TabCategory;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector2f;

public class CorpseScreen extends Screen implements IJojoMenuScreen {
    public static final ResourceLocation WINDOW = RipplesAddon.resLoc("textures/gui/paper_style/sbr_corpse.png");

    private CorpseEntity corpse;

    protected TabCategory category;
    protected Tab tab;

    public CorpseScreen(Component title, TabCategory category, Tab tab) {
        super(title);
        this.category = category;
        this.tab = tab;
    }

    @Override
    public TabCategory getTabCategory() {
        return category;
    }

    @Override
    public Tab getTab() {
        return tab;
    }

    @Override
    protected void init() {
        this.corpse = new CorpseEntity(this.minecraft.level, 0, 0, 0);

        addCorpseSlot(getWindowWidth() - 60, 30, CorpseHolder.CorpseParts.SKULL);
        addCorpseSlot(60, 30, CorpseHolder.CorpseParts.EYES);

        addCorpseSlot(95, 75, CorpseHolder.CorpseParts.BODY);
        addCorpseSlot(105, 115, CorpseHolder.CorpseParts.SPINE);
        addCorpseSlot(getWindowWidth() - 90, 80, CorpseHolder.CorpseParts.HEART);

        addCorpseSlot(40, 80, CorpseHolder.CorpseParts.RIGHT_ARM);
        addCorpseSlot(getWindowWidth() - 40, 80, CorpseHolder.CorpseParts.LEFT_ARM);

        addCorpseSlot(50, 160, CorpseHolder.CorpseParts.RIGHT_LEG);
        addCorpseSlot(getWindowWidth() - 50, 160, CorpseHolder.CorpseParts.LEFT_LEG);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        int x = getWindowX(this);
        int y = getWindowY(this);
        int width = getWindowWidth();
        int height = getWindowHeight();
        BlitFloat.blit(guiGraphics.pose(), Minecraft.getInstance(), WINDOW,
                x, y, width, height, 0, 0, 0,
                width, height, 256, 256, BlitFloat.NO_TINT);

        renderContents(guiGraphics, mouseX, mouseY);

        renderTabs(guiGraphics, this);
        renderTabTooltip(guiGraphics, this, mouseX, mouseY);

        for(Renderable renderable : this.renderables) {
            renderable.render(guiGraphics, mouseX, mouseY, partialTick);
        }
    }

    protected void renderContents(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        float scale = 90.0f;
        renderCorpse(guiGraphics,
                getWindowWidth() / 2.0f,
                getWindowHeight() / 2.0f + AddonEntityTypes.CORPSE.get().getHeight() * scale / 2.0f,
                scale, mouseX, mouseY);

        renderText(guiGraphics, getWindowWidth() - 60, 30, Component.translatable("ripples_balls.menu.player.skull"));
        renderText(guiGraphics, 60, 30, Component.translatable("ripples_balls.menu.player.eyes"));

        renderText(guiGraphics, 95, 75, Component.translatable("ripples_balls.menu.player.body"));
        renderText(guiGraphics, 105, 115, Component.translatable("ripples_balls.menu.player.spine"));
        renderText(guiGraphics, getWindowWidth() - 90, 80, Component.translatable("ripples_balls.menu.player.heart"));

        renderText(guiGraphics, 40, 80, Component.translatable("ripples_balls.menu.player.right_arm"));
        renderText(guiGraphics, getWindowWidth() - 40, 80, Component.translatable("ripples_balls.menu.player.left_arm"));

        renderText(guiGraphics, 50, 160, Component.translatable("ripples_balls.menu.player.right_leg"));
        renderText(guiGraphics, getWindowWidth() - 50, 160, Component.translatable("ripples_balls.menu.player.left_leg"));
    }

    @SuppressWarnings("unchecked")
    protected void renderCorpse(GuiGraphics guiGraphics, float windowPosX, float windowPosY, float scale, int mouseX, int mouseY) {
        PoseStack poseStack = guiGraphics.pose();

        windowPosX = Math.clamp(windowPosX, 0, getWindowWidth());
        windowPosY = Math.clamp(windowPosY, 0, getWindowHeight());
        float posX = windowPosX + getWindowX(this);
        float posY = windowPosY + getWindowY(this);

        Vector2f pivot = getPivot(posX, posY);
        Quaternionf rotation = new Quaternionf()
                .rotateY(-(mouseX - pivot.x) / (this.width / 2.0f) / (2.0f * (float)Math.PI))
                .rotateX(-(mouseY - pivot.y) / (this.height / 2.0f) / (2.0f * (float)Math.PI));

        poseStack.pushPose();
        poseStack.translate(posX, posY, -50);
        poseStack.scale(scale, -scale, scale);
        poseStack.mulPose(rotation);
        guiGraphics.flush();
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher renderManager = Minecraft.getInstance().getEntityRenderDispatcher();
        CorpseRenderer renderer = (CorpseRenderer) renderManager.renderers.get(AddonEntityTypes.CORPSE.get());
        RenderSystem.runAsFancy(() -> renderer.render(this.corpse, 0, 1, poseStack,
                Minecraft.getInstance().renderBuffers().bufferSource(), 15728880)); // magic number
        guiGraphics.flush();
        Lighting.setupFor3DItems();

        renderManager.setRenderShadow(true);
        poseStack.popPose();
    }

    protected Vector2f getPivot(float posX, float posY) {
        return new Vector2f(this.width / 2.0f, this.height / 2.0f);
    }

    protected void renderText(GuiGraphics guiGraphics, float windowPosX, float windowPosY, Component component) {
        PoseStack poseStack = guiGraphics.pose();

        windowPosX -= minecraft.font.width(component) / 2.0f;
        windowPosY -= minecraft.font.lineHeight / 2.0f;
        windowPosX = Math.clamp(windowPosX, 0, getWindowWidth());
        windowPosY = Math.clamp(windowPosY, 0, getWindowHeight());
        float posX = windowPosX + getWindowX(this);
        float posY = windowPosY + getWindowY(this);


        drawTextBackGround(guiGraphics, posX, posY, component);

        poseStack.pushPose();

        guiGraphics.drawString(minecraft.font, component, (int)posX, (int)posY, 0xffffff, false);
        guiGraphics.flush();

        poseStack.popPose();
    }

    protected void drawTextBackGround(GuiGraphics guiGraphics, float posX, float posY, Component component) {
        Matrix4f matrix4f = guiGraphics.pose().last().pose();
        VertexConsumer vertexConsumer = guiGraphics.bufferSource().getBuffer(RenderType.guiOverlay());

        RenderSystem.disableDepthTest();

        float inflate = 1.0f;

        vertexConsumer.addVertex(matrix4f, posX - inflate, posY - inflate, 0.0f).setColor(0xff000000);
        vertexConsumer.addVertex(matrix4f, posX - inflate, posY + minecraft.font.lineHeight + inflate, 0.0f).setColor(0xff000000);
        vertexConsumer.addVertex(matrix4f, posX + minecraft.font.width(component) + inflate, posY + minecraft.font.lineHeight + inflate, 0.0f).setColor(0xff000000);
        vertexConsumer.addVertex(matrix4f, posX + minecraft.font.width(component) + inflate, posY - inflate, 0.0f).setColor(0xff000000);


        RenderSystem.enableDepthTest();
    }

    protected void addCorpseSlot(int windowPosX, int windowPosY, CorpseHolder.CorpseParts partType) {
        int width = 20;
        int height = 20;
        windowPosX -= width / 2;
        windowPosY += (int)(height * 0.75f) - minecraft.font.lineHeight;
        windowPosX = Math.clamp(windowPosX, 0, getWindowWidth());
        windowPosY = Math.clamp(windowPosY, 0, getWindowHeight());
        int posX = windowPosX + getWindowX(this);
        int posY = windowPosY + getWindowY(this);
        CorpseSlot button = new CorpseSlot(posX, posY, width, height, partType, this.minecraft.player);
        this.addRenderableWidget(button);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (clickTab(mouseX, mouseY, button, this)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}