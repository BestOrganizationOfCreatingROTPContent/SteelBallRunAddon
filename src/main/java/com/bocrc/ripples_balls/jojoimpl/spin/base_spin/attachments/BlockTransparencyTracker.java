package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.attachments;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber
public class BlockTransparencyTracker implements INBTSerializable<CompoundTag> {

    private Level thisLevel;
    public Map<BlockPos, BlockTransparency> transparentBlocks = new HashMap<>();

    public BlockTransparencyTracker(Level level){
        thisLevel = level;
    }

    private Level level(){
        return thisLevel;
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post event) {
        Level level = event.getLevel();
        BlockTransparencyTracker transparencyTracker = level.getData(AddonDataAttachmentTypes.SCAN);
        var blockPoses = transparencyTracker.transparentBlocks.keySet().iterator();
        while (blockPoses.hasNext()) {
            BlockPos blockPos = blockPoses.next();
            BlockTransparency blockTransparency = transparencyTracker.transparentBlocks.get(blockPos);
            if (blockTransparency != null) {
                blockTransparency.tick();
                if (blockTransparency.getTicksBeforeReverting() == 0) {
                    blockPoses.remove();
                }
            }
            else {
                blockPoses.remove();
            }
        }
    }

    public void addBlockTransparency(BlockPos pos){
        BlockState state = thisLevel.getBlockState(pos);
        transparentBlocks.put(pos, new BlockTransparency(100, state));
        BlockPos otherHalf = otherHalfPos(state, pos);
        if (otherHalf != null && thisLevel.getBlockState(otherHalf).is(state.getBlock())) {
            transparentBlocks.put(otherHalf, new BlockTransparency(100, thisLevel.getBlockState(otherHalf)));
        }
    }

    private static BlockPos otherHalfPos(BlockState state, BlockPos pos) {
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            return state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
        }
        if (state.getBlock() instanceof BedBlock) {
            return pos.relative(BedBlock.getConnectedDirection(state));
        }
        return null;
    }


    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();

        return null;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {

    }

    public static class BlockTransparency {
        private int ticksBeforeReverting;
        private BlockState prevState;

        public BlockTransparency(int ticksBeforeReverting, BlockState prevState){
            this.ticksBeforeReverting = ticksBeforeReverting;
            this.prevState = prevState;
        }

        public int getTicksBeforeReverting(){
            return ticksBeforeReverting;
        }

        public BlockState getPrevState(){
            return prevState;
        }

        public void setPrevState(BlockState prevState){
            this.prevState = prevState;
        }

        public void tick() {
            ticksBeforeReverting = Math.max(0, ticksBeforeReverting - 1);
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, BlockTransparency> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, BlockTransparency::getTicksBeforeReverting,
                ByteBufCodecs.idMapper(Block.BLOCK_STATE_REGISTRY), BlockTransparency::getPrevState,
                BlockTransparency::new
        );

    }
}
