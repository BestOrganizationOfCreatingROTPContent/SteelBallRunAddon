package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BombComponent;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class AddonDataAttachmentTypes {
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, RipplesAddon.MOD_ID);

	public static final Supplier<AttachmentType<Integer>> MEAT = ATTACHMENT_TYPES.register(
			"meat", () -> AttachmentType.builder(() -> 100).serialize(Codec.INT).build()
	);

    public static final Supplier<AttachmentType<BombComponent>> BOMB = ATTACHMENT_TYPES.register("bomb_component",
            () -> AttachmentType.builder(obj -> obj instanceof LivingEntity entity ? new BombComponent(entity) : null).build());


}
