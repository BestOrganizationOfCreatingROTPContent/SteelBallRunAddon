package com.bocrc.ripples_balls.client.ui.screen_widget;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseHolder;
import com.bocrc.ripples_balls.network.toServer.CorpseSlotPacket;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.PaperButton;
import com.github.standobyte.jojo.client.ui.screen_widgets.ItemButton;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class CorpseSlot extends ItemButton {
    // todo change textures
    protected static final WidgetSprites SPRITES = new WidgetSprites(
            PaperButton.ENABLED,
            PaperButton.DISABLED,
            PaperButton.FOCUS_HIGHLIGHT);

    protected final CorpseHolder.CorpseParts partType;

    public CorpseSlot(int pX, int pY, int pWidth, int pHeight, CorpseHolder.CorpseParts partType, Player player) {
        super(pX, pY, pWidth, pHeight, CorpseHolder.get(player).getPartOrEmpty(partType),
                button -> {
                    if (!CorpseHolder.get(player).getPartOrEmpty(partType).equals(ItemStack.EMPTY))
                        player.swing(InteractionHand.MAIN_HAND);
                    PacketDistributor.sendToServer(new CorpseSlotPacket(partType));
                    ((ItemButton)button).item = ItemStack.EMPTY;
                });
        this.partType = partType;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, this.alpha);
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        guiGraphics.blitSprite(SPRITES.get(this.active, this.isHoveredOrFocused()), this.getX(), this.getY(), this.getWidth(), this.getHeight());
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        int i = this.getFGColor();
        this.renderString(guiGraphics, minecraft.font, i | Mth.ceil(this.alpha * 255.0F) << 24);

        int itemX = getX() + (width - 16) / 2;
        int itemY = getY() + (height - 16) / 2;
        guiGraphics.renderItem(this.item, itemX, itemY);
        guiGraphics.renderItemDecorations(Minecraft.getInstance().font, this.item, itemX, itemY);
    }

    @Override
    public void playDownSound(SoundManager handler) {
        // todo change sound
        handler.play(SimpleSoundInstance.forUI(AddonSoundEvents.ABSORB, 1.0F));
    }
}
