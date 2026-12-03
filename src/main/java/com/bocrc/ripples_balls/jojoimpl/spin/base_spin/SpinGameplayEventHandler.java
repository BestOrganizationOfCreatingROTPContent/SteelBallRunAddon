package com.bocrc.ripples_balls.jojoimpl.spin.base_spin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities.TightenSkinAbility;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.IllusionEntity;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Saddleable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Optional;
import java.util.UUID;

@EventBusSubscriber
public class SpinGameplayEventHandler {

    public static boolean hasSpin(Optional<PlayerPower> power) {
        return power.isPresent()
                && power.get().getPowerType() == AddonPlayerPowers.SPIN.get()
                && (power.get().getCurTypeData() != null);
    }

    public static boolean knowsSteelBallCreationTechnique(Optional<PlayerPower> power) {
        return hasSpin(power)
                && power.get().getCurTypeData().isSkillUnlocked("ball_creation");
    }

    public static boolean itemsCanBeCraftedToSteelBall(ItemStack mainHandStack, ItemStack offHandStack) {
        if ((Block.byItem(mainHandStack.getItem()) == Blocks.IRON_BLOCK && offHandStack.getItem() instanceof DyeItem)
                || (mainHandStack.getItem() instanceof DyeItem && Block.byItem(offHandStack.getItem()) == Blocks.IRON_BLOCK)) {
            ItemSpinCharge ironBlockSpinCharge = Block.byItem(mainHandStack.getItem()) == Blocks.IRON_BLOCK ? mainHandStack.get(AddonItemComponents.SPIN_CHARGE) : offHandStack.get(AddonItemComponents.SPIN_CHARGE);
            if (ironBlockSpinCharge != null) {
                return ironBlockSpinCharge.getSpinCharge() == ironBlockSpinCharge.getMaxSpinCharge();
            }
        }
        return false;
    }

    public static void steelBallCreation(PlayerInteractEvent event) {
        Player player = event.getEntity();
        Optional<PlayerPower> power = PlayerPower.getOptional(player);
        if (knowsSteelBallCreationTechnique(power) && event instanceof ICancellableEvent cancellableEvent) {
            ItemStack mainHandStack = player.getItemInHand(InteractionHand.MAIN_HAND);
            ItemStack offHandStack = player.getItemInHand(InteractionHand.OFF_HAND);
            if (itemsCanBeCraftedToSteelBall(mainHandStack, offHandStack)) {
                cancellableEvent.setCanceled(true);
                int color = mainHandStack.getItem() instanceof DyeItem dye ? dye.getDyeColor().getTextureDiffuseColor()
                        : offHandStack.getItem() instanceof DyeItem dyeItem ? dyeItem.getDyeColor().getTextureDiffuseColor()
                        : 0xFFFFFF;
                mainHandStack.shrink(1);
                offHandStack.shrink(1);
                ItemStack createdSteelBall = SteelBallItem.withSpinChargeAndColor(0, color);
                player.addItem(createdSteelBall);
            }
        }
    }

    @SubscribeEvent
    public static void swapTargetToIllusion(LivingChangeTargetEvent event) {
        //☠ SIX SEVEEEN ☠
        LivingEntity originalTarget = event.getOriginalAboutToBeSetTarget();
        if (originalTarget == null || originalTarget instanceof IllusionEntity) return;
        LivingEntity attacker = event.getEntity();
        UUID illusionId = originalTarget.getData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_ID);
        Entity potentialIllusion = attacker.level().getEntities().get(illusionId);
        if (!illusionId.equals(RipplesAddon.DEFAULT_UUID)
                && potentialIllusion instanceof IllusionEntity illusion) {
            event.setNewAboutToBeSetTarget(illusion);
        }
    }

    @SubscribeEvent
    public static void createSteelBallOnRClick(PlayerInteractEvent.RightClickItem event){
        steelBallCreation(event);
    }

    @SubscribeEvent
    public static void reduceDamage(LivingDamageEvent.Pre event) {
        LivingEntity performer = event.getEntity();
        if (LivingComponentAction.getCurEntityAction(performer) instanceof TightenSkinAbility.TightenSkin tightenSkin && tightenSkin.getPhase() != ActionPhase.RECOVERY) {
            event.setNewDamage(event.getOriginalDamage() * 0.25F);
        }

    }

    @SubscribeEvent
    public static void ricochetProjectile(ProjectileImpactEvent event) {
        HitResult result = event.getRayTraceResult();
        if (result.getType() == HitResult.Type.ENTITY){
            EntityHitResult entityHitResult = (EntityHitResult) result;
            if (entityHitResult.getEntity() instanceof LivingEntity performer){
                if (LivingComponentAction.getCurEntityAction(performer) instanceof TightenSkinAbility.TightenSkin tightenSkin && tightenSkin.getPhase() != ActionPhase.RECOVERY) {
                    event.setCanceled(true);
                    event.getProjectile().deflect(ProjectileDeflection.REVERSE, performer, event.getProjectile().getOwner(), true);
                    ((TightenSkinAbility) tightenSkin.ability).gainSpinMastery(performer, 3f);
                    if (performer instanceof SpinMaster master && event.getProjectile().getOwner() instanceof LivingEntity shooter && master.canAttack(shooter)) {
                        master.setLastHurtByMob(shooter);
                    }
                }
            }
        }
    }

    // TODO add mastery when entity nearby heal
    @SubscribeEvent
    public static void gainMasteryFromSelfHeals(LivingHealEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity.level().isClientSide()) return;
        Optional<PlayerPower> power = PlayerPower.getOptional(livingEntity);
        if (hasSpin(power)) {
            SpinData data = PlayerPower.get(livingEntity).getCurTypeData(AddonPlayerPowers.SPIN).orElse(null);
            if (data == null) return;
            data.addSpinMastery(livingEntity, Math.clamp(event.getAmount(), 0, 100));
        }
    }

    // TODO add mastery when entity nearby survives effect
    @SubscribeEvent
    public static void gainMasteryFromSurvivingEffect(MobEffectEvent.Expired event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity.level().isClientSide()) return;
        Optional<PlayerPower> power = PlayerPower.getOptional(livingEntity);
        if (hasSpin(power)) {
            SpinData data = PlayerPower.get(livingEntity).getCurTypeData(AddonPlayerPowers.SPIN).orElse(null);
            if (data == null || event.getEffectInstance() == null || event.getEffectInstance().getEffect().value().isBeneficial()) return;
            data.addSpinMastery(livingEntity, Math.clamp((int)Math.ceil(event.getEffectInstance().duration/1200f), 0, 100));
        }
    }

    @SubscribeEvent
    public static void gainMasteryFromRidingMount(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        if (entity instanceof Saddleable && entity instanceof LivingEntity livingEntity) {
            if (livingEntity.getControllingPassenger() == null || PlayerPower.get(livingEntity.getControllingPassenger()) == null) return;
            SpinData data = PlayerPower.get(livingEntity.getControllingPassenger()).getCurTypeData(AddonPlayerPowers.SPIN).orElse(null);
            if (data == null
                    || livingEntity.getKnownMovement().length() <= 0.15f) return;
            data.addSpinMastery(livingEntity.getControllingPassenger(), 1f);
        }
    }


}
