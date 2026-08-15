package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.attachments.BlockTransparencyTracker;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class AddonDataAttachmentTypes {
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, RipplesAddon.MOD_ID);

	public static final Supplier<AttachmentType<Integer>> MEAT = ATTACHMENT_TYPES.register("meat",
			() -> AttachmentType.builder(() -> 100).serialize(Codec.INT).build());

    public static final Supplier<AttachmentType<NailData>> NAILS = ATTACHMENT_TYPES.register("nails",
            () -> AttachmentType.serializable(obj -> obj instanceof LivingEntity entity ? new NailData(entity) : null).build());

	public static final Supplier<AttachmentType<CorpseData>> CORPSE_HOLDER = ATTACHMENT_TYPES.register("corpse_holder",
			() -> AttachmentType.serializable(obj -> obj instanceof Player entity? new CorpseData(entity): null).build());

	public static final Supplier<AttachmentType<Integer>> HEY_YA_INVULN = ATTACHMENT_TYPES.register("hey_ya_invuln",
			() -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build());

	public static final Supplier<AttachmentType<Integer>> HEY_YA_SAVE_COOLDOWN = ATTACHMENT_TYPES.register("hey_ya_save_cooldown",
			() -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build());

    public static final Supplier<AttachmentType<BlockTransparencyTracker>> SCAN = ATTACHMENT_TYPES.register("scan",
            () -> AttachmentType.serializable(obj -> obj instanceof Level level ? new BlockTransparencyTracker(level) : null).build());

	public static final Supplier<AttachmentType<Integer>> ANIM_ID = ATTACHMENT_TYPES.register("anim_id",
			()->AttachmentType.builder(()->0).build());
}
