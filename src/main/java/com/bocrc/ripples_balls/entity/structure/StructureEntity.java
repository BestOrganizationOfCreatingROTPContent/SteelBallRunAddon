package com.bocrc.ripples_balls.entity.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

public class StructureEntity extends Entity {
    private static final List<StructureEntity> ALL = new CopyOnWriteArrayList<>();
    private final Map<BlockPos, BlockState> originalBlocks = new HashMap<>();
    private StructureEntityTemplate template;
    private boolean shown;

    public StructureEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    protected ResourceLocation getTemplateId() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(getType());
    }

    public StructureEntityTemplate getTemplate() {
        if (template == null) template = StructureEntityTemplate.get(getTemplateId());
        return template;
    }

    protected void onTemplateChanged() {
        if (level().isClientSide()) restoreClientBlocks();
        template = null;
        shown = false;
        setBoundingBox(makeBoundingBox());
    }

    public BlockPos getBaseBlockPos() {
        Vec3i size = getTemplate().size;
        return new BlockPos(Mth.floor(getX()) - size.getX() / 2, Mth.floor(getY()), Mth.floor(getZ()) - size.getZ() / 2);
    }

    public boolean isVisibleTo(Player player) {
        return true;
    }

    public boolean blocksEditing(BlockPos pos) {
        return getBoundingBox().intersects(new AABB(pos));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) return;
        boolean visible = isVisibleToLocalPlayer();
        if (visible && (!shown || tickCount % 20 == 1)) {
            replaceClientBlocks();
            shown = true;
        }
        else if (!visible && shown) {
            restoreClientBlocks();
            shown = false;
        }
    }

    private boolean isVisibleToLocalPlayer() {
        for (Player player : level().players()) {
            if (player.isLocalPlayer()) return isVisibleTo(player);
        }
        return false;
    }

    private void replaceClientBlocks() {
        StructureEntityTemplate template = getTemplate();
        BlockPos base = getBaseBlockPos();
        for (int x = 0; x < template.size.getX(); x++) {
            for (int y = 0; y < template.size.getY(); y++) {
                for (int z = 0; z < template.size.getZ(); z++) {
                    BlockPos pos = base.offset(x, y, z);
                    if (!level().hasChunkAt(pos) || template.voids.contains(new BlockPos(x, y, z))) continue;
                    BlockState wanted = template.blocks.getOrDefault(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
                    BlockState current = level().getBlockState(pos);
                    if (current == wanted) continue;
                    originalBlocks.put(pos, current);
                    level().setBlock(pos, wanted, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
        }
    }

    private void restoreClientBlocks() {
        originalBlocks.forEach((pos, state) -> {
            if (level().hasChunkAt(pos))
                level().setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
        });
        originalBlocks.clear();
    }

    @Override
    protected AABB makeBoundingBox() {
        Vec3i size = getTemplate().size;
        BlockPos base = getBaseBlockPos();
        return new AABB(base.getX(), base.getY(), base.getZ(), base.getX() + size.getX(), base.getY() + size.getY(), base.getZ() + size.getZ());
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        ALL.add(this);
    }

    @Override
    public void onRemovedFromLevel() {
        super.onRemovedFromLevel();
        ALL.remove(this);
        if (level().isClientSide()) restoreClientBlocks();
    }

    @Override public void kill() {}
    @Override public boolean isInvulnerableTo(DamageSource source) { return true; }
    @Override public boolean isInvisible() { return true; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean canBeCollidedWith() { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {}
    @Override protected void readAdditionalSaveData(CompoundTag compound) {}
    @Override protected void addAdditionalSaveData(CompoundTag compound) {}

    public static List<StructureEntity> getAll(Level level) {
        if (ALL.isEmpty()) return List.of();
        List<StructureEntity> result = new ArrayList<>();
        for (StructureEntity structure : ALL) {
            if (structure.level() == level) result.add(structure);
        }
        return result;
    }

    public static List<StructureEntity> getIn(Level level, AABB box) {
        if (ALL.isEmpty()) return List.of();
        List<StructureEntity> result = new ArrayList<>();
        for (StructureEntity structure : ALL) {
            if (structure.level() == level && structure.getBoundingBox().intersects(box)) result.add(structure);
        }
        return result;
    }

    @Nullable
    public static StructureEntity find(Level level, BlockPos pos) {
        if (ALL.isEmpty()) return null;
        for (StructureEntity structure : ALL) {
            if (structure.level() == level && structure.getBoundingBox().intersects(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1)) return structure;
        }
        return null;
    }

    public static boolean isEditBlocked(Level level, BlockPos pos) {
        if (ALL.isEmpty()) return false;
        for (StructureEntity structure : ALL) {
            if (structure.level() == level && structure.blocksEditing(pos)) return true;
        }
        return false;
    }

    public static boolean isHiddenBlock(Level level, BlockPos pos) {
        StructureEntity structure = find(level, pos);
        return structure != null && !structure.getTemplate().voids.contains(pos.subtract(structure.getBaseBlockPos()));
    }

    public static BlockState overrideState(Level level, BlockPos pos, BlockState original) {
        StructureEntity structure = find(level, pos);
        if (structure == null) return original;
        BlockPos local = pos.subtract(structure.getBaseBlockPos());
        if (structure.getTemplate().voids.contains(local)) return original;
        return structure.getTemplate().blocks.getOrDefault(local, Blocks.AIR.defaultBlockState());
    }
}
