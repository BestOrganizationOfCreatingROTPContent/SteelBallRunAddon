package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class SpaceDistortionAbility extends TuskAbility {
    public static final Map<GlobalPos, RemovedBlock> removedBlocks = new HashMap<>();

    public SpaceDistortionAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, SpaceDistortion::new);
        setDefaultPhaseLength(ActionPhase.RECOVERY,10);
    }

    @Override
    public int requiredAct() {
        return 3;
    }

    public static void removeBlockForAWhile(ServerLevel level, BlockPos pos, int ticks) {
        GlobalPos key = GlobalPos.of(level.dimension(), pos.immutable());
        if (removedBlocks.containsKey(key)) {
            removedBlocks.get(key).restoreAt = Math.max(removedBlocks.get(key).restoreAt, level.getGameTime() + ticks);
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0) return;

        BlockEntity blockEntity = level.getBlockEntity(pos);
        CompoundTag tag = blockEntity != null ? blockEntity.saveWithFullMetadata(level.registryAccess()) : null;
        if (blockEntity != null) Clearable.tryClear(blockEntity);
        removedBlocks.put(key, new RemovedBlock(state, tag, level.getGameTime() + ticks));
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.02);
    }

    public static void restoreBlocks(ServerLevel level) {
        Iterator<Map.Entry<GlobalPos, RemovedBlock>> iterator = removedBlocks.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<GlobalPos, RemovedBlock> entry = iterator.next();
            if (entry.getKey().dimension() != level.dimension() || level.getGameTime() < entry.getValue().restoreAt) continue;

            if (!level.getEntitiesOfClass(LivingEntity.class, new AABB(entry.getKey().pos())).isEmpty()) {
                entry.getValue().restoreAt = level.getGameTime() + 10;
                continue;
            }
            restoreBlock(level, entry.getKey().pos(), entry.getValue());
            iterator.remove();
        }
    }

    public static void restoreAll(MinecraftServer server) {
        for (Map.Entry<GlobalPos, RemovedBlock> entry : removedBlocks.entrySet()) {
            ServerLevel level = server.getLevel(entry.getKey().dimension());
            if (level != null) {
                restoreBlock(level, entry.getKey().pos(), entry.getValue());
            }
        }
        removedBlocks.clear();
    }

    private static void restoreBlock(ServerLevel level, BlockPos pos, RemovedBlock removed) {
        if (!level.getBlockState(pos).canBeReplaced()) {
            if (removed.blockEntity != null && BlockEntity.loadStatic(pos, removed.state, removed.blockEntity, level.registryAccess()) instanceof Container container) {
                Containers.dropContents(level, pos, container);
            }
            Block.popResource(level, pos, new ItemStack(removed.state.getBlock()));
            return;
        }
        level.setBlock(pos, removed.state, 2 | 16);
        if (removed.blockEntity != null && level.getBlockEntity(pos) != null) {
            level.getBlockEntity(pos).loadWithComponents(removed.blockEntity, level.registryAccess());
            level.getBlockEntity(pos).setChanged();
        }
        level.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.02);
    }

    public static class SpaceDistortion extends EntityActionInstance {
        public SpaceDistortion(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (!level().isClientSide()) {
                Vec3 center = performer.getEyePosition().add(getPowerUser().getLookAngle().scale(2.5));
                BlockPos centerPos = BlockPos.containing(center);
                for (BlockPos pos : BlockPos.betweenClosed(centerPos.offset(-1, -1, -1), centerPos.offset(1, 1, 1))) {
                    removeBlockForAWhile((ServerLevel) level(), pos, 100);
                }
                level().playSound(null, center.x, center.y, center.z, AddonSoundEvents.TUSK_WORMHOLE_OPEN.get(), performer.getSoundSource(), 1, 0.7F);
                AbilityCooldownTracker.setCooldown(getPowerUser(), ability.getAbilityId(), 60);
            }
        }
    }

    public static class RemovedBlock {
        public final BlockState state;
        public final CompoundTag blockEntity;
        public long restoreAt;

        public RemovedBlock(BlockState state, CompoundTag blockEntity, long restoreAt) {
            this.state = state;
            this.blockEntity = blockEntity;
            this.restoreAt = restoreAt;
        }
    }
}
