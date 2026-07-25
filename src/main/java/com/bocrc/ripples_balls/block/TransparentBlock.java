package com.bocrc.ripples_balls.block;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.attachments.BlockTransparencyTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TransparentBlock extends Block {
    public TransparentBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (level instanceof Level theLevel){
            BlockTransparencyTracker transparencyTracker = theLevel.getData(AddonDataAttachmentTypes.SCAN);
            if (transparencyTracker.transparentBlocks.containsKey(pos)){
                BlockState state1 = transparencyTracker.transparentBlocks.get(pos).getPrevState();
                return state1.getShape(level, pos);
            }
        }
        return super.getShape(state, level, pos, context);
    }
}
