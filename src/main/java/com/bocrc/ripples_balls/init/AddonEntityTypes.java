package com.bocrc.ripples_balls.init;

<<<<<<< HEAD
=======
import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.entity.projectile.MeatDeformEntity;
>>>>>>> d27674d (Added Meat Deform)
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.TwentyCenturyBoyEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.entity.projectile.MeatHarmEntity;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.entity.projectile.MeatHealEntity;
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

<<<<<<< HEAD
=======
	public static final DeferredHolder<EntityType<?>, EntityType<MeatDeformEntity>> MEAT_DEFORM = ENTITY_TYPES.register("meat_deform", key ->
			EntityType.Builder.<MeatDeformEntity>of(MeatDeformEntity::new, MobCategory.MISC)
//			.noLootTable()
					.sized(0.125F, 0.125F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build(createIDFor(key)));


>>>>>>> d27674d (Added Meat Deform)
    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(TWENTY_CENTURY_BOY.get(), TwentyCenturyBoyEntity.createAttributes().build());
    }

    public static final DeferredHolder<EntityType<?>, EntityType<StandEntity>> TWENTY_CENTURY_BOY = ENTITY_TYPES.register("twenty_century_boy_stand", key ->
            EntityType.Builder.of(StandEntity::new, MobCategory.MISC)
                    .noSave()
                    .noSummon()
                    .sized(0.6F, 1.8F)
                    .eyeHeight(1.62F)
                    .vehicleAttachment(Player.DEFAULT_VEHICLE_ATTACHMENT)
                    .clientTrackingRange(32)
                    .updateInterval(2)
                    .build(createIDFor(key)));

	public static String createIDFor(ResourceLocation key) {
		return key.toString();
	}
}
