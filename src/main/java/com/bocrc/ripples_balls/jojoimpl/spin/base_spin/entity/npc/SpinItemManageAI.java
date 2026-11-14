package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc;

import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallOnGround;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.adventure.npc.ai.inventory.ItemManageAI;
import com.github.standobyte.jojo.mixin.entity_like_player.npc.InventoryAccessor;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.SwordItem;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SpinItemManageAI extends ItemManageAI {

    public SpinItemManageAI() {

    }

    public ArrayList<ItemStack> findSuitableWeapons(Inventory inventory) {
        NonNullList<ItemStack> innerStorage = ((InventoryAccessor) inventory).getCompartments().getFirst();
        ArrayList<ItemStack> suitableItems = new ArrayList<>();
        for (int i = 1; i < innerStorage.size(); i++) {
            ItemStack itemStack = innerStorage.get(i);
            if (itemStack.getItem() instanceof ProjectileItem) {
                suitableItems.add(itemStack);
            }
        }
        suitableItems.sort((itemStack1, itemStack2) -> {
            if ((itemStack1.getItem() instanceof SteelBallItem) && (itemStack2.getItem() instanceof SteelBallItem))
                return 0;
            if (itemStack1.getItem() instanceof SteelBallItem) return -1;
            return 1;
        });
        return suitableItems;
    }

    public static int findSteelBallSlot(Inventory inventory) {
        for (int i = 1; i < inventory.items.size(); i++) {
            if (inventory.items.get(i).getItem() instanceof SteelBallItem) return i;
        }
        return -1;
    }

    public static boolean isJunkInHand(ItemStack inHand) {
        return !inHand.isEmpty() && !(inHand.getItem() instanceof ProjectileItem) && !(inHand.getItem() instanceof SwordItem);
    }

    protected void putBallInHand(Mob mob, Player playerWrapper, InteractionHand hand, ItemStack ball) {
        Inventory inventory = playerWrapper.getInventory();
        ItemStack junk = mob.getItemInHand(hand).copy();
        if (hand == InteractionHand.OFF_HAND) inventory.offhand.set(0, ball);
        else inventory.items.set(0, ball);
        if (!junk.isEmpty() && !inventory.add(junk)) mob.spawnAtLocation(junk);
    }

    protected void takeSteelBallsInHands(Mob mob, Player playerWrapper) {
        Inventory inventory = playerWrapper.getInventory();
        for (InteractionHand hand : InteractionHand.values()) {
            if (!LivingBodyPartsData.hasHand(mob, hand) || !isJunkInHand(mob.getItemInHand(hand))) continue;
            int ballSlot = findSteelBallSlot(inventory);
            if (ballSlot < 0) return;
            putBallInHand(mob, playerWrapper, hand, inventory.items.get(ballSlot).split(1));
        }
    }

    @Override
    public void customServerAiStep(Mob mob, Player playerWrapper) {
        super.customServerAiStep(mob, playerWrapper);
        takeSteelBallsInHands(mob, playerWrapper);
        ArrayList<ItemStack> throwables = findSuitableWeapons(playerWrapper.getInventory());
        if (mob.getMainHandItem().isEmpty()) mainHandEmptyTicks++;
        else mainHandEmptyTicks = 0;
        if (mob.getOffhandItem().isEmpty()) offHandEmptyTicks++;
        else offHandEmptyTicks = 0;
        boolean ballIsOut = !mob.level().getEntitiesOfClass(SteelBallProjectile.class, mob.getBoundingBox().inflate(64), ball -> ball.getOwner() == mob).isEmpty()
                || !mob.level().getEntitiesOfClass(SteelBallOnGround.class, mob.getBoundingBox().inflate(64), ball -> ball.getOwner() == mob).isEmpty();
        for (InteractionHand hand : InteractionHand.values()) {
            if (throwables.isEmpty() || !LivingBodyPartsData.hasHand(mob, hand)) continue;
            if (mob.getItemInHand(hand).isEmpty()) {
                if (ballIsOut && (hand == InteractionHand.MAIN_HAND ? mainHandEmptyTicks : offHandEmptyTicks) < 300) continue;
                ItemStack stack = throwables.getFirst();
                if (hand == InteractionHand.OFF_HAND) playerWrapper.getInventory().offhand.set(0, stack.copy());
                else playerWrapper.getInventory().items.set(0, stack.copy());
                stack.setCount(0);
                throwables.removeFirst();
            }
        }

        InteractionHand freeHand = null;
        for (InteractionHand hand : InteractionHand.values()) {
            if (!LivingBodyPartsData.hasHand(mob, hand)) continue;
            ItemStack inHand = mob.getItemInHand(hand);
            if (inHand.isEmpty() || isJunkInHand(inHand)) freeHand = hand;
        }
        if (freeHand == null) {
            lostBall = null;
            ballUnderAttack = false;
            return;
        }
        findLostBall(mob);
        pickUpLostBall(mob, playerWrapper, freeHand);
    }

    private int mainHandEmptyTicks = 0;
    private int offHandEmptyTicks = 0;
    public Entity lostBall = null;
    public boolean ballUnderAttack = false;
    private int ticksUntilNextBallSearch = 0;

    public static boolean isLostSteelBall(Entity entity, Mob mob) {
        if (entity instanceof ItemEntity itemEntity) {
            return itemEntity.getItem().getItem() instanceof SteelBallItem && !itemEntity.hasPickUpDelay();
        }
        if (entity instanceof SteelBallOnGround ballOnGround) {
            return ballOnGround.getOwner() == mob;
        }
        return false;
    }

    protected void findLostBall(Mob mob) {
        if (lostBall != null && lostBall.isAlive()) return;
        lostBall = null;
        ballUnderAttack = false;
        if (--ticksUntilNextBallSearch > 0) return;
        ticksUntilNextBallSearch = 20;
        List<Entity> balls = mob.level().getEntities(mob, mob.getBoundingBox().inflate(24), entity -> isLostSteelBall(entity, mob)
                && mob.level().getEntitiesOfClass(SpinMaster.class, mob.getBoundingBox().inflate(24), other -> other != mob && other.ballManager.lostBall == entity).isEmpty());
        lostBall = balls.stream().min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
    }

    protected void pickUpLostBall(Mob mob, Player playerWrapper, InteractionHand hand) {
        if (lostBall == null) return;
        ballUnderAttack = mob.getTarget() != null && (mob.getTarget().distanceToSqr(lostBall) < mob.distanceToSqr(lostBall) && mob.getTarget().distanceToSqr(lostBall) < 6 * 6
                || mob.distanceToSqr(lostBall) > 3 * 3 && SpinRangedCombatAI.isUnderRangedThreat(mob, mob.getTarget())
                || mob.getHealth() < mob.getMaxHealth() * 0.35F && mob.getTarget().distanceToSqr(lostBall) < 10 * 10);
        if (ballUnderAttack) return;
        if (mob.distanceToSqr(lostBall) > 2.25) {
            if (mob.tickCount % 10 == 0) mob.getNavigation().moveTo(lostBall, 1.2);
            return;
        }
        ItemStack ball;
        if (lostBall instanceof ItemEntity itemEntity) {
            ball = itemEntity.getItem().copyWithCount(1);
            mob.take(itemEntity, 1);
            itemEntity.getItem().shrink(1);
        } else {
            ball = ((SteelBallOnGround) lostBall).getItem();
            lostBall.discard();
        }
        putBallInHand(mob, playerWrapper, hand, ball);
        mob.getNavigation().stop();
        lostBall = null;
    }
}
