package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.util.SpinUtil;
import com.bocrc.ripples_balls.network.toClient.AnimIDPacket;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.client.sound.sounds.EntityStoppableSoundInstance;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.FastColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;

public class ChargeSpinAbility extends SpinActionAbility {
    public ChargeSpinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ChargeSpin::new);
        usageGroup = AbilityUsageGroup.SPECIAL;
        setButtonHoldPhase(ActionPhase.PERFORM);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 5);
    }



    @Override
    public void renderAbilityIcon(Power<?> context, GuiGraphics guiGraphics, TextureAtlasSprite sprite, float x, float y, int color) {
        LivingEntity user = context.getUser();
        float alpha = FastColor.ARGB32.alpha(color) / 255F;
        if (checkSpecificConditions(context) == ConditionCheck.POSITIVE) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack itemToThrow = user.getItemInHand(hand);
                if (!itemToThrow.isEmpty()) {
                    RenderSystem.setShaderColor(
                            FastColor.ARGB32.red(color) / 255F * alpha,
                            FastColor.ARGB32.green(color) / 255F * alpha,
                            FastColor.ARGB32.blue(color) / 255F * alpha, 1);
                    guiGraphics.renderItem(itemToThrow, (int) x, (int) y, 0, 20);
                    guiGraphics.flush();
                    RenderSystem.setShaderColor(1, 1, 1, 1);
                    break;
                }
            }
        }
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, 250);
        super.renderAbilityIcon(context, guiGraphics, sprite, x, y, color);
        guiGraphics.pose().popPose();
    }


    @Override
    public String getSpriteName(Power<?> context) {

        LivingEntity user = context.getUser();
        if (checkSpecificConditions(context) == ConditionCheck.POSITIVE) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack itemToThrow = user.getItemInHand(hand);
                if (!itemToThrow.isEmpty()) {
                    if (itemToThrow.getItem() instanceof SteelBallItem) {
                        return spriteName.concat("_a");
                    } else {
                        return spriteName.concat("_b");
                    }
                }
            }
        }
        return super.getSpriteName(context);
    }

    @Override
    protected boolean requireSteelBall() {
        return false;
    }

    public static class ChargeSpin extends EntityActionInstance {
        public ChargeSpin(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onActionSet(@Nullable EntityActionInstance prevAction) {
            boolean rightHanded = performer.getMainArm() == HumanoidArm.RIGHT;
            ItemStack mainHandItem = performer.getMainHandItem();
            ItemStack offHandItem = performer.getOffhandItem();
            if (mainHandItem.getItem() instanceof SteelBallItem && offHandItem.getItem() instanceof SteelBallItem) {
                if (!level().isClientSide) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), 3));
                }
            } else if (mainHandItem.getItem() instanceof SteelBallItem) {
                if (!level().isClientSide) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), rightHanded ? 1 : 2));
                }
            } else if (offHandItem.getItem() instanceof SteelBallItem) {
                if (!level().isClientSide) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), rightHanded ? 2 : 1));
                }
            }
        }

        private boolean soundPlayed;
        @Override
        public void actionTick() {
            if (level().isClientSide() && getPhase() == ActionPhase.PERFORM && !soundPlayed) {
                soundPlayed = true;
                playChargeSound(AddonSoundEvents.STEEL_BALL_CHARGE.get());
            }
            if (performer != null && PlayerPower.get(performer) != null && PlayerPower.get(performer).getPowerType() == AddonPlayerPowers.SPIN.get()) {
                // Charge steel balls
                boolean rightHanded = performer.getMainArm() == HumanoidArm.RIGHT;
                SpinData spin = PlayerPower.getPowerData(performer, AddonPlayerPowers.SPIN).orElse(null);
                ItemStack mainHandBall = performer.getItemInHand(InteractionHand.MAIN_HAND);
                ItemStack offHandBall = performer.getItemInHand(InteractionHand.OFF_HAND);
                ItemSpinCharge mainHandBallSpinCharge = canSpinItem(mainHandBall) ? SpinUtil.getOrCreateStackSpinCharge(mainHandBall) : null;
                ItemSpinCharge offHandBallSpinCharge = canSpinItem(offHandBall) ? SpinUtil.getOrCreateStackSpinCharge(offHandBall) : null;
                if (!level().isClientSide) {
                    if (mainHandBallSpinCharge != null && offHandBallSpinCharge != null) {
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), 3));
                    } else if (mainHandBallSpinCharge != null) {
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), rightHanded ? 1 : 2));
                    } else if (offHandBallSpinCharge != null) {
                        PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), rightHanded ? 2 : 1));
                    }
                }

                if (mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) {
                    mainHandBallSpinCharge = mainHandBallSpinCharge.copy();
                    mainHandBallSpinCharge.consumeSpinCharge(-0.5F);
                    mainHandBall.set(AddonItemComponents.SPIN_CHARGE.get(), mainHandBallSpinCharge);
                }
                if (offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge()) {
                    offHandBallSpinCharge = offHandBallSpinCharge.copy();
                    offHandBallSpinCharge.consumeSpinCharge(-0.5F);
                    offHandBall.set(AddonItemComponents.SPIN_CHARGE.get(), offHandBallSpinCharge);
                }
                if (!(mainHandBallSpinCharge != null && mainHandBallSpinCharge.canCharge()) || !(offHandBallSpinCharge != null && offHandBallSpinCharge.canCharge()))
                    spin.consumeBodySpin(-0.5F);
            }
            if (getActionTicksLeft() == 0) {
                if (!level().isClientSide) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(performer, new AnimIDPacket(performer.getId(), 0));
                }
            }
        }


        private void playChargeSound(SoundEvent sound) {
            ClientsideSoundsHelper.playNonVanillaClassSound(new EntityStoppableSoundInstance(sound, performer.getSoundSource(),
                    1, 1, false, performer, performer.getRandom().nextLong(), this::chargeStopped));
        }

        private boolean chargeStopped() {
            return getPhase() != ActionPhase.PERFORM || LivingComponentAction.getCurEntityAction(performer) != this;
        }

        @Override
        public void onButtonStopHold() {
            startRecovery();
        }

        // может стоит и для игроков это сделать?
        private boolean canSpinItem(ItemStack stack) {
            return !(performer instanceof SpinMaster && stack.getItem() instanceof SwordItem);
        }
    }
}
