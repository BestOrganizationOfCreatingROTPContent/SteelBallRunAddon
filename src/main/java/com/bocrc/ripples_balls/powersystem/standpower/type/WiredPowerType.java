package com.bocrc.ripples_balls.powersystem.standpower.type;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer.WiredHookRenderer;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsScreen;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.type.StandCreationSource;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Quaternionf;

public class WiredPowerType extends StandType {
    public WiredPowerType(StandStats stats, MovesetBuilder moveset, ResourceLocation id) {
        super(stats, moveset, id);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public StandSkinsScreen.SkinView makeSkinUIElement(StandSkin skin, StandSkinsScreen screen, int x, int y, int standY, int row, int column, boolean isBottomRow) {
        return new StandSkinsScreen.SkinView(this, skin, screen, x, y, standY, row, column, isBottomRow) {
            private WiredHookEntity hook;

            @Override
            public void renderStand(GuiGraphics gui, int mouseX, int mouseY, float ticks, boolean isHovered,
                                    float posX, float posY, float scale, float scaleZoom,
                                    float yRot, float xRot, float xOffsetRatio, float yOffsetRatio) {
                if (hook == null) {
                    hook = new WiredHookEntity(AddonEntityTypes.WIRED_HOOK.get(), Minecraft.getInstance().level);
                    hook.setXRot(90);
                    hook.xRotO = 90;
                }
                Vec3 hookEye = new Vec3(0, hook.getBbHeight() / 2, 0).add(hook.getViewVector(1.0F).scale(1 / 16.0));

                Quaternionf rotation = new Quaternionf().rotateX(-xRot).rotateY(-yRot);
                gui.pose().pushPose();
                gui.pose().translate(posX, posY, 350.0);
                gui.pose().translate(xOffsetRatio, yOffsetRatio, 0.0F);
                gui.pose().scale(scale, -scale, scale);
                gui.pose().translate(0.0, 1.5, 0.0);
                gui.pose().scale(scaleZoom, scaleZoom, scaleZoom);
                gui.pose().mulPose(rotation);
                gui.flush();
                Lighting.setupForEntityInInventory();
                EntityRenderDispatcher renderManager = Minecraft.getInstance().getEntityRenderDispatcher();
                renderManager.setRenderShadow(false);

                RenderSystem.runAsFancy(() -> {
                    renderManager.render(hook, 0.0, 0.0, 0.0, 90.0F, ticks, gui.pose(), gui.bufferSource(), ClientUtil.MAX_LIGHT);
                    WiredHookRenderer.renderRope(gui.pose(), gui.bufferSource(), new Vec3(0.5, 1.05, 0.0), hookEye, 0.05F, ClientUtil.MAX_LIGHT, 0.035F);
                });
                gui.flush();
                renderManager.setRenderShadow(true);
                gui.pose().popPose();
                Lighting.setupFor3DItems();
            }

            @Override
            public void renderInStandInfo(GuiGraphics gui, int mouseX, int mouseY, float ticks, float windowX, float windowY, float scale) {
                gui.pose().pushPose();
                gui.pose().translate(0, 0, -100);
                renderStand(gui, mouseX, mouseY, ticks, false, windowX + 45, windowY + 150, scale, 1, 0, 0, 0, 0);
                gui.pose().popPose();
            }
        };
    }

    @Override
    public void addAddonCredits() {
        if (createdIn == StandCreationSource.REGISTRY) {
            discExtraTooltip.add(
                    Component.translatable("item.jojo_ripples.stand_disc.addon_author", "SBR Team")
                            .withStyle(ChatFormatting.ITALIC).withColor(0x00b0b0));
            discExtraTooltip.add(
                    Component.translatable("item.jojo_ripples.stand_disc.stand_author", "Weever")
                            .withStyle(ChatFormatting.ITALIC).withColor(0x008E3C));
        }
    }
}
