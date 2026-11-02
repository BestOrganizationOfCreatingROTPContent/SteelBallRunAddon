package com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.network.toClient.UpdateAmountPacket;
import com.bocrc.ripples_balls.powersystem.standpower.type.DaWaeEntityStandType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.GrindstoneEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

import static com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil.DaSoundsWae.*;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class CaptureSoundUtil {

    @SubscribeEvent
    public static void onUserBlock(UseItemOnBlockEvent event){
        Player player = event.getPlayer();
        StandPower standPower = StandPower.get(player);
        if(standPower != null){
            if(event.getItemStack().is(ItemTags.CREEPER_IGNITERS)){
                standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                    if (event.getUsePhase() == UseItemOnBlockEvent.UsePhase.BLOCK) {
                        effect.addAmount(BURN,1);
                        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
                        PacketDistributor.sendToPlayer(serverPlayer, new UpdateAmountPacket(player.getId(), BURN, effect.getAmount(BURN)));
                        }
                    }
                });
            } else if (event.getItemStack().is(Items.BUCKET)) {
                standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                    if (event.getUsePhase() == UseItemOnBlockEvent.UsePhase.BLOCK) {
                        effect.addAmount(FREEZE,1);
                        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer) {
                            PacketDistributor.sendToPlayer(serverPlayer, new UpdateAmountPacket(player.getId(), FREEZE, effect.getAmount(FREEZE)));
                        }
                    }
                });
            }
        }
    }

    @SubscribeEvent
    public static void onTargetAttack(LivingDamageEvent.Post event){
        ItemStack stack = event.getSource().getWeaponItem();
        Entity entity = event.getSource().getDirectEntity();
        if( entity instanceof LivingEntity user && stack != null){
            StandPower power = StandPower.get(user);
            if(power != null){
                power.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                    if(stack.isEnchanted()){
                        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
                        var enchantmentRegistry = user.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
                        var fireAspect = enchantmentRegistry.getHolder(ResourceLocation.withDefaultNamespace("fire_aspect"));
                        if(fireAspect.isPresent() && enchantments.getLevel(fireAspect.get())>0){
                            effect.addAmount(BURN,1);
                        }
                        if(!user.level().isClientSide && user instanceof ServerPlayer player){
                            PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), BURN,effect.getAmount(BURN)));
                        }
                    }
                    if(stack.is(ItemTags.MACE_ENCHANTABLE)){
                        effect.addAmount(MACE,1);
                        if(!user.level().isClientSide && user instanceof ServerPlayer player){
                            PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), MACE,effect.getAmount(MACE)));
                        }
                    } else if (stack.is(ItemTags.SWORDS)) {
                        effect.addAmount(CUTTING,1);
                        if(!user.level().isClientSide && user instanceof ServerPlayer player){
                            PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), CUTTING,effect.getAmount(CUTTING)));
                        }
                    }
                });
            }
        }
    }


    @SubscribeEvent
    public static void onProjectileHit(ProjectileImpactEvent event){
        Projectile projectile = event.getProjectile();
        if(projectile.getType().is(AddonTags.EntityTypes.WIND_CHARGE)){
            AABB aabb = new AABB(projectile.getX()-5,projectile.getY()-5,projectile.getZ()-5, projectile.getX()+5, projectile.getY()+5, projectile.getZ()+5);
            List<Entity> entities = projectile.level().getEntities(null,aabb).stream().filter(Entity::isAlive).filter(entity -> entity instanceof LivingEntity).toList();
            for(Entity entity: entities){
                if(entity instanceof LivingEntity user){
                    StandPower standPower = StandPower.get(user);
                    if(standPower != null && standPower.getPowerType() instanceof DaWaeEntityStandType){
                        standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                            effect.addAmount(WIND_CHARGE,1);
                            if(!user.level().isClientSide && user instanceof ServerPlayer player){
                                PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), WIND_CHARGE,effect.getAmount(WIND_CHARGE)));
                            }
                        });
                    }
                }
            }
        }
    }


    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event){
        Holder<SoundEvent> soundEvents = event.getExplosion().getExplosionSound();
        if(soundEvents != null && soundEvents.is(SoundEvents.GENERIC_EXPLODE)){
            Explosion explosion = event.getExplosion();
            AABB aabb = new AABB(explosion.center().x-5,explosion.center().y-5,explosion.center().z-5, explosion.center().x+5, explosion.center().y+5, explosion.center().z+5);
            List<Entity> entities = explosion.level.getEntities(null,aabb).stream().filter(Entity::isAlive).filter(entity -> entity instanceof LivingEntity).toList();
            for(Entity entity: entities){
                if(entity instanceof LivingEntity user){
                    StandPower standPower = StandPower.get(user);
                    if(standPower != null && standPower.getPowerType() instanceof DaWaeEntityStandType){
                        standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                            effect.addAmount(EXPLOSION,1);
                            if(!user.level().isClientSide && user instanceof ServerPlayer player){
                                PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), EXPLOSION,effect.getAmount(EXPLOSION)));
                            }
                        });
                    }
                }
            }
        }
    }


    @SubscribeEvent
    public static void onEntityAdded(EntityJoinLevelEvent event){
        if(event.getEntity() instanceof LightningBolt lightningBolt){
            AABB aabb = new AABB(lightningBolt.getX()-50,lightningBolt.getY()-50,lightningBolt.getZ()-50, lightningBolt.getX()+50, lightningBolt.getY()+50, lightningBolt.getZ()+50);
            List<Entity> entities = lightningBolt.level().getEntities(null,aabb).stream().filter(Entity::isAlive).filter(entity -> entity instanceof LivingEntity).toList();
            for(Entity entity: entities){
                if(entity instanceof LivingEntity user){
                    StandPower standPower = StandPower.get(user);
                    if(standPower != null && standPower.getPowerType() instanceof DaWaeEntityStandType){
                        standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                            effect.addAmount(LIGHTNING,1);
                            if(!user.level().isClientSide && user instanceof ServerPlayer player){
                                PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), LIGHTNING,effect.getAmount(LIGHTNING)));
                            }
                        });
                    }
                }
            }
        }
    }

}