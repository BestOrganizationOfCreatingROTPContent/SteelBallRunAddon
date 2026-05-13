package com.bocrc.ripples_balls.client.ui.screen_jojomenu;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entitymodel.CorpseModel;
import com.bocrc.ripples_balls.entity.CorpseEntity;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.IJojoMenuScreen;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.TabCategory;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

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
    }

    protected void renderContents(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        float scale = 90.0f;
        renderCorpse(guiGraphics, width / 2.0f, height / 2.0f + AddonEntityTypes.CORPSE.get().getHeight() * scale / 2.0f, scale, mouseX, mouseY);
    }

    @SuppressWarnings("unchecked")
    protected void renderCorpse(GuiGraphics guiGraphics, float posX, float posY, float scale, int mouseX, int mouseY) {
        PoseStack poseStack = guiGraphics.pose();

        Vector2f pivot = getPivot(posX, posY);
        Quaternionf rotation = new Quaternionf()
                .rotateY(-(mouseX - pivot.x) / (this.width / 2.0f) / (4.0f * (float)Math.PI))
                .rotateX(-(mouseY - pivot.y) / (this.height / 2.0f) / (4.0f * (float)Math.PI));

        poseStack.pushPose();
        poseStack.translate(posX, posY, 350);
        poseStack.scale(scale, -scale, scale);
        poseStack.mulPose(rotation);
        guiGraphics.flush();
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher renderManager = Minecraft.getInstance().getEntityRenderDispatcher();
        SimpleEntityRenderer<CorpseEntity, CorpseModel> renderer = (SimpleEntityRenderer<CorpseEntity, CorpseModel>) renderManager.renderers.get(AddonEntityTypes.CORPSE.get());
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

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (clickTab(mouseX, mouseY, button, this)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }
}