package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.entity.projectile.ChocoSpikeNeedleEntity;
import com.bocrc.ripples_balls.entity.CorpseEntity;
import com.bocrc.ripples_balls.entity.structure.StructureEntity;
import com.bocrc.ripples_balls.entity.projectile.ExplosiveProjectile;
import com.bocrc.ripples_balls.jojoimpl.body_parts.SeveredPartEntity;
import com.bocrc.ripples_balls.jojoimpl.devil_palm.DevilPalmEntity;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.BlockBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.*;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.executioners.ExecutionerMasterSpinUser;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.executioners.ExecutionerStudentSpinUser;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.royal_guards.RoyalGuardMasterSpinUser;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.royal_guards.RoyalGuardStudentSpinUser;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKBombEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.catchtr.core.RainBladeEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatDeformEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHarmEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHealEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.ScaryMonstersHitboxPart;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersFlyableMinion;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersSwimmableMinion;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersWalkableMinion;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.NailProjectile;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.entity.SandProjectileEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.VoidEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.github.standobyte.jojo.adventure.npc.PowerUserMobEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredPotHookEntity;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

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

    public static final DeferredHolder<EntityType<?>, EntityType<WreckingBallSatellite>> WRECKING_BALL_SATELLITE = ENTITY_TYPES.register("wrecking_ball_satellite", key ->
            EntityType.Builder.<WreckingBallSatellite>of(WreckingBallSatellite::new, MobCategory.MISC)
                    .sized(0.15F, 0.15F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(createIDFor(key)));

    public static final DeferredHolder<EntityType<?>, EntityType<BNRWKBombEntity>> BNRWK_BOMB = ENTITY_TYPES.register("bnrwk_bomb", key ->
            EntityType.Builder.<BNRWKBombEntity>of(BNRWKBombEntity::new, MobCategory.MISC)
//			.noLootTable()
                    .sized(0.4F, 0.4F)
					.updateInterval(1)
                    .build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<CorpseEntity>> CORPSE = ENTITY_TYPES.register("corpse", key ->
			EntityType.Builder.<CorpseEntity>of(CorpseEntity::new, MobCategory.MISC)
					.noSummon()
					.sized(0.6f, 2f)
					.build(createIDFor(key)));

	public static final List<Supplier<? extends EntityType<? extends StructureEntity>>> STRUCTURES = new ArrayList<>();
	public static final DeferredHolder<EntityType<?>, EntityType<DevilPalmEntity>> DEVIL_PALM = structure("devil_palm", DevilPalmEntity::new);

    public static final DeferredHolder<EntityType<?>, EntityType<NailProjectile>> NAIL = ENTITY_TYPES.register("nail", key ->
            EntityType.Builder.<NailProjectile>of(NailProjectile::new, MobCategory.MISC)
//			.noLootTable()
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<SandProjectileEntity>> SAND_PROJECTILE = ENTITY_TYPES.register("sand_projectile", key ->
			EntityType.Builder.<SandProjectileEntity>of(SandProjectileEntity::new, MobCategory.MISC)
					.sized(0.0625F, 0.0625F)
					.clientTrackingRange(16)
					.updateInterval(1)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<WormholeEntity>> WORMHOLE = ENTITY_TYPES.register("wormhole", key ->
			EntityType.Builder.<WormholeEntity>of(WormholeEntity::new, MobCategory.MISC)
					.sized(0.8f, 0.1f)
					.clientTrackingRange(4)
					.updateInterval(1)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<VoidEntity>> VOID = ENTITY_TYPES.register("void", key ->
			EntityType.Builder.<VoidEntity>of(VoidEntity::new, MobCategory.MISC)
					.sized(0.4f, 0.05f)
					.clientTrackingRange(4)
					.updateInterval(1)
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

	public static final DeferredHolder<EntityType<?>, EntityType<WiredHookEntity>> WIRED_HOOK = ENTITY_TYPES.register("wired_hook", key ->
			EntityType.Builder.<WiredHookEntity>of(WiredHookEntity::new, MobCategory.MISC)
					.noSave()
					.noSummon()
					.sized(0.25F, 0.25F)
					.clientTrackingRange(32)
					.updateInterval(1)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<WiredPotHookEntity>> WIRED_POT_HOOK = ENTITY_TYPES.register("wired_pot_hook", key ->
			EntityType.Builder.<WiredPotHookEntity>of(WiredPotHookEntity::new, MobCategory.MISC)
					.noSave()
					.noSummon()
					.sized(0.25F, 0.25F)
					.clientTrackingRange(8)
					.updateInterval(1)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<ScaryMonstersHitboxPart>> SCARY_MONSTERS_HITBOX_PART = ENTITY_TYPES.register("scary_monsters_hitbox_part", key ->
			EntityType.Builder.<ScaryMonstersHitboxPart>of((type, level) -> null, MobCategory.MISC)
					.noSave()
					.noSummon()
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<ScaryMonstersWalkableMinion>> SCARY_MONSTERS_WALKABLE_MINION = ENTITY_TYPES.register("scary_monsters_walkable_minion", key ->
			EntityType.Builder.<ScaryMonstersWalkableMinion>of(ScaryMonstersWalkableMinion::new, MobCategory.MISC)
					.sized(0.5F, 0.75F)
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<ScaryMonstersFlyableMinion>> SCARY_MONSTERS_FLYABLE_MINION = ENTITY_TYPES.register("scary_monsters_flyable_minion", key ->
			EntityType.Builder.<ScaryMonstersFlyableMinion>of(ScaryMonstersFlyableMinion::new, MobCategory.MISC)
					.sized(0.6F, 0.45F)
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<ScaryMonstersSwimmableMinion>> SCARY_MONSTERS_SWIMMABLE_MINION = ENTITY_TYPES.register("scary_monsters_swimmable_minion", key ->
			EntityType.Builder.<ScaryMonstersSwimmableMinion>of(ScaryMonstersSwimmableMinion::new, MobCategory.MISC)
					.sized(0.6F, 0.8F)
					.clientTrackingRange(10)
					.updateInterval(3)
					.build(createIDFor(key)));


	public static final DeferredHolder<EntityType<?>, EntityType<ChocoSpikeNeedleEntity>> CHOCO_SPIKE_NEEDLE = ENTITY_TYPES.register("choco_spike_needle", key ->
			EntityType.Builder.<ChocoSpikeNeedleEntity>of(ChocoSpikeNeedleEntity::new, MobCategory.MISC)
					.noSave()
					.sized(0.2F, 0.2F)
					.clientTrackingRange(8)
					.updateInterval(1)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<RainBladeEntity>> RAIN_KNIFE = ENTITY_TYPES.register("rain_knife", key ->
			EntityType.Builder.<RainBladeEntity>of(RainBladeEntity::new, MobCategory.MISC)
//			.noLootTable()
					.sized(0.25F, 0.25F)
					.clientTrackingRange(24)
					.updateInterval(10)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<SeveredPartEntity>> SEVERED_PART = ENTITY_TYPES.register("severed_part", key ->
			EntityType.Builder.<SeveredPartEntity>of(SeveredPartEntity::new, MobCategory.MISC)
					.sized(0.5F, 0.5F)
					.clientTrackingRange(32)
					.updateInterval(2)
					.build(createIDFor(key)));
	public static final DeferredHolder<EntityType<?>, EntityType<SpinMaster>> SPIN_MASTER = ENTITY_TYPES.register("spin_master", key ->
			EntityType.Builder.<SpinMaster>of(SpinMaster::new, MobCategory.MISC)
					.sized(0.6F, 1.8F)
					.eyeHeight(1.62F)
					.vehicleAttachment(Player.DEFAULT_VEHICLE_ATTACHMENT)
					.clientTrackingRange(32)
					.updateInterval(2)
					.build(createIDFor(key)));

	public static final DeferredHolder<EntityType<?>, EntityType<ExecutionerStudentSpinUser>> EXECUTIONER_STUDENT = ENTITY_TYPES.register("executioner_student", key ->
			EntityType.Builder.<ExecutionerStudentSpinUser>of(ExecutionerStudentSpinUser::new, MobCategory.MISC)
					.sized(0.6F, 1.8F)
					.eyeHeight(1.62F)
					.vehicleAttachment(Player.DEFAULT_VEHICLE_ATTACHMENT)
					.clientTrackingRange(32)
					.updateInterval(2)
					.build(createIDFor(key)));
	public static final DeferredHolder<EntityType<?>, EntityType<ExecutionerMasterSpinUser>> EXECUTIONER_MASTER = ENTITY_TYPES.register("executioner_master", key ->
			EntityType.Builder.<ExecutionerMasterSpinUser>of(ExecutionerMasterSpinUser::new, MobCategory.MISC)
					.sized(0.6F, 1.8F)
					.eyeHeight(1.62F)
					.vehicleAttachment(Player.DEFAULT_VEHICLE_ATTACHMENT)
					.clientTrackingRange(32)
					.updateInterval(2)
					.build(createIDFor(key)));;


	public static final DeferredHolder<EntityType<?>, EntityType<RoyalGuardStudentSpinUser>> ROYAL_GUARD_STUDENT = ENTITY_TYPES.register("royal_guard_student", key ->
			EntityType.Builder.<RoyalGuardStudentSpinUser>of(RoyalGuardStudentSpinUser::new, MobCategory.MISC)
					.sized(0.6F, 1.8F)
					.eyeHeight(1.62F)
					.vehicleAttachment(Player.DEFAULT_VEHICLE_ATTACHMENT)
					.clientTrackingRange(32)
					.updateInterval(2)
					.build(createIDFor(key)));
	public static final DeferredHolder<EntityType<?>, EntityType<RoyalGuardMasterSpinUser>> ROYAL_GUARD_MASTER = ENTITY_TYPES.register("royal_guard_master", key ->
			EntityType.Builder.<RoyalGuardMasterSpinUser>of(RoyalGuardMasterSpinUser::new, MobCategory.MISC)
					.sized(0.6F, 1.8F)
					.eyeHeight(1.62F)
					.vehicleAttachment(Player.DEFAULT_VEHICLE_ATTACHMENT)
					.clientTrackingRange(32)
					.updateInterval(2)
					.build(createIDFor(key)));;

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
		event.put(EXECUTIONER_STUDENT.get(), PowerUserMobEntity.createAttributes().build());
		event.put(EXECUTIONER_MASTER.get(), PowerUserMobEntity.createAttributes().build());
		event.put(ROYAL_GUARD_STUDENT.get(), PowerUserMobEntity.createAttributes().build());
		event.put(ROYAL_GUARD_MASTER.get(), PowerUserMobEntity.createAttributes().build());
		event.put(ILLUSION.get(), IllusionEntity.createLivingAttributes().build());
		event.put(SEVERED_PART.get(), SeveredPartEntity.createAttributes().build());

		event.put(SCARY_MONSTERS_WALKABLE_MINION.get(), ScaryMonstersMinion.createMinionAttributes().build());
		event.put(SCARY_MONSTERS_FLYABLE_MINION.get(), ScaryMonstersFlyableMinion.createAttributes().build());
		event.put(SCARY_MONSTERS_SWIMMABLE_MINION.get(), ScaryMonstersSwimmableMinion.createAttributes().build());
	}

	private static <T extends StructureEntity> DeferredHolder<EntityType<?>, EntityType<T>> structure(String name, EntityType.EntityFactory<T> factory) {
		DeferredHolder<EntityType<?>, EntityType<T>> type = ENTITY_TYPES.register(name, key -> EntityType.Builder.of(factory, MobCategory.MISC)
				.fireImmune()
				.clientTrackingRange(16)
				.updateInterval(20)
				.build(createIDFor(key)));
		STRUCTURES.add(type);
		return type;
	}

	public static String createIDFor(ResourceLocation key) {
		return key.toString();
	}
}
