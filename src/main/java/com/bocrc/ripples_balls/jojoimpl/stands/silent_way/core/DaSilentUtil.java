package com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.SoundCloudEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.SoundInfo;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import com.github.standobyte.jojoimpl.stands.crazydiamond.CrazyDRepairItemAbility;
import com.mojang.serialization.Codec;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SimpleExplosionDamageCalculator;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Function;

import static com.github.standobyte.jojoimpl.stands.crazydiamond.CrazyDRepairItemAbility.dropExperience;

@EventBusSubscriber
public class DaSilentUtil {
    //TODO FIND A WAY TO REGISTER GRIND STONE SOUND
    private static final ExplosionDamageCalculator WIND_DAMAGE_CALCULATOR = new SimpleExplosionDamageCalculator(true, false, Optional.of(1.22F), BuiltInRegistries.BLOCK.getTag(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity()));
    public static void doDaSound(Entity target, DaSoundsWae soundsWae, @Nullable UUID uuid, @Nullable Entity attacker ,@Nullable Vec3 position){
        switch (soundsWae){
            case BURN -> {
                if(!target.fireImmune()){
                    if(uuid != null){
                        if(!target.level().isClientSide){
                            var damageType = DamageUtil.type(target.level(), DamageTypes.ON_FIRE);
                            ServerLevel serverLevel = (ServerLevel) target.level();
                            Entity tacker = getAttacker(serverLevel,attacker,uuid);
                            DamageSource dmgSource = new DamageSource(damageType,tacker);
                            target.hurt(dmgSource,1f);
                            serverLevel.playSound(null,target.getX(),target.getY(),target.getZ(),SoundEvents.FIRE_AMBIENT,target.getSoundSource(),1,0);
                        }
                    }
                    target.setRemainingFireTicks(target.getRemainingFireTicks() + 1);
                    if (target.getRemainingFireTicks() == 0) {
                        target.igniteForSeconds(8.0F);
                    }
                }
            }
            case WIND_CHARGE -> {
                if(!target.level().isClientSide){
                    ServerLevel serverLevel = (ServerLevel) target.level();
                    Entity source = getAttacker(serverLevel,attacker,uuid);
                    Vec3 pos = position == null?target.position():position;
                    target.level().explode(source, null, WIND_DAMAGE_CALCULATOR, target.getX(), pos.y(), pos.z(), 2F, false, Level.ExplosionInteraction.TRIGGER, ParticleTypes.GUST_EMITTER_SMALL, ParticleTypes.GUST_EMITTER_LARGE, SoundEvents.WIND_CHARGE_BURST);

                }
            }
            case ELDER_GUARDIAN -> {
                if(!target.level().isClientSide){
                    ServerLevel level = (ServerLevel) target.level();
                    if(target instanceof LivingEntity living){
                        living.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 6000, 2,true,true,true));
                    }
                    level.playSound(null,target.getX(),target.getY(),target.getZ(),SoundEvents.ELDER_GUARDIAN_CURSE,target.getSoundSource(),1,1F);
                    if(target instanceof ServerPlayer serverPlayer){
                        serverPlayer.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.GUARDIAN_ELDER_EFFECT, 1f));
                    }
                }
            }
            case FREEZE -> {
                target.setIsInPowderSnow(true);
                target.setTicksFrozen(200);
                target.level().playSound(null,target.getX(),target.getY(),target.getZ(),SoundEvents.POWDER_SNOW_BREAK,target.getSoundSource(),3,1);

            }
            case MACE -> {
                if(!target.level().isClientSide){
                    ServerLevel level = (ServerLevel) target.level();
                    var damageType = DamageUtil.type(target.level(), DamageTypes.MOB_ATTACK);
                    Entity tacker = getAttacker(level,attacker,uuid);
                    if(tacker instanceof Player){
                        damageType = DamageUtil.type(target.level(),DamageTypes.PLAYER_ATTACK);
                    }
                    DamageSource source = new DamageSource(damageType,tacker);
                    if(attacker != null && attacker.fallDistance > 0){
                        float damage = getExtraFallDamage(attacker);
                        target.hurt(source,damage);
                        SoundEvent soundEvent = target.fallDistance > 5.0F ? SoundEvents.MACE_SMASH_GROUND_HEAVY : SoundEvents.MACE_SMASH_GROUND;
                        level.playSound(null,target.getX(),target.getY(),target.getZ(),soundEvent,target.getSoundSource(),1f,1f);
                    }
                }
            }
            case EXPLOSION -> {
                if(!target.level().isClientSide) {
                    ServerLevel serverLevel = (ServerLevel) target.level();
                    Entity tacker = getAttacker(serverLevel, attacker, uuid);
                    Vec3 pos = position != null ? position : target.position();
                    target.level().explode(tacker, pos.x, pos.y, pos.z, 2, Level.ExplosionInteraction.NONE);
                }
            }
            case LIGHTNING -> {
                if(!target.level().isClientSide) {
                    ServerLevel level = (ServerLevel) target.level();
                    LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                    if(bolt != null){
                        target.thunderHit(level,bolt);
                        level.playSound(null,target.getX(),target.getY(),target.getZ(),SoundEvents.LIGHTNING_BOLT_THUNDER,target.getSoundSource(),1f,1f);
                    }
                }
            }
            case CUTTING -> {
                if(!target.level().isClientSide) {
                    ServerLevel level = (ServerLevel) target.level();
                    var damageType = DamageUtil.type(target.level(), DamageTypes.ON_FIRE);
                    Entity tacker = getAttacker(level,attacker,uuid);
                    DamageSource dmgSource = new DamageSource(damageType,tacker);
                    target.hurt(dmgSource,7f);
                    level.playSound(null,target.getX(),target.getY(),target.getZ(),SoundEvents.PLAYER_ATTACK_CRIT,target.getSoundSource(),1,1);
                }
            }
            case SHRIEKER -> {
                if(!target.level().isClientSide) {
                    ServerLevel level = (ServerLevel) target.level();
                    if(target instanceof LivingEntity living){
                        living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 260, 2,true,true,true));
                    }
                    level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SCULK_SHRIEKER_SHRIEK, target.getSoundSource(), 1, 1);
                }
            }
            /*
            case GRIND_STONE -> {
                if(target instanceof LivingEntity living){
                    Iterable<ItemStack> iterable = living.getAllSlots();
                    List<ItemStack> goodOne = new ArrayList<>();
                    iterable.forEach(itemStack -> {
                        if (!itemStack.isEmpty()){
                            goodOne.add(itemStack);
                        }
                    });
                    int random = (int) Math.floor(Math.random()*goodOne.size()+2);
                    if(random < goodOne.size()){
                        ItemStack itemStack = goodOne.get(random);
                        int xp = getFullExperienceAmount(itemStack);
                        if (xp > 0) {
                            dropExperience(living, xp);
                        }
                        DataComponentType<ItemEnchantments> enchComponentType = EnchantmentHelper.getComponentType(itemStack);
                        if (itemStack.has(enchComponentType)) {
                            itemStack.set(enchComponentType, ItemEnchantments.EMPTY);
                            target.level().playSound(null,target.getX(), target.getY(), target.getZ(),SoundEvents.GRINDSTONE_USE,target.getSoundSource(),1,1);
                        }
                    }


                }
            }*/
        }
    }

    public static void consumeStamina(StandPower power, DaSoundsWae soundsWae){
        switch (soundsWae){
            case ELDER_GUARDIAN,MACE,EXPLOSION ->{
                power.consumeStamina(50,false);
            }
            case /*GRIND_STONE,*/LIGHTNING ->{
                power.consumeStamina(25,false);
            }
            default -> {
                power.consumeStamina(10,false);
            }
        }
    }

    private static float getExtraFallDamage(Entity attacker){
        float f1 = attacker.fallDistance;
        float f2;
        if (f1 <= 3.0F) {
            f2 = 4.0F * f1;
        } else if (f1 <= 8.0F) {
            f2 = 12.0F + 2.0F * (f1 - 3.0F);
        } else {
            f2 = 22.0F + f1 - 8.0F;
        }

        return f2+(float) attacker.getBoundingBox().getSize()*f1;
    }

    @Nullable
    private static Entity getAttacker(ServerLevel level, @Nullable Entity attacker, @Nullable UUID userUUID){
        Entity tacker = attacker;
        if(userUUID != null){
            Entity entity = level.getEntity(userUUID);
            if(entity != null){
                tacker = entity;
            }
        }
        return tacker;
    }

    public static void renderSprite(GuiGraphics guiGraphics,DaSoundsWae soundsWae, int x, int y){
        guiGraphics.renderFakeItem(new ItemStack(getSpriteItem(soundsWae)),x,y);
    }

    public static Item getSpriteItem(DaSoundsWae soundsWae){
        return switch (soundsWae){
            case NONE -> Items.BARRIER;
            case BURN -> Items.FLINT_AND_STEEL;
            case CUTTING -> Items.DIAMOND_SWORD;
            case MACE -> Items.MACE;
            case FREEZE -> Items.POWDER_SNOW_BUCKET;
            case SHRIEKER -> Items.SCULK_SHRIEKER;
            case EXPLOSION -> Items.TNT_MINECART;
            case LIGHTNING -> Items.LIGHTNING_ROD;
            /*case GRIND_STONE -> Items.GRINDSTONE;*/
            case WIND_CHARGE -> Items.WIND_CHARGE;
            case ELDER_GUARDIAN -> Items.ELDER_GUARDIAN_SPAWN_EGG;
        };
    }
    @SubscribeEvent
    public static void onProjectileHit(ProjectileImpactEvent event){
        Projectile projectile = event.getProjectile();
        if(event.getRayTraceResult().getType() == HitResult.Type.ENTITY){
           Entity entity = ((EntityHitResult)event.getRayTraceResult()).getEntity();
           Level level = projectile.level();
            if(!level.isClientSide){
                ServerLevel serverLevel = (ServerLevel) level;
                itemSoundInteraction(serverLevel,projectile,entity);
            }
        }

    }

    @SubscribeEvent
    public static void onPickUpItem(ItemEntityPickupEvent.Post event){
        Player player = event.getPlayer();
        Level level = player.level();
        if(!level.isClientSide){
            ServerLevel serverLevel = (ServerLevel) level;
           itemSoundInteraction(serverLevel,event.getItemEntity(),player);
        }
    }

    @SubscribeEvent
    public static void onChangeArmor(LivingEquipmentChangeEvent event){
        LivingEntity entity = event.getEntity();
        if(!(entity instanceof Player)){
            if(!entity.level().isClientSide){
                ServerLevel level = (ServerLevel) entity.level();
                ItemTracking allTrackers = ItemTracking.getItemTracking(level);
                for (ItemTracker tracker : allTrackers.values()) {
                    if(tracker.getItem() == event.getTo()){
                        Player userPlayer = getTrackingPlayer(level, tracker);
                        if(userPlayer != null){
                            StandPower power = StandPower.get(userPlayer);
                            if(power != null){
                                power.userStandEffects.getEffectsOfType(AddonStandEffects.SILENT_WAY.get()).forEach(soundCloudEffect -> {
                                    if(soundCloudEffect.getItemTracker() != null){
                                        if(soundCloudEffect.getItemTracker().equals(tracker.trackerId)){
                                            doDaSound(entity,soundCloudEffect.getSoundsWae(),userPlayer.getUUID(),userPlayer,tracker.getPos(level,1));
                                            consumeStamina(power,soundCloudEffect.getSoundsWae());
                                            SoundCloudEffect.stopOwnTracker(tracker.trackerId,level);
                                        }
                                    }
                                });
                            }
                        }
                        return;
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onUserBlock(UseItemOnBlockEvent event){
        ItemStack stack = event.getItemStack();
        ItemTracker tracker = ItemTracking.getItemTracker(stack,event.getLevel(),false);
        if(tracker != null && !event.getLevel().isClientSide && stack.getItem() instanceof BlockItem blockItem){
            Player player = getTrackingPlayer((ServerLevel) event.getLevel(), tracker);
            if(player != null){
                StandPower power = StandPower.get(player);
                if(power != null && event.getFace() != null){
                    power.userStandEffects.getEffectOfType(AddonStandEffects.SILENT_WAY.get()).ifPresent(soundCloudEffect -> {
                        if(soundCloudEffect.getTargetType() == SoundCloudEffect.TargetType.ITEM){
                            if(soundCloudEffect.getItemTracker() != null){
                                if(tracker.trackerId.equals(soundCloudEffect.getItemTracker())){
                                    BlockPos truePos = getBlockPos(event);
                                    if(!event.getLevel().getBlockState(truePos).is(blockItem.getBlock())){
                                        SoundCloudEffect newEffect = AddonStandEffects.SILENT_WAY.get().create(event.getLevel());
                                        newEffect.withBlock(truePos).withSound(soundCloudEffect.getSoundsWae());
                                        power.userStandEffects.addEffect(newEffect);
                                        soundCloudEffect.remove();
                                        return;
                                    }
                                }
                            }
                        }
                    });
                }
            }
        }
    }

    @SubscribeEvent
    public static void onTargetAttack(LivingDamageEvent.Post event){
        DamageSource source = event.getSource();
        if(source.isDirect()){
            Entity attacker = source.getEntity();
            if(attacker != null){
                SoundInfo soundInfo = attacker.getData(AddonDataAttachmentTypes.SOUNDS_WAE);
                if(soundInfo.isActive()){
                    UUID uuid = soundInfo.getOptionalOwnerUuid().orElse(null);
                    doDaSound(event.getEntity(),soundInfo.getSoundStored(),uuid,attacker,null);
                    if(!attacker.level().isClientSide){
                        ServerLevel level = (ServerLevel) attacker.level();
                        if(uuid != null){
                            Entity entity = level.getEntity(uuid);
                            if(entity instanceof LivingEntity living){
                                StandPower power = StandPower.get(living);
                                if(power != null){
                                    power.addExp(.1f);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static void itemSoundInteraction(ServerLevel level, Entity trackEntity, Entity victim){
        ItemTracking allTrackers = ItemTracking.getItemTracking(level);
        for (ItemTracker tracker : allTrackers.values()){
            Entity check = tracker.getAtEntity(level);
            if(check == trackEntity){
                Player userPlayer = getTrackingPlayer(level, tracker);
                if(userPlayer != null){
                    StandPower power = StandPower.get(userPlayer);
                    if(power != null){
                        power.userStandEffects.getEffectsOfType(AddonStandEffects.SILENT_WAY.get()).forEach(soundCloudEffect -> {
                            if(soundCloudEffect.getItemTracker() != null){
                                if(soundCloudEffect.getItemTracker().equals(tracker.trackerId)){
                                    doDaSound(victim,soundCloudEffect.getSoundsWae(),userPlayer.getUUID(),trackEntity,tracker.getPos(level,1));
                                    consumeStamina(power,soundCloudEffect.getSoundsWae());
                                    power.addExp(.02f);
                                }
                            }
                        });
                    }
                }
                return;
            }
        }
    }

    private static Player getTrackingPlayer(ServerLevel level, ItemTracker tracker){
        for(Player player : level.players()){
            StandPower power = StandPower.get(player);
            if(power != null && power.userStandEffects.getEffectsOfType(AddonStandEffects.SILENT_WAY.get())
                            .anyMatch(effect -> tracker.trackerId.equals(effect.getItemTracker()))) {
                return player;
            }
        }
        return null;
    }

    private static int getFullExperienceAmount(ItemStack item) {
        int xp = 0;

        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(item);
        for (var entry : enchantments.entrySet()) {
            Holder<Enchantment> enchantment = entry.getKey();
            int enchLvl = entry.getIntValue();
            if (!enchantment.is(EnchantmentTags.CURSE)) {
                xp += enchantment.value().getMinCost(enchLvl);
            }
        }

        return xp;
    }

    public enum DaSoundsWae{
        NONE,
        BURN,
        CUTTING,
        ELDER_GUARDIAN,
        SHRIEKER,
        FREEZE,
        WIND_CHARGE,
        MACE,
        EXPLOSION,
        LIGHTNING,
        /*GRIND_STONE*/;
        public static final Codec<DaSoundsWae> CODEC =
                Codec.STRING.xmap(DaSoundsWae::valueOf, Enum::name);
    }


    @NotNull
    private static BlockPos getBlockPos(UseItemOnBlockEvent event) {
        BlockPos truePos = event.getPos();
        switch (event.getFace()){
            case UP -> {truePos = truePos.above();}
            case DOWN -> {truePos = truePos.below();}
            case SOUTH -> {truePos = truePos.south();}
            case NORTH -> {truePos =truePos.north();}
            case EAST -> {truePos = truePos.east();}
            case WEST -> {truePos = truePos.west();}
            default -> {}
        }
        return truePos;
    }
}