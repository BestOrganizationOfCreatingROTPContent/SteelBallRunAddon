package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.entity.CorpseEntity;
import com.bocrc.ripples_balls.entity.projectile.ExplosiveProjectile;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.*;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKBombEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatDeformEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHarmEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHealEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.NailProjectile;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.VoidEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.github.standobyte.jojo.adventure.npc.PowerUserMobEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public final class AddonEntityTypes {
	public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, RipplesAddon.MOD_ID);

	public static final DeferredHolder<EntityType<?>, EntityType<MeatHarmEntity>> MEAT_HARM = ENTITY_TYPES.register("meat_harm", key ->
			EntityType.Builder.<MeatHarmEntity>of(MeatHarmEntity::new, MobCategory.MISC)
//			.noLootTable()
					.sized(0.125F, 0.125F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<MeatHealEntity>> MEAT_HEAL = ENTITY_TYPES.register("meat_heal", key ->
			EntityType.Builder.<MeatHealEntity>of(MeatHealEntity::new, MobCategory.MISC)
//			.noLootTable()
					.sized(0.125F, 0.125F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<MeatDeformEntity>> MEAT_DEFORM = ENTITY_TYPES.register("meat_deform", key ->
			EntityType.Builder.<MeatDeformEntity>of(MeatDeformEntity::new, MobCategory.MISC)
//			.noLootTable()
					.sized(0.125F, 0.125F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build(createIDFor(key)));


    public static final DeferredHolder<EntityType<?>, EntityType<ActedStandEntity>> ACTED_STAND = ENTITY_TYPES.register("acted_stand", key ->
            EntityType.Builder.of(ActedStandEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .sized(0.6F, 1.8F)
                    .eyeHeight(1.62F)
                    .vehicleAttachment(Player.DEFAULT_VEHICLE_ATTACHMENT)
                    .clientTrackingRange(32)
                    .updateInterval(2)
                    .build(createIDFor(key)));

    public static final DeferredHolder<EntityType<?>, EntityType<SteelBallProjectile>> STEEL_BALL = ENTITY_TYPES.register("steel_ball", key ->
            EntityType.Builder.<SteelBallProjectile>of(SteelBallProjectile::new, MobCategory.MISC)
//			.noLootTable()
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(createIDFor(key)));

    public static final DeferredHolder<EntityType<?>, EntityType<BNRWKBombEntity>> BNRWK_BOMB = ENTITY_TYPES.register("bnrwk_bomb", key ->
            EntityType.Builder.<BNRWKBombEntity>of(BNRWKBombEntity::new, MobCategory.MISC)
//			.noLootTable()
                    .sized(0.4F, 0.4F)
                    .build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<CorpseEntity>> CORPSE = ENTITY_TYPES.register("corpse", key ->
			EntityType.Builder.<CorpseEntity>of(CorpseEntity::new, MobCategory.MISC)
					.noSummon()
					.sized(0.6f, 2f)
					.build(createIDFor(key)));

    public static final DeferredHolder<EntityType<?>, EntityType<NailProjectile>> NAIL = ENTITY_TYPES.register("nail", key ->
            EntityType.Builder.<NailProjectile>of(NailProjectile::new, MobCategory.MISC)
//			.noLootTable()
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<WormholeEntity>> WORMHOLE = ENTITY_TYPES.register("wormhole", key ->
			EntityType.Builder.of(WormholeEntity::new, MobCategory.MISC)
					.sized(0.8f, 0.1f)
					.clientTrackingRange(4)
					.updateInterval(5)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<VoidEntity>> VOID = ENTITY_TYPES.register("void", key ->
			EntityType.Builder.<VoidEntity>of(VoidEntity::new, MobCategory.MISC)
					.sized(0.4f, 0.05f)
					.clientTrackingRange(4)
					.updateInterval(5)
					.build(createIDFor(key)));

    public static final DeferredHolder<EntityType<?>, EntityType<BlockBallProjectile>> BLOCK_BALL = ENTITY_TYPES.register("block_ball", key ->
            EntityType.Builder.<BlockBallProjectile>of(BlockBallProjectile::new, MobCategory.MISC)
//			.noLootTable()
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<SteelBallOnGround>> STEEL_BALL_ON_GROUND = ENTITY_TYPES.register("steel_ball_block_shard_shooter", key ->
			EntityType.Builder.<SteelBallOnGround>of(SteelBallOnGround::new, MobCategory.MISC)
//			.noLootTable()
					.sized(0.25F, 0.25F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<ExplosiveProjectile>> EXPLOSIVE = ENTITY_TYPES.register("explosive", key ->
			EntityType.Builder.<ExplosiveProjectile>of(ExplosiveProjectile::new, MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<SpinMaster>> SPIN_MASTER = ENTITY_TYPES.register("spin_master", key ->
			EntityType.Builder.<SpinMaster>of(SpinMaster::new, MobCategory.MISC)
					.sized(0.6F, 1.8F)
					.eyeHeight(1.62F)
					.vehicleAttachment(Player.DEFAULT_VEHICLE_ATTACHMENT)
					.clientTrackingRange(32)
					.updateInterval(2)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<IllusionEntity>> ILLUSION = ENTITY_TYPES.register("illusion", key ->
			EntityType.Builder.<IllusionEntity>of(IllusionEntity::new, MobCategory.MISC)
					.sized(0.1F, 0.1F)
					.clientTrackingRange(32)
					.updateInterval(2)
					.build(createIDFor(key)));


	@SubscribeEvent
	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(ACTED_STAND.get(), StandEntity.createAttributes().build());
		event.put(SPIN_MASTER.get(), PowerUserMobEntity.createAttributes().build());
		event.put(ILLUSION.get(), IllusionEntity.createLivingAttributes().build());
	}

	public static String createIDFor(ResourceLocation key) {
		return key.toString();
	}
}
