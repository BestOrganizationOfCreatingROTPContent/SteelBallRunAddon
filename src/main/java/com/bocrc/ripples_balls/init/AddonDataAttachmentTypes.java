package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesInventory;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.attachments.BlockTransparencyTracker;
import com.bocrc.ripples_balls.jojoimpl.stands.civil_war.guilt.GuiltData;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.SoundInfo;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBDisguiseData;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.UUID;
import java.util.function.Supplier;

public final class AddonDataAttachmentTypes {
	public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, RipplesAddon.MOD_ID);

	public static final Supplier<AttachmentType<Integer>> MEAT = ATTACHMENT_TYPES.register("meat",
			() -> AttachmentType.builder(() -> 100).serialize(Codec.INT).build());

	public static final Supplier<AttachmentType<UUID>> CREAM_STARTER_TRACKER = ATTACHMENT_TYPES.register("cream_starter_tracker",
			() -> AttachmentType.builder(() -> UUID.fromString("96c5cfec-3457-4a6a-aab2-b1d6e7f91ca6")).serialize(UUIDUtil.CODEC).build());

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

    public static final Supplier<AttachmentType<BlockTransparencyTracker>> SCAN = ATTACHMENT_TYPES.register("scan",
            () -> AttachmentType.serializable(obj -> obj instanceof Level level ? new BlockTransparencyTracker(level) : null).build());

	public static final Supplier<AttachmentType<Integer>> ANIM_ID = ATTACHMENT_TYPES.register("anim_id",
			() -> AttachmentType.builder(() -> 0).build());

	public static final Supplier<AttachmentType<Boolean>> SEES_OPTICAL_ILLUSION = ATTACHMENT_TYPES.register("sees_optical_illusion",
			() -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).build());

	public static final Supplier<AttachmentType<UUID>> OPTICAL_ILLUSION_ID = ATTACHMENT_TYPES.register("optical_illusion_id",
			() -> AttachmentType.builder(() -> UUID.fromString("681a5650-b715-4b39-b1b5-86b399dbba69")).serialize(UUIDUtil.CODEC).build());

	public static final Supplier<AttachmentType<Vec3>> OPTICAL_ILLUSION_OFFSET = ATTACHMENT_TYPES.register("optical_illusion_offset",
			() -> AttachmentType.builder(() -> Vec3.ZERO).serialize(Vec3.CODEC).build());

	public static final Supplier<AttachmentType<SoundInfo>> SOUNDS_WAE = ATTACHMENT_TYPES.register("sound_wae",()->
			AttachmentType.builder(SoundInfo::new).serialize(SoundInfo.CODEC).build());

	public static final Supplier<AttachmentType<TotBDisguiseData>> PLAYER_DISGUISE = ATTACHMENT_TYPES.register("player_disguise",
			() -> AttachmentType.builder(obj -> obj instanceof Player entity? new TotBDisguiseData(entity): null).serialize(TotBDisguiseData.CODEC).sync(TotBDisguiseData.STREAM_CODEC).build());

	public static final Supplier<AttachmentType<Boolean>> PROJECTILE_SHARE_MAGNETISM = ATTACHMENT_TYPES.register("projectile_share_magnetism",
			() -> AttachmentType.builder(obj -> obj instanceof Projectile? false: null).build());

	public static final Supplier<AttachmentType<UUID>> MAGNET_BINDING_LATEST_TARGET_ID = ATTACHMENT_TYPES.register("magnet_binding_latest_target_id",
			() -> AttachmentType.builder(() -> RipplesAddon.DEFAULT_UUID).serialize(UUIDUtil.CODEC).sync(UUIDUtil.STREAM_CODEC).build());

    public static final Supplier<AttachmentType<Integer>> DISASSEMBLE_TICKS = ATTACHMENT_TYPES.register("disassemble_ticks",
            () -> AttachmentType.builder(obj -> obj instanceof Projectile? 0: null).serialize(Codec.INT).build());
}
