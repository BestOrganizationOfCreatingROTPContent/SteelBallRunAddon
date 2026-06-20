package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.entity.CorpseEntity;
import com.bocrc.ripples_balls.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatDeformEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHarmEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHealEntity;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.BlockBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatDeformEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHarmEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHealEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailProjectile;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.TwentyCenturyBoyEntity;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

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

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(TWENTY_CENTURY_BOY.get(), TwentyCenturyBoyEntity.createAttributes().build());
        event.put(ACTED_STAND.get(), StandEntity.createAttributes().build());
    }

    public static final DeferredHolder<EntityType<?>, EntityType<TwentyCenturyBoyEntity>> TWENTY_CENTURY_BOY = ENTITY_TYPES.register("twenty_century_boy_stand", key ->
            EntityType.Builder.of(TwentyCenturyBoyEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .sized(0.6F, 1.8F)
                    .eyeHeight(1.62F)
                    .vehicleAttachment(Player.DEFAULT_VEHICLE_ATTACHMENT)
                    .clientTrackingRange(32)
                    .updateInterval(2)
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

    public static final DeferredHolder<EntityType<?>, EntityType<BlockBallProjectile>> BLOCK_BALL = ENTITY_TYPES.register("block_ball", key ->
            EntityType.Builder.<BlockBallProjectile>of(BlockBallProjectile::new, MobCategory.MISC)
//			.noLootTable()
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(createIDFor(key)));

	public static String createIDFor(ResourceLocation key) {
		return key.toString();
	}
}
