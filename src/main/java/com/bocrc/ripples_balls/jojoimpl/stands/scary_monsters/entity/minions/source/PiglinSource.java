package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.List;

public class PiglinSource extends MinionSource {
    @Override
    public void tick(ScaryMonstersMinion minion) {

        ServerLevel level = (ServerLevel) minion.level();
        if (minion.admireTicks > 0) {
            minion.admireTicks--;
            minion.busyTicks = 2;
            minion.busyLookAt = null;
            if (minion.admireTicks == 0 && minion.getMainHandItem().is(Items.GOLD_INGOT)) {
                minion.getMainHandItem().shrink(1);
                LootTable table = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.PIGLIN_BARTERING);
                List<ItemStack> loot = table.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, minion).create(LootContextParamSets.PIGLIN_BARTER));
                LivingEntity owner = minion.getOwner();
                for (ItemStack stack : loot) {
                    BehaviorUtils.throwItem(minion, stack, owner != null ? owner.position() : minion.position().add(0, 1, 0));
                }
            }
            return;
        }
        if (minion.getTarget() != null || minion.tickCount % 10 != 0) return;
        if (minion.curiousCooldown > 0) {
            minion.curiousCooldown -= 10;
        }

        if (minion.getMainHandItem().isEmpty()) {
            List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, minion.getBoundingBox().inflate(8), item -> item.getItem().is(ItemTags.PIGLIN_LOVED) && !item.hasPickUpDelay());
            if (!items.isEmpty()) {
                ItemEntity item = items.get(0);
                if (minion.distanceToSqr(item) < 1.5 * 1.5) {
                    minion.setItemSlot(EquipmentSlot.MAINHAND, item.getItem().split(1));
                    minion.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
                    if (item.getItem().isEmpty()) {
                        item.discard();
                    } else {
                        item.setItem(item.getItem());
                    }
                    minion.admireTicks = 120;
                    minion.playSound(SoundEvents.PIGLIN_ADMIRING_ITEM, 1, 1);
                } else {
                    minion.getNavigation().moveTo(item, 1);
                }
                return;
            }
        }

        if (minion.curiousCooldown > 0) return;
        List<ScaryMonstersMinion> goldMinions = level.getEntitiesOfClass(ScaryMonstersMinion.class, minion.getBoundingBox().inflate(8), m -> m != minion && m.isAlive() && new ItemStack(m.sourceAsItem()).is(ItemTags.PIGLIN_LOVED));
        if (goldMinions.isEmpty()) return;

        ScaryMonstersMinion gold = goldMinions.get(0);
        if (minion.distanceToSqr(gold) > 2.5 * 2.5) {
            minion.getNavigation().moveTo(gold, 1);
            return;
        }
        minion.playSound(SoundEvents.PIGLIN_ADMIRING_ITEM, 1, 1);
        minion.curiousCooldown = 400;
        if (minion.getMainHandItem().isEmpty() && gold.sourceBlock == null && !gold.sourceStack().isEmpty() && minion.getRandom().nextInt(2) == 0) {
            minion.setItemSlot(EquipmentSlot.MAINHAND, gold.sourceStack().copy());
            minion.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
            gold.sourceItem = ItemStack.EMPTY;
            gold.sourceEntity = null;
            gold.discard();
            minion.admireTicks = 120;
        } else {
            minion.busyTicks = 80;
            minion.busyLookAt = gold;
        }
    }
}