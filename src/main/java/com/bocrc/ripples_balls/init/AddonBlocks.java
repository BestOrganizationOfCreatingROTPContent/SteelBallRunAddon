package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.block.MinionSignalBlock;
import com.bocrc.ripples_balls.block.ChocoSpikeBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AddonBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RipplesAddon.MOD_ID);

	public static final DeferredBlock<MinionSignalBlock> MINION_SIGNAL = BLOCKS.registerBlock("minion_signal", MinionSignalBlock::new,
			BlockBehaviour.Properties.of().replaceable().noCollission().noOcclusion().noLootTable().instabreak().pushReaction(PushReaction.DESTROY));

	public static final DeferredBlock<ChocoSpikeBlock> CHOCO_SPIKE = BLOCKS.registerBlock("choco_spike", ChocoSpikeBlock::new,
			BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.4F).sound(SoundType.WOOL).noOcclusion().pushReaction(PushReaction.DESTROY));
}
