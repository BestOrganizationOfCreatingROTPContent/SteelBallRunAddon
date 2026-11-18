package com.bocrc.ripples_balls.powersystem.standpower.type;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.CreamStarterUtil;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityrender.ModelUtil;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsScreen;
import com.github.standobyte.jojo.init.ModSoundEvents;
import com.github.standobyte.jojo.mechanics.clothes.mannequin.MannequinEntity;
import com.github.standobyte.jojo.network.s2c.StandSkinSoundPacket;
import com.github.standobyte.jojo.network.s2c.TrNonEntityStandSummonPacket;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.entity.EntityStandType;
import com.github.standobyte.jojo.powersystem.standpower.type.StandCreationSource;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import com.github.standobyte.jojo.powersystem.standpower.type.SummonedStand;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Quaternionf;

import java.util.Optional;
import java.util.UUID;

public class CreamStarterType extends StandType {
    public CreamStarterType(StandStats stats, MovesetBuilder moveset, ResourceLocation id) {
        super(stats, moveset, id);
    }


    @Override
    public boolean summon(LivingEntity user, StandPower standPower) {
        boolean summoned = super.summon(user, standPower);
        if(summoned && !user.level().isClientSide){
            CreamStarterUtil.giveCreamStarter(user,standPower);
        }
        return summoned;
    }

    @Override
    public void forceUnsummon(LivingEntity user, StandPower standPower) {
        super.forceUnsummon(user, standPower);
        if(user != null && !user.level().isClientSide){
            ItemTracker tracker = ItemTracking.getItemTracker(user.getData(AddonDataAttachmentTypes.CREAM_STARTER_TRACKER), user.level());
            if(tracker != null){
                ItemStack creamStarter = tracker.clearAndCopyItem((ServerLevel) user.level());
                if(creamStarter != null && creamStarter.get(AddonItemComponents.CREAM_STARTER) != null){
                    user.setData(AddonDataAttachmentTypes.MEAT, creamStarter.get(AddonItemComponents.CREAM_STARTER).getMeat());
                }
                ItemTracking.getItemTracking(user.level()).stopTracking(tracker.trackerId, (ServerLevel) user.level());
            }
            user.setData(AddonDataAttachmentTypes.CREAM_STARTER_TRACKER, UUID.fromString("c5ea3500-0000-4000-8000-000000000000"));
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public StandSkinsScreen.SkinView makeSkinUIElement(StandSkin skin, StandSkinsScreen screen, int x, int y, int standY, int row, int column, boolean isBottomRow) {
        return new StandSkinsScreen.SkinView(this, skin, screen, x, y, standY, row, column, isBottomRow) {

            @Override
            public void renderInStandInfo(GuiGraphics gui, int mouseX, int mouseY, float ticks, float windowX, float windowY, float scale) {
                PoseStack poseStack = gui.pose();
                poseStack.pushPose();
                poseStack.translate(0, 0, -100);
                renderArmoredMannequin(gui, skin, windowX + 45, windowY + 150, scale, 1, 0, 0, 0, 0, ticks);
                poseStack.popPose();
            }

            @Override
            public void renderStand(GuiGraphics gui, int mouseX, int mouseY, float ticks, boolean isHovered,
                                    float posX, float posY, float scale, float scaleZoom,
                                    float yRot, float xRot, float xOffsetRatio, float yOffsetRatio) {
                renderArmoredMannequin(gui, skin, posX, posY, scale, scaleZoom, yRot, xRot, xOffsetRatio, yOffsetRatio, ticks);
            }
        };
    }


    @OnlyIn(Dist.CLIENT)
    private void renderArmoredMannequin(GuiGraphics gui, StandSkin skin, float posX, float posY,
                                        float scale, float scaleZoom, float yRot, float xRot,
                                        float xOffsetRatio, float yOffsetRatio, float ticks) {
        Quaternionf rotation = new Quaternionf().rotateX(-xRot).rotateY(-yRot + .75F);
        gui.pose().pushPose();
        gui.pose().translate(posX-25, posY, 350.0);
        gui.pose().translate(xOffsetRatio, yOffsetRatio, 0.0F);
        gui.pose().scale(scale, -scale, scale);
        gui.pose().translate(0.0, 1.25, 0.0);
        gui.pose().scale(scaleZoom*2, scaleZoom*2, scaleZoom*2);
        gui.pose().mulPose(rotation);
        gui.pose().translate(0.0, -1.25, 0.0);
        gui.flush();
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher renderManager = Minecraft.getInstance().getEntityRenderDispatcher();
        renderManager.setRenderShadow(false);

        Zombie mannequin = new Zombie(Minecraft.getInstance().level);
        mannequin.setInvisible(true);
        PowerClass.STAND.attachPower(mannequin);
        StandPower standPower = StandPower.get(mannequin);
        if (standPower != null) {
            standPower.setStand(AddonStands.CREAM_STARTER.get());
            standPower.setSummonedStand(new SummonedStand.BlankSummonedStand());
            standPower.setSelectedSkin(Optional.of(skin.skinId));
            CreamStarterUtil.giveCreamStarter(mannequin,standPower);
        }
        RenderStateCrutches.currentEntityRenderState = new HumanoidRenderState();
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
