package com.bocrc.ripples_balls.client.ui.screen_widget;

import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseHolder;
import com.bocrc.ripples_balls.network.toServer.CorpseSlotPacket;
import com.github.standobyte.jojo.client.ui.screen_widgets.ItemButton;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

import static com.bocrc.ripples_balls.init.AddonItems.*;

public class CorpseSlot extends ItemButton {
    private final Player player;
    protected final CorpseHolder.CorpseParts partType;

    public CorpseSlot(int pX, int pY, int pWidth, int pHeight, CorpseHolder.CorpseParts partType, Player player) {
        super(pX, pY, pWidth, pHeight, new ItemStack(corpseItems.get(partType.ordinal())),
                button -> {
                    if (CorpseHolder.get(player).getPart(partType) != null && !CorpseHolder.get(player).getPart(partType).equals(ItemStack.EMPTY))
                        player.swing(InteractionHand.MAIN_HAND);
                    PacketDistributor.sendToServer(new CorpseSlotPacket(partType));
                });
        this.partType = partType;
        this.player = player;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (corpseItems.stream().anyMatch(e -> CorpseHolder.get(player).getPart(partType) != null && e.equals(CorpseHolder.get(player).getPart(partType).getItem()))) {
            super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
        } else {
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
            guiGraphics.renderItem(ItemStack.EMPTY, itemX, itemY);
            guiGraphics.renderItemDecorations(Minecraft.getInstance().font, ItemStack.EMPTY, itemX, itemY);
        }
    }

    public static List<Item> corpseItems = List.of(
            SAINTS_EYE.get(),
            SAINTS_SKULL.get(),
            SAINTS_BODY.get(),
            SAINTS_SPINE.get(),
            SAINTS_HEART.get(),
            SAINTS_RIGHT_ARM.get(),
            SAINTS_LEFT_ARM.get(),
            SAINTS_RIGHT_LEG.get(),
            SAINTS_LEFT_LEG.get());
}
