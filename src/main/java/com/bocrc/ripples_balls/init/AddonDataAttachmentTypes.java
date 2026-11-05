package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesInventory;
import com.bocrc.ripples_balls.jojoimpl.stands.civil_war.guilt.GuiltData;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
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

	public static final Supplier<AttachmentType<GuiltData>> GUILT = ATTACHMENT_TYPES.register("guilt",
			() -> AttachmentType.serializable(obj -> obj instanceof LivingEntity entity ? new GuiltData(entity) : null).build());

	public static final Supplier<AttachmentType<CorpseData>> CORPSE_HOLDER = ATTACHMENT_TYPES.register("corpse_holder",
			() -> AttachmentType.serializable(obj -> obj instanceof Player entity? new CorpseData(entity): null).build());

	public static final Supplier<AttachmentType<HorseClothesInventory>> HORSE_CLOTHES = ATTACHMENT_TYPES.register("horse_clothes",
			() -> AttachmentType.serializable(obj -> obj instanceof Mob mount && HorseClothesInventory.getClothesTag(mount) != null ? new HorseClothesInventory(mount) : null).build());

	public static final Supplier<AttachmentType<LivingBodyPartsData>> BODY_PARTS = ATTACHMENT_TYPES.register("body_parts",
			() -> AttachmentType.serializable(obj -> obj instanceof LivingEntity entity ? new LivingBodyPartsData(entity) : null).build());

	// cigarettos
	public static final Supplier<AttachmentType<Integer>> EXHALE_TICKS = ATTACHMENT_TYPES.register("exhale_ticks",
			() -> AttachmentType.builder(() -> 0).build());
	// don't kill me plz
	public static final Supplier<AttachmentType<Boolean>> CREATIVE_FLYING = ATTACHMENT_TYPES.register("creative_flying",
			() -> AttachmentType.builder(() -> false).sync(ByteBufCodecs.BOOL).build());

	public static final Supplier<AttachmentType<Integer>> HEY_YA_INVULN = ATTACHMENT_TYPES.register("hey_ya_invuln",
			() -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build());

	public static final Supplier<AttachmentType<Integer>> HEY_YA_SAVE_COOLDOWN = ATTACHMENT_TYPES.register("hey_ya_save_cooldown",
			() -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build());
}