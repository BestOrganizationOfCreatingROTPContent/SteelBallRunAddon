package com.bocrc.ripples_balls.jojoimpl.stands.wired;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class WiredPortalTargeting {
    public record Exit(LivingEntity victim, Vec3 pos, @Nullable BlockPos chest) {}

    @Nullable
    public static Exit find(LivingEntity user, ItemStack bait, Set<Integer> ignore) {
        return findAll(user, bait, ignore).stream()
                .min(Comparator.comparingDouble(exit -> exit.victim().distanceToSqr(user)))
                .orElse(null);
    }

    public static List<Exit> findAll(LivingEntity user, ItemStack bait, Set<Integer> ignore) {
        List<Exit> exits = new ArrayList<>();
        if (bait.isEmpty()) return exits;

        Level level = user.level();
        Item item = bait.getItem();

        if (item instanceof SpawnEggItem egg) {
            EntityType<?> type = egg.getType(bait);
            if (type == null) return exits;

            for (LivingEntity mob : level.getEntitiesOfClass(LivingEntity.class, box(user), e -> canTarget(e, user, ignore) && e.getType() == type)) {
                exits.add(new Exit(mob, above(mob), null));
            }
            return exits;
        }

        for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, box(user), e -> e.isAlive() && e.getItem().is(item))) {
            add(exits, user, ignore, drop.position(), drop.position().add(0, 0.2, 0), null);
        }

        for (LivingEntity holder : level.getEntitiesOfClass(LivingEntity.class, box(user), e -> canTarget(e, user, ignore) && wears(e, item))) {
            exits.add(new Exit(holder, above(holder), null));
        }

        for (ArmorStand stand : level.getEntitiesOfClass(ArmorStand.class, box(user), e -> e.isAlive() && wears(e, item))) {
            add(exits, user, ignore, stand.position(), above(stand), null);
        }

        for (ItemFrame frame : level.getEntitiesOfClass(ItemFrame.class, box(user), e -> e.isAlive() && e.getItem().is(item))) {
            add(exits, user, ignore, frame.position(), frame.position().add(Vec3.atLowerCornerOf(frame.getDirection().getNormal()).scale(0.3)), null);
        }

        for (BlockPos chest : chests(user, item, false)) {
            add(exits, user, ignore, Vec3.atCenterOf(chest), Vec3.atCenterOf(chest).add(0, 0.4, 0), chest);
        }

        if (user instanceof Player player && has(player.getEnderChestInventory(), item)) {
            for (BlockPos chest : chests(user, item, true)) {
                add(exits, user, ignore, Vec3.atCenterOf(chest), Vec3.atCenterOf(chest).add(0, 0.4, 0), chest);
            }
        }

        return exits;
    }

    private static void add(List<Exit> exits, LivingEntity user, Set<Integer> ignore, Vec3 at, Vec3 exitPos, @Nullable BlockPos chest) {
        LivingEntity victim = closestTo(user, at, ignore);
        if (victim != null) exits.add(new Exit(victim, exitPos, chest));
    }

    public static void animateChest(Level level, BlockPos pos, boolean open) {
        lid(level, pos, open);
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            lid(level, pos.relative(ChestBlock.getConnectedDirection(state)), open);
        }
    }

    private static void lid(Level level, BlockPos pos, boolean open) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof ChestBlock || state.getBlock() instanceof EnderChestBlock)) return;

        level.blockEvent(pos, state.getBlock(), 1, open ? 1 : 0);
        level.playSound(null, pos, open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5F, 1.0F);
    }

    @Nullable
    private static LivingEntity closestTo(LivingEntity user, Vec3 pos, Set<Integer> ignore) {
        return user.level().getEntitiesOfClass(LivingEntity.class, new AABB(pos, pos).inflate(6), e -> canTarget(e, user, ignore) && e != user.getVehicle()).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos)))
                .orElse(null);
    }

    private static boolean canTarget(LivingEntity entity, LivingEntity user, Set<Integer> ignore) {
        return entity != user && !(entity instanceof ArmorStand) && entity.isAlive() && entity.isPickable() && !ignore.contains(entity.getId());
    }

    private static boolean wears(LivingEntity entity, Item item) {
        for (ItemStack stack : entity.getAllSlots()) {
            if (stack.is(item)) return true;
        }
        return false;
    }

    private static List<BlockPos> chests(LivingEntity user, Item item, boolean ender) {
        List<BlockPos> chests = new ArrayList<>();
        double range = ender ? 8 : 24;
        int chunks = Mth.ceil(range / 16);
        ChunkPos base = user.chunkPosition();
        for (int dx = -chunks; dx <= chunks; dx++) {
            for (int dz = -chunks; dz <= chunks; dz++) {
                LevelChunk chunk = user.level().getChunkSource().getChunkNow(base.x + dx, base.z + dz);
                if (chunk == null) continue;

                for (BlockEntity block : chunk.getBlockEntities().values()) {
                    boolean match = ender ? block instanceof EnderChestBlockEntity : block instanceof ChestBlockEntity chest && has(chest, item);
                    if (match && block.getBlockPos().distToCenterSqr(user.position()) <= range * range) chests.add(block.getBlockPos());
                }
            }
        }
        return chests;
    }

    private static boolean has(Container container, Item item) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            if (container.getItem(slot).is(item)) return true;
        }
        return false;
    }

    private static Vec3 above(LivingEntity entity) {
        return entity.position().add(0, entity.getBbHeight() + 0.6, 0);
    }

    private static AABB box(LivingEntity user) {
        return user.getBoundingBox().inflate(48);
    }
}
