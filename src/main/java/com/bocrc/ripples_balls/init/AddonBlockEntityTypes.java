package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.block.entity.ChocoSpikeBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AddonBlockEntityTypes {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RipplesAddon.MOD_ID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChocoSpikeBlockEntity>> CHOCO_SPIKE = BLOCK_ENTITY_TYPES.register("choco_spike",
			() -> BlockEntityType.Builder.of(ChocoSpikeBlockEntity::new, AddonBlocks.CHOCO_SPIKE.get()).build(null));
}
