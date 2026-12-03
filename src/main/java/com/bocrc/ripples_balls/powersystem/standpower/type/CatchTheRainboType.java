package com.bocrc.ripples_balls.powersystem.standpower.type;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import java.util.stream.Stream;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityrender.ModelUtil;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsScreen;
import com.github.standobyte.jojo.mechanics.clothes.mannequin.MannequinEntity;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.type.StandCreationSource;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand;
import com.github.standobyte.v1_21_4_stuff.renderstate.HumanoidRenderState;
import com.github.standobyte.v1_21_4_stuff.renderstate.RenderStateCrutches;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

import java.util.Optional;

public class CatchTheRainboType extends StandType {
    public CatchTheRainboType(StandStats stats, MovesetBuilder moveset, ResourceLocation id) {
        super(stats, moveset, id);
    }


    @Override
    public void forceUnsummon(LivingEntity user, StandPower standPower) {
        super.forceUnsummon(user, standPower);
        if(user == null || user.level().isClientSide) return;

        Stream.of(AddonStandAbilities.RAIN_WALKING.get(), AddonStandAbilities.RAIN_SHIELDING.get(), AddonStandAbilities.RAIN_JAILING.get(), AddonStandAbilities.RAIN_OVER_HEALING.get())
                .flatMap(type -> standPower.userStandEffects.getEffectsOfType(type))
                .toList()
                .forEach(StandEffectInstance::remove);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public StandSkinsScreen.SkinView makeSkinUIElement(StandSkin skin, StandSkinsScreen screen, int x, int y, int standY, int row, int column, boolean isBottomRow) {
        return new StandSkinsScreen.SkinView(this, skin, screen, x, y, standY, row, column, isBottomRow){

            @Override
            public void renderInStandInfo(GuiGraphics gui, int mouseX, int mouseY, float ticks, float windowX, float windowY, float scale) {
                PoseStack poseStack = gui.pose();
                poseStack.pushPose();
                poseStack.translate(0, 50, 0);
                renderArmoredMannequin(gui, skin, windowX + 45, windowY + 150, scale, 2, 0, 0, 0, 0, ticks);

                poseStack.popPose();
            }

            @Override
            public void renderStand(GuiGraphics gui, int mouseX, int mouseY, float ticks, boolean isHovered, float posX, float posY, float scale, float scaleZoom, float yRot, float xRot, float xOffsetRatio, float yOffsetRatio) {
                PoseStack poseStack = gui.pose();
                poseStack.pushPose();
                poseStack.translate(0, 25, 0);
                renderArmoredMannequin(gui, skin, posX, posY, scale, scaleZoom*2, yRot, xRot, xOffsetRatio, yOffsetRatio, ticks);
                poseStack.popPose();
            }
        };
    }

    @OnlyIn(Dist.CLIENT)
    private void renderArmoredMannequin(GuiGraphics gui, StandSkin skin, float posX, float posY,
                                        float scale, float scaleZoom, float yRot, float xRot,
                                        float xOffsetRatio, float yOffsetRatio, float ticks) {
        Quaternionf rotation = new Quaternionf().rotateX(-xRot).rotateY(-yRot + .75F);
        gui.pose().pushPose();
        gui.pose().translate(posX, posY, 350.0);
        gui.pose().translate(xOffsetRatio, yOffsetRatio, 0.0F);
        gui.pose().scale(scale, -scale, scale);
        gui.pose().translate(0.0, 1.25, 0.0);
        gui.pose().scale(scaleZoom, scaleZoom, scaleZoom);
        gui.pose().mulPose(rotation);
        gui.pose().translate(0.0, -1.25, 0.0);
        gui.flush();
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher renderManager = Minecraft.getInstance().getEntityRenderDispatcher();
        renderManager.setRenderShadow(false);

        MannequinEntity mannequin = new MannequinEntity(Minecraft.getInstance().level);
        mannequin.setInvisible(true);
        mannequin.setSlim(ModelUtil.isSlimModel(Minecraft.getInstance().player));
        PowerClass.STAND.attachPower(mannequin);
        StandPower standPower = StandPower.get(mannequin);
        if (standPower != null) {
            standPower.setStand(AddonStands.CTR.get());
            standPower.setSummonedStand(new SummonedStand.BlankSummonedStand());
            standPower.setSelectedSkin(Optional.of(skin.skinId));
        }

        HumanoidRenderState renderState = new HumanoidRenderState();
        RenderStateCrutches.currentEntityRenderState = renderState;
        RenderSystem.runAsFancy(() ->
                renderManager.render(mannequin, 0.0, 0.0, 0.0, 0.0F, ticks, gui.pose(), gui.bufferSource(), 15728880));
        RenderStateCrutches.currentEntityRenderState = null;
        gui.flush();
        renderManager.setRenderShadow(true);
        gui.pose().popPose();
        Lighting.setupFor3DItems();
    }

        @Override
    public void addAddonCredits() {
        if (createdIn == StandCreationSource.REGISTRY){
            discExtraTooltip.add(
                    Component.translatable("item.jojo_ripples.stand_disc.addon_author", "SBR Team")
                            .withStyle(ChatFormatting.ITALIC).withColor(0x00b0b0));
            discExtraTooltip.add(
                    Component.translatable("item.jojo_ripples.stand_disc.stand_author", "Makuta Zeml")
                            .withStyle(ChatFormatting.ITALIC).withColor(0x008E3C));
        }
    }
}
