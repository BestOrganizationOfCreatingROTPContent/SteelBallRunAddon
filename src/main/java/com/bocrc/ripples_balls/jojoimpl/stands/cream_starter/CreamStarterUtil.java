package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.CreamStarterData;
import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import com.github.standobyte.jojo.subsystems.target.HitResultUtil;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import net.minecraft.Util;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import org.apache.logging.log4j.util.TriConsumer;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

public class CreamStarterUtil {

    public static void giveCreamStarter(LivingEntity user, StandPower standPower){
        ItemStack creamStarter = new ItemStack(AddonItems.CREAM_STARTER.asItem());
        CreamStarterData data = new CreamStarterData(Optional.of(user.getUUID()),user.getData(AddonDataAttachmentTypes.MEAT),false,new ItemStack( Items.STRUCTURE_VOID),0,0);
        creamStarter.set(AddonItemComponents.CREAM_STARTER,data);
        if(!user.level().isClientSide){
            user.setData(AddonDataAttachmentTypes.CREAM_STARTER_TRACKER, UUID.randomUUID());
            ItemTracker tracker = ItemTracking.getItemTracking(user.level()).startTracking(creamStarter, (ServerLevel) user.level(), user.getData(AddonDataAttachmentTypes.CREAM_STARTER_TRACKER));
            if(user instanceof Player){
                tracker.setTrackedByPlayer((Player) user);
            }
        }
//        RipplesAddon.getLogger().debug("STack {} {} {}",creamStarter,data,user.level().isClientSide);
        if(!user.getItemInHand(InteractionHand.MAIN_HAND).isEmpty()){
            if(user.getItemInHand(InteractionHand.OFF_HAND).isEmpty()){
                user.setItemInHand(InteractionHand.OFF_HAND,creamStarter);
            }else {
                ItemStack itemStack = user.getItemInHand(InteractionHand.MAIN_HAND);
                ItemEntity item = new ItemEntity(user.level(),user.getX(),user.getY(),user.getZ(),itemStack);
                user.level().addFreshEntity(item);
                user.setItemInHand(InteractionHand.MAIN_HAND,creamStarter);
            }
        }else {
            user.setItemInHand(InteractionHand.MAIN_HAND,creamStarter);
        }
    }

    public static ItemStack hasCreamStarterOnHand(LivingEntity user){
        CreamStarterData mainData = user.getItemInHand(InteractionHand.MAIN_HAND).get(AddonItemComponents.CREAM_STARTER);
        if(mainData != null && mainData.getUser().isPresent() && mainData.getUser().equals(Optional.of(user.getUUID()))){
            return user.getItemInHand(InteractionHand.MAIN_HAND);
        }
        CreamStarterData offData = user.getItemInHand(InteractionHand.OFF_HAND).get(AddonItemComponents.CREAM_STARTER);
        if(offData != null && offData.getUser().isPresent() && offData.getUser().equals(Optional.of(user.getUUID()))){
            return user.getItemInHand(InteractionHand.OFF_HAND);
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    public static InteractionHand whichHand(LivingEntity user){
        CreamStarterData mainData = user.getItemInHand(InteractionHand.MAIN_HAND).get(AddonItemComponents.CREAM_STARTER);
        if(mainData != null && mainData.getUser().isPresent() && mainData.getUser().equals(Optional.of(user.getUUID()))){
            return InteractionHand.MAIN_HAND;
        }
        CreamStarterData offData = user.getItemInHand(InteractionHand.OFF_HAND).get(AddonItemComponents.CREAM_STARTER);
        if(offData != null && offData.getUser().isPresent() && offData.getUser().equals(Optional.of(user.getUUID()))){
            return InteractionHand.OFF_HAND;
        }
        return null;
    }

    public static boolean isLeft(LivingEntity user){
        if(user.getMainArm() == HumanoidArm.LEFT){
            return user.getItemInHand(InteractionHand.MAIN_HAND).get(AddonItemComponents.CREAM_STARTER) != null;
        }
        return user.getItemInHand(InteractionHand.MAIN_HAND).get(AddonItemComponents.CREAM_STARTER) == null;
    }

    public static void shootFromCan(LivingEntity user, ModdedProjectileEntity projectile, float velocity, float inaccuracy) {
        Vec3 eye = user.getEyePosition();
        Vec3 right = Vec3.directionFromRotation(0, user.getYRot() + 90);
        Vec3 add = eye.add(right.scale((isLeft(user) ? -.35F : .35F) * user.getScale()))
                .add(right.cross(user.getLookAngle()).scale(-.3F * user.getScale()))
                .add(user.getLookAngle().scale(.6F * user.getScale()));

        Vec3 aimAt = HitResultUtil.clip(eye, user.getLookAngle(), 64, 64, user.level(),
                        entity -> entity != user
                                && !entity.isSpectator()
                                && entity.isPickable()
                                && !(entity instanceof Projectile),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user, user.getAttributeValue(ModEntityAttributes.STAND_PRECISION))
                .getClipPos().orElse(eye.add(user.getLookAngle().scale(64)));

        Vec3 from = eye.distanceTo(aimAt) <= eye.distanceTo(add) + .5F ? eye : add;
        projectile.setPos(from.subtract(0, projectile.getBbHeight() / 2, 0));
        projectile.shoot(aimAt.x - from.x, aimAt.y - from.y, aimAt.z - from.z, velocity, inaccuracy);

        projectile.setDeltaMovement(projectile.getDeltaMovement()
                .add(user.getKnownMovement().x, user.onGround() ? 0 : user.getKnownMovement().y, user.getKnownMovement().z));
    }

    public static void applyEffects(@Nullable LivingEntity user,LivingEntity target, ItemStack stack){
        PotionContents potioncontents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        potioncontents.forEachEffect((effect) -> {
//            RipplesAddon.getLogger().debug("Effect {}", effect.toString());
            if ((effect.getEffect().value()).isInstantenous()) {
                (effect.getEffect().value()).applyInstantenousEffect(user, user, target, effect.getAmplifier(), 1.0);
            } else {
                target.addEffect(effect);
            }

        });

    }


    public static final Map<Predicate<ItemStack>, TriConsumer<LivingEntity, ItemStack, LivingEntity>> ITEM_ACTION = Util.make(new HashMap<>(),
            map ->{
                map.put(item -> item.getItem() == Items.CHORUS_FRUIT, (target, item, user) ->           chorusFruitTeleport(target, user));
                map.put(item -> item.getItem() == Items.SNOWBALL, (target, item, user) ->               target.setTicksFrozen(40));
                map.put(item -> item.getItem() == Items.SNOW, (target, item, user) ->                   target.setTicksFrozen(80));
                map.put(item -> item.getItem() == Items.SNOW_BLOCK, (target, item, user) ->             target.setTicksFrozen(120));
                map.put(item -> item.getItem() == Items.ICE, (target, item, user) ->                    target.setTicksFrozen(200));
                map.put(item -> item.getItem() == Items.PACKED_ICE, (target, item, user) ->             target.setTicksFrozen(200));
                map.put(item -> item.getItem() == Items.BLUE_ICE, (target, item, user) ->               target.setTicksFrozen(200));
                map.put(item -> item.getItem() == Items.FIRE_CHARGE, (target, item, user) ->            DamageUtil.setOnFire(target, 5, false));
                map.put(item -> item.getItem() == Items.BLAZE_POWDER, (target, item, user) ->           DamageUtil.setOnFire(target, 10, false));
                map.put(item -> item.getItem() == Items.BLAZE_ROD, (target, item, user) ->              DamageUtil.setOnFire(target, 20, false));
                map.put(item -> item.getItem() == Items.LAVA_BUCKET, (target, item, user) ->            DamageUtil.setOnFire(target, 20, false));
                map.put(item -> item.getItem() == Items.GLOWSTONE_DUST, (target, item, user) ->         target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100)));
                map.put(item -> item.getItem() == Items.SPECTRAL_ARROW, (target, item, user) ->         target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200)));
                map.put(item -> item.getItem() == Items.GLOWSTONE, (target, item, user) ->              target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 400)));
                map.put(item -> item.getItem() == Items.MILK_BUCKET, (target, item, user) ->            target.removeAllEffects());
                map.put(item -> item.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY) != PotionContents.EMPTY, (target, item, user)->  applyEffects(user,target,item));
                //map.put(item -> item.getEatingSound(), (target, item, user) ->                                target.eat(target.level(), item.copy()));
    });


    private static void chorusFruitTeleport(LivingEntity target, LivingEntity user) {
        double xPrev = target.getX();
        double yPrev = target.getY();
        double zPrev = target.getZ();

        for(int tpTry = 0; tpTry < 16; ++tpTry) {
            RandomSource random = target.getRandom();
            double x;
            double y = Math.clamp(target.getY() + (double)(random.nextInt(16) - 8), 0.0D, (target.level().getHeight() - 1));
            double z;
            if (user != null) {
                Vec3 middlePos = target.position().add(user.getLookAngle().scale(12));
                x = middlePos.x + (random.nextDouble() - 0.5) * 8.0;
                z = middlePos.z + (random.nextDouble() - 0.5) * 8.0;
            }
            else {
                x = xPrev + (random.nextDouble() + 1.0) * (random.nextBoolean() ? 1 : -1) * 8.0;
                z = zPrev + (random.nextDouble() + 1.0) * (random.nextBoolean() ? 1 : -1) * 8.0;
            }
            if (target.isPassenger()) {
                target.stopRiding();
            }

            EntityTeleportEvent.ChorusFruit event =  EventHooks.onChorusFruitTeleport(target, x, y, z);
            if (!event.isCanceled() && target.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), true)) {
                SoundEvent soundevent = target instanceof Fox ? SoundEvents.FOX_TELEPORT : SoundEvents.CHORUS_FRUIT_TELEPORT;
                target.yRotO = random.nextFloat() * 360F;
                target.level().playSound(null, xPrev, yPrev, zPrev, soundevent, user.getSoundSource(), 1.0F, 1.0F);
                target.playSound(soundevent, 1.0F, 1.0F);
                break;
            }
        }
    }

    public static boolean canUseItem(ItemStack itemStack) {
        return ITEM_ACTION.keySet().stream().anyMatch(predicate -> predicate.test(itemStack));
    }

    //I'm too lazy tbh
    public static void addProjectileExp(ModdedProjectileEntity entity, float amount){
        if(entity.getOwner() != null){
            StandPower.addExp(entity.getOwner(),amount);
        }
    }

}
