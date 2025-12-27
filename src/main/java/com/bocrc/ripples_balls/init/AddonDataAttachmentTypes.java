package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.SteelBallRipplesAddon;

import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class AddonDataAttachmentTypes {
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, SteelBallRipplesAddon.MOD_ID);

	public static final Supplier<AttachmentType<Integer>> MEAT = ATTACHMENT_TYPES.register(
			"meat", () -> AttachmentType.builder(() -> 100).serialize(Codec.INT).build()
	);


}
