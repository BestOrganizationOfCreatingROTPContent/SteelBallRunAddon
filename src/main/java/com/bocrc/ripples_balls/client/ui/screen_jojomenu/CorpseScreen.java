package com.bocrc.ripples_balls.client.ui.screen_jojomenu;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entityrenderer.CorpseRenderer;
import com.bocrc.ripples_balls.client.ui.screen_jojomenu.container.CorpseMenu;
import com.bocrc.ripples_balls.entity.CorpseEntity;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseInventory;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.IJojoMenuScreen;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.TabCategory;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.client.ui.utils.tooltip.TooltipParams;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector2f;

import java.util.List;

public class CorpseScreen extends AbstractContainerScreen<CorpseMenu> implements IJojoMenuScreen {
    public static final ResourceLocation WINDOW = RipplesAddon.resLoc("textures/gui/paper_style/sbr_corpse.png");

    private CorpseEntity corpse;
    private Quaternionf rotation = new Quaternionf();

    protected TabCategory category;
    protected Tab tab;

    protected CorpseMenu menu;

    public CorpseScreen(CorpseMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        tab = SBRMenuTabs.CORPSE_TAB;
        category = tab.getCategory();
        this.menu = menu;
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
        super.init();
        this.leftPos -= 25;
        this.topPos -= 30;
        this.corpse = new CorpseEntity(this.minecraft.level, 0, 0, 0);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if (hoveredSlot != null)
            renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics guiGraphics, int x, int y) {
        if (!menu.getCarried().isEmpty() || hoveredSlot == null || !hoveredSlot.hasItem()) return;
        List<Component> lines = getTooltipFromContainerItem(hoveredSlot.getItem()).stream().map(line -> {
            MutableComponent paper = Component.empty();
            for (Component part : line.toFlatList()) {
                TextColor color = part.getStyle().getColor();
                paper.append(color == null || color.getValue() == 0xFFFFFF? part.copy().withStyle(ChatFormatting.BLACK)
                        : color.getValue() == 0xAAAAAA? part.copy().withStyle(ChatFormatting.DARK_GRAY)
                        : color.getValue() == 0xFFFF55? part.copy().withStyle(ChatFormatting.GOLD)
                        : part);
            }
            return (Component) paper;
        }).toList();
        int width = lines.stream().mapToInt(font::width).max().orElse(0);
        TooltipParams.set(TooltipParams.paperStyle(1));
        guiGraphics.renderTooltip(font, lines, hoveredSlot.getItem().getTooltipImage(), hoveredSlot.getItem(),
                leftPos + hoveredSlot.x + 8 < getWindowX(this) + getWindowWidth() / 2? Math.max(getWindowX(this) - width - 6, 4) - 12: getWindowX(this) + getWindowWidth() - 7, y);
    }

    @Override
    protected void renderSlot(GuiGraphics guiGraphics, Slot slot) {
        super.renderSlot(guiGraphics, slot);
        int width = 20;
        int height = 20;
        BlitFloat.blit(guiGraphics.pose(), Minecraft.getInstance(), CorpseMenu.TEXTURE,
                slot.x - width / 20.0f, slot.y - height / 20.0f, width, height, 0, 0, 0,
                width, height, 20, 20, BlitFloat.NO_TINT);

        if (slot.hasItem() || !(slot instanceof SlotItemHandler handlerSlot)) return;

        ItemStack part = switch (handlerSlot.getSlotIndex()) {
            case 0 -> AddonItems.SAINTS_SKULL.toStack();
            case 1 -> AddonItems.SAINTS_EYE.toStack();
            case 2 -> AddonItems.SAINTS_BODY.toStack();
            case 3 -> AddonItems.SAINTS_SPINE.toStack();
            case 4 -> AddonItems.SAINTS_HEART.toStack();
            case 5 -> AddonItems.SAINTS_RIGHT_ARM.toStack();
            case 6 -> AddonItems.SAINTS_LEFT_ARM.toStack();
            case 7 -> AddonItems.SAINTS_RIGHT_LEG.toStack();
            case 8 -> AddonItems.SAINTS_LEFT_LEG.toStack();
            default -> ItemStack.EMPTY;
        };
        guiGraphics.renderFakeItem(part, slot.x, slot.y);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, 200);
        guiGraphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, 0xA0EEF0F2);
        guiGraphics.pose().popPose();
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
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

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBlurredBackground(partialTick);
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderTransparentBackground(GuiGraphics guiGraphics) {
        guiGraphics.fillGradient(0, 0, this.width, this.height, 0x40000000, 0x40000000);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {}

    protected void renderContents(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        float scale = 90.0f;
        renderCorpse(guiGraphics,
                getWindowWidth() / 2.0f,
                getWindowHeight() / 2.0f + AddonEntityTypes.CORPSE.get().getHeight() * scale / 2.0f,
                scale, mouseX, mouseY);
        renderTextLabels(guiGraphics, 100);
    }

    protected void renderTextLabels(GuiGraphics guiGraphics, float zOffset) {
        renderText(guiGraphics, getWindowWidth() - 60, 30, zOffset, Component.translatable("ripples_balls.menu.player.skull"));
        renderText(guiGraphics, 60, 30, zOffset, Component.translatable("ripples_balls.menu.player.eyes"));

        renderText(guiGraphics, 95, 75, zOffset, Component.translatable("ripples_balls.menu.player.body"));
        renderText(guiGraphics, 105, 115, zOffset, Component.translatable("ripples_balls.menu.player.spine"));
        renderText(guiGraphics, getWindowWidth() - 90, 80, zOffset, Component.translatable("ripples_balls.menu.player.heart"));

        renderText(guiGraphics, 40, 80, zOffset, Component.translatable("ripples_balls.menu.player.right_arm"));
        renderText(guiGraphics, getWindowWidth() - 40, 80, zOffset, Component.translatable("ripples_balls.menu.player.left_arm"));

        renderText(guiGraphics, 50, 160, zOffset, Component.translatable("ripples_balls.menu.player.right_leg"));
        renderText(guiGraphics, getWindowWidth() - 50, 160, zOffset, Component.translatable("ripples_balls.menu.player.left_leg"));
    }

    @SuppressWarnings("unchecked")
    protected void renderCorpse(GuiGraphics guiGraphics, float windowPosX, float windowPosY, float scale, int mouseX, int mouseY) {
        windowPosX = Math.clamp(windowPosX, 0, getWindowWidth());
        windowPosY = Math.clamp(windowPosY, 0, getWindowHeight());
        float posX = windowPosX + getWindowX(this);
        float posY = windowPosY + getWindowY(this);

        Vector2f pivot = getPivot(posX, posY);
        Quaternionf finalRotation = new Quaternionf()
                .rotateY(-(mouseX - pivot.x) / (this.width / 2.0f) / (2.0f * (float)Math.PI))
                .rotateX(-(mouseY - pivot.y) / (this.height / 2.0f) / (2.0f * (float)Math.PI) / 2);

        if (!finalRotation.equals(rotation)) {
            var dot = rotation.dot(finalRotation);

            rotation.nlerpIterative(finalRotation, dot * 0.02f, 0.1f);
        }

        guiGraphics.flush();
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher renderManager = Minecraft.getInstance().getEntityRenderDispatcher();
        CorpseRenderer renderer = (CorpseRenderer) renderManager.renderers.get(AddonEntityTypes.CORPSE.get());
        drawCorpse(guiGraphics, renderer, posX, posY, scale);

        if (hoveredSlot instanceof SlotItemHandler handlerSlot && hoveredSlot.hasItem()) {
            CorpseRenderer.onlyPart = CorpseInventory.CorpseParts.values()[handlerSlot.getSlotIndex() + 1];
            CorpseRenderer.flatColor = 0xFF000000;
            drawCorpse(guiGraphics, renderer, posX - 1, posY, scale);
            drawCorpse(guiGraphics, renderer, posX + 1, posY, scale);
            drawCorpse(guiGraphics, renderer, posX, posY - 1, scale);
            drawCorpse(guiGraphics, renderer, posX, posY + 1, scale);
            CorpseRenderer.flatColor = 0;
            drawCorpse(guiGraphics, renderer, posX, posY, scale);
            CorpseRenderer.onlyPart = null;
        }

        Lighting.setupFor3DItems();
        renderManager.setRenderShadow(true);
    }

    private void drawCorpse(GuiGraphics guiGraphics, CorpseRenderer renderer, float posX, float posY, float scale) {
        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();
        poseStack.translate(posX, posY, 50);
        poseStack.scale(scale, -scale, scale);
        poseStack.mulPose(rotation);
        RenderSystem.runAsFancy(() -> renderer.render(this.corpse, 0, 1, poseStack,
                Minecraft.getInstance().renderBuffers().bufferSource(), 15728880));
        guiGraphics.flush();
        poseStack.popPose();
    }

    protected Vector2f getPivot(float posX, float posY) {
        return new Vector2f(this.width / 2.0f, this.height / 2.0f);
    }

    protected void renderText(GuiGraphics guiGraphics, float windowPosX, float windowPosY, float posZ, Component component) {
        PoseStack poseStack = guiGraphics.pose();

        windowPosX -= minecraft.font.width(component) / 2.0f;
        windowPosY -= minecraft.font.lineHeight / 2.0f;
        windowPosX = Math.clamp(windowPosX, 0, getWindowWidth());
        windowPosY = Math.clamp(windowPosY, 0, getWindowHeight());
        float posX = windowPosX + getWindowX(this);
        float posY = windowPosY + getWindowY(this);

        poseStack.pushPose();
        poseStack.translate(0, 0, posZ);

        drawTextBackGround(guiGraphics, posX, posY, component);

        guiGraphics.drawString(minecraft.font, component, (int)posX, (int)posY, 0xffffff, false);
        guiGraphics.flush();

        poseStack.popPose();
    }

    protected void drawTextBackGround(GuiGraphics guiGraphics, float posX, float posY, Component component) {
        Matrix4f matrix4f = guiGraphics.pose().last().pose();
        VertexConsumer vertexConsumer = guiGraphics.bufferSource().getBuffer(RenderType.guiOverlay());

        RenderSystem.disableDepthTest();

        float inflate = 1.0f;

        vertexConsumer.addVertex(matrix4f, posX - inflate, posY - inflate, 0).setColor(0xff000000);
        vertexConsumer.addVertex(matrix4f, posX - inflate, posY + minecraft.font.lineHeight + inflate, 0).setColor(0xff000000);
        vertexConsumer.addVertex(matrix4f, posX + minecraft.font.width(component) + inflate, posY + minecraft.font.lineHeight + inflate, 0).setColor(0xff000000);
        vertexConsumer.addVertex(matrix4f, posX + minecraft.font.width(component) + inflate, posY - inflate, 0).setColor(0xff000000);


        RenderSystem.enableDepthTest();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (clickTab(mouseX, mouseY, button, this)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Nullable
    protected Slot findSlot(double mouseX, double mouseY) {
        for (int i = 0; i < this.menu.slots.size(); i++) {
            Slot slot = this.menu.slots.get(i);

            if (this.isHovering(slot, mouseX, mouseY)) {
                return slot;
            }
        }
        return null;
    }

    protected boolean isHovering(Slot slot, double mouseX, double mouseY) {
        return this.isHovering(slot.x, slot.y, 20, 20, mouseX, mouseY);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
