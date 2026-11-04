package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.camp.CampStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AddonStructureTypes {
	public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, RipplesAddon.MOD_ID);

	public static final DeferredHolder<StructureType<?>, StructureType<CampStructure>> CAMP =
			STRUCTURE_TYPES.register("camp", () -> () -> CampStructure.CODEC);
}
