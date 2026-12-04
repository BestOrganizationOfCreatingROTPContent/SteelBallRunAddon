package com.bocrc.ripples_balls.util;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.item.CorpsePartItem;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.github.standobyte.jojo.init.ModParticles;
import com.github.standobyte.jojo.mechanics.resolve.ResolveCounter;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import com.github.standobyte.jojo.powersystem.standpower.type.StandTypePersistentData;
import com.github.standobyte.jojo.util.functions.IsEntityBoss;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class GameplayEventHandler {
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDeathDrops(LivingDropsEvent event) {
        dropCorpseParts(event);
    }

    private static void dropCorpseParts(LivingDropsEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (!event.getEntity().level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
                if (!CorpseData.get(player).getInventory().isEmpty()) {
                    CorpseData.get(player).getInventory().forEach((slot, item) -> {
                        event.getDrops().add(new ItemEntity(
                                event.getEntity().level(),
                                player.position().x(),
                                player.position().y(),
                                player.position().z(),
                                item));
                        CorpseData.get(player).getInventory().clearPart(slot);
                    });
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void entityTickEvent(EntityTickEvent.Post event) {
        pushCorpseParts(event); // (??) it sometimes desyncs for some reason fixme
    }

    private static void pushCorpseParts(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof ItemEntity item && !item.hasPickUpDelay() && item.getItem().getItem() instanceof CorpsePartItem part) {
            List<Player> nearbyPlayers = item.level().getEntitiesOfClass(Player.class, item.getBoundingBox().inflate(8), e -> {
                if (e instanceof Player p) {
                    StandPower power = StandPower.get(p);
                    return power == null || power.getPowerType() == null ||
                            CorpseData.get(p).getInventory().getPart(part.getType()).getCount() < item.getItem().getMaxStackSize();
                } return false;
            });
            Player player = AddonUtil.getNearestEntity(nearbyPlayers, item);
            if (player == null) return;
            Vec3 toPlayer = player.position().subtract(item.position()).normalize();
            item.addDeltaMovement(toPlayer.scale(0.01));
            if (player.level().isClientSide()) {
                if (item.getRandom().nextFloat() < 0.1f)
                    player.level().addParticle(ModParticles.MENACING.get(), item.getRandomX(1), item.getRandomY() + 0.2, item.getRandomZ(1), 0, 0, 0);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
        pickupCorpse(event);
    }

    private static void pickupCorpse(ItemEntityPickupEvent.Pre event) {
        if (event.getPlayer().isCreative()) return;
        ItemStack stack = event.getItemEntity().getItem();
        if (stack.getItem() instanceof CorpsePartItem part && !event.getItemEntity().hasPickUpDelay()) {
            var data = CorpseData.get(event.getPlayer());
            var inventory = data.getInventory();
            if (inventory.getPart(part.getType()).getCount() >= stack.getMaxStackSize()) return;
            int left = inventory.insertItem(inventory.getSlot(part.getType()), stack.copy(), false).getCount();
            if (left == stack.getCount()) return;
            data.setHadCorpse(true);
            CorpsePartItem.grantStand(event.getPlayer(), part.getType());
            stack.setCount(left);
        }
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onLivingDeath(LivingDeathEvent event) {
        triggerKamikaze(event.getEntity());
        giveExp(event);
    }


    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onLivingRemove(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof LivingEntity livingEntity && livingEntity.getRemovalReason() == Entity.RemovalReason.KILLED) {
            triggerKamikaze(livingEntity);
        }
    }

    private static void triggerKamikaze(LivingEntity livingEntity) {
        if (!livingEntity.level().isClientSide()) {
            for (ItemStack itemStack : livingEntity.getAllSlots()) {
                if (itemStack.getItem() instanceof Equipable equipable) {
                    if (itemStack.get(AddonItemComponents.DETONATIVE) != null) {
                        EquipmentSlot slot = equipable.getEquipmentSlot();
                        if (livingEntity.getItemBySlot(slot).equals(itemStack) && !livingEntity.isInWater()) {
                            itemStack.get(AddonItemComponents.DETONATIVE).explodeAndShrink(livingEntity, itemStack);
                        }
                    }
                }
            }
        }
    }
    // todo move to config after stando implementing jojo config list
    public static final List<DeferredHolder<StandType, ?>> WEAK_STANDS = List.of(
            AddonStands.CTR, AddonStands.CREAM_STARTER, AddonStands.SCARY_MONSTERS,
            AddonStands.SILENT_WAE, AddonStands.TOMB_OF_THE_BOOM);

    /**
     * {@link com.github.standobyte.jojo.powersystem.standpower.GainStandExpOnEnemyDefeat#onLivingDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent)}
     * */
    private static void giveExp(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();
        Level level = target.level();
        if (!level.isClientSide()) {
            DamageSource dmgSource = event.getSource();
            Entity attacker = dmgSource.getEntity();
            if (attacker instanceof LivingEntity user) {
                StandPower userPower = StandPower.get(user);
                if (userPower == null) return;
                boolean ownerFarmsExp = WEAK_STANDS.stream().anyMatch(s -> s.get() == userPower.getPowerType());
                if (ownerFarmsExp && ResolveCounter.attackingTargetGivesResolve(target)) {
                    StandTypePersistentData standData = userPower.getCurTypeData();

                    // exp based on the target's max hp
                    float exp = target.getMaxHealth() / 20;

                    // more exp from boss mobs
                    if (target instanceof Mob mob && IsEntityBoss.check(mob)) {
                        exp *= 20;
                        if (target.getType() == EntityType.ENDER_DRAGON
                                && !((ServerLevel) level).getServer().getWorldData().endDragonFightData().previouslyKilled()) {
                            // 600 exp from ender dragon the first time it's defeated
                            exp *= 3;
                        }
                    }

                    // multiplier from unique characters
                    else if (target.getType() == EntityType.PLAYER && standData.defeatedCharacters.add(target.getUUID())) {
                        exp *= 5;
                    }

                    // multiplier from unique stands
                    StandPower targetStand = StandPower.get(target);
                    if (targetStand != null && targetStand.hasPower()) {
                        ResourceLocation targetStandType = targetStand.getPowerType().getId();
                        if (standData.defeatedStands.add(targetStandType)) {
                            exp *= 20;
                        }
                    }

                    // multiplier from characters with powers
                    PlayerPower targetPower = PlayerPower.get(target);
                    if (targetPower != null && targetPower.hasPower()) {
                        exp *= 10;
                    }

                    standData.addExp(exp * 0.25f, user);
                }
            }
        }
    }
}
