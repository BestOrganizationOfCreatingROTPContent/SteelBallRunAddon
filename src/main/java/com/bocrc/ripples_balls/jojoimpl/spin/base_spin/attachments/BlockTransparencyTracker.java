package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.attachments;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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
                if (level.isClientSide()) {
                    level.setBlockAndUpdate(blockPos, Blocks.BARRIER.defaultBlockState());
                }
                if (blockTransparency.getTicksBeforeReverting() == 0) {
                    if (level.isClientSide()) {
                        level.setBlockAndUpdate(blockPos, transparencyTracker.transparentBlocks.get(blockPos).getPrevState());
                    }
                    blockPoses.remove();
                }
            }
            else {
                blockPoses.remove();
            }
        }
        RipplesAddon.getLogger().info("{}", transparencyTracker.transparentBlocks.size());
    }

    public void addBlockTransparency(BlockPos pos){
        transparentBlocks.put(pos, new BlockTransparency(100, thisLevel.getBlockState(pos)));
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
