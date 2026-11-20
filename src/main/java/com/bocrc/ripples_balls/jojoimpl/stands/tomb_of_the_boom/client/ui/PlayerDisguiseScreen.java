package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.ui;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.TotBDisguiseLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.component.ResolvableProfile;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class PlayerDisguiseScreen extends Screen {
    private static final Component CONFIRM;
    private static final Minecraft mc = Minecraft.getInstance();

    private EditBox searchBox;
    private static final int BOX_WIDTH = 100;
    private static final int BOX_HEIGHT = 20;
    private static final int SPACING = 5;
    @Nullable private ResolvableProfile disguise;
    private Button confirmButton;

    protected PlayerDisguiseScreen(Component title) {
        super(title);
    }

    public PlayerDisguiseScreen() {
        this(Component.translatable(String.format("%s.screen.totb_player_disguise", RipplesAddon.MOD_ID)));
    }

    @Override
    protected void init() {

        if (mc.player != null)
            this.disguise = TotBDisguiseLayer.getDisguise(mc.player);

        int y = this.height / 3;
        int x = (this.width - BOX_WIDTH) / 2;

        for (AbstractWidget widget: initWidgets()) {
            widget.setPosition(x, y);
            addRenderableWidget(widget);
            y += widget.getHeight() + SPACING;
        }

        super.init();
    }

    private List<AbstractWidget> initWidgets() {
        List<AbstractWidget> widgets = new ArrayList<>();

        this.searchBox = new EditBox(this.font, BOX_WIDTH, BOX_HEIGHT, Component.empty());
        this.searchBox.setMaxLength(16);
        if (disguise != null)
            this.searchBox.setValue(disguise.gameProfile().getName());
        widgets.add(searchBox);

        this.confirmButton = Button.builder(CONFIRM, onPress -> {
                    if (mc.player != null) {
                        String nickname = this.searchBox.getValue();
                        // ya ne neiroset'
                        // Made with Bob
                        TotBDisguiseLayer.setDisguise(nickname);
                    }
                    this.onClose();
                })
                .size(BOX_WIDTH, BOX_HEIGHT)
                .build();
        widgets.add(confirmButton);

        return widgets;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        for (Renderable renderable: this.renderables) {
            if (renderable == searchBox) {
                renderTextAbove(guiGraphics, (AbstractWidget) renderable, Component.translatable(RipplesAddon.resLoc("gui.totb_disguise.search_box_hint").toLanguageKey()));
            }
        }
    }

    protected void renderTextAbove(GuiGraphics guiGraphics, AbstractWidget widget, Component component) {
        PoseStack poseStack = guiGraphics.pose();

        int posX = widget.getX();
        int posY = widget.getY() - SPACING - this.font.lineHeight;

        poseStack.pushPose();

        guiGraphics.drawString(mc.font, component, posX, posY, 0xffffff, true);
        guiGraphics.flush();

        poseStack.popPose();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    static {
        CONFIRM = Component.translatable(RipplesAddon.resLoc("gui.totb_disguise.confirm").toLanguageKey());
    }
}
