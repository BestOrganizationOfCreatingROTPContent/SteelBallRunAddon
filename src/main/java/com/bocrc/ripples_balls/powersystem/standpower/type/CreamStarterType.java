package com.bocrc.ripples_balls.powersystem.standpower.type;

import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.CreamStarterUtil;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsScreen;
import com.github.standobyte.jojo.init.ModSoundEvents;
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
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Quaternionf;

import java.util.Optional;

public class CreamStarterType extends EntityStandType {
    public CreamStarterType(StandStats stats, MovesetBuilder moveset, ResourceLocation id) {
        super(stats, moveset, id);
    }

    @Override
    public boolean summon(LivingEntity user, StandPower standPower) {
        CreamStarterUtil.giveCreamStarter(user,standPower);
        if (!standPower.isSummoned() && standPower.canUsePower()) {
            SummonedStand summonedStand = makeSummonedStand();
            if (summonedStand == null) return false;

            standPower.setSummonedStand(summonedStand);
            if (user != null && !user.level().isClientSide()) {
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(user, new TrNonEntityStandSummonPacket(user.getId(), true));
                if (playSummonSound) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(user, StandSkinSoundPacket.play(
                            user.position(), ModSoundEvents.STAND_SUMMON,
                            standPower, user.getSoundSource(), 1, 1));
                }
            }
            return true;
        }
        return false;
    }

    public void unsummon(LivingEntity user, StandPower standPower) {
        forceUnsummon(user, standPower);
    }

    public void forceUnsummon(LivingEntity user, StandPower standPower) {
        if (standPower.isSummoned()) {
            standPower.setSummonedStand(null);
            if (user != null && !user.level().isClientSide()) {
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(user, new TrNonEntityStandSummonPacket(user.getId(), false));
                if (playUnsummonSound) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(user, StandSkinSoundPacket.play(
                            user.position(), ModSoundEvents.STAND_UNSUMMON,
                            standPower, user.getSoundSource(), 1, 1));
                }
            }
        }
    }


    @Override
    public StandSkinsScreen.SkinView makeSkinUIElement(StandSkin skin, StandSkinsScreen screen, int x, int y, int standY, int row, int column, boolean isBottomRow) {
        return new StandSkinsScreen.SkinView(this, skin, screen, x, y, standY, row, column, isBottomRow) {

            @Override
            public void renderStand(GuiGraphics gui, int mouseX, int mouseY, float ticks, boolean isHovered,
                                    float posX, float posY, float scale, float scaleZoom,
                                    float yRot, float xRot, float xOffsetRatio, float yOffsetRatio) {
                Quaternionf rotation = (new Quaternionf()).rotateX(-xRot).rotateY(-yRot+.75F);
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
                Zombie zombie = new Zombie(Minecraft.getInstance().level);
                zombie.setInvisible(true);
                zombie.setNoAi(true);
                PowerClass.STAND.attachPower(zombie);
                StandPower standPower = StandPower.get(zombie);
                if (standPower != null) {
                    standPower.setStand(AddonStands.CREAM_STARTER.get());
                    standPower.setSummonedStand( new SummonedStand.BlankSummonedStand());
                    standPower.setSelectedSkin(Optional.of(skin.skinId));
                    CreamStarterUtil.giveCreamStarter(zombie,standPower);
                }


                RenderSystem.runAsFancy(()->{
                    renderManager.render(zombie, 0.0, 0.0, 0.0, 0.0F, ticks,gui.pose(),gui.bufferSource(), 15728880);
                });
                gui.flush();
                renderManager.setRenderShadow(true);
                gui.pose().popPose();
                Lighting.setupFor3DItems();
            }
        };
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
