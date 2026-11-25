package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.item.component.AchievementIconComponent;
import com.bocrc.ripples_balls.item.component.DetonativeItemComponent;
import com.bocrc.ripples_balls.item.component.DetonatorItemComponent;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlate;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKItemBombComponent;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.CreamStarterData;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.MeatMaskComponent;
import com.mojang.serialization.Codec;
import com.github.standobyte.jojo.customobjects.EntityWithStandSkin;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.UUID;
import java.util.function.Supplier;

public class AddonItemComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENT_TYPES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, RipplesAddon.MOD_ID);

    public static final Supplier<DataComponentType<CreamStarterData>> CREAM_STARTER = DATA_COMPONENT_TYPES.register("cream_starter",
            ()-> DataComponentType.<CreamStarterData>builder()
                    .persistent(CreamStarterData.CODEC)
                    .networkSynchronized(CreamStarterData.STREAM_CODEC)
                    .cacheEncoding()
                    .build()
    );

    public static final Supplier<DataComponentType<AchievementIconComponent>> ACHIEVEMENT_ICON = DATA_COMPONENT_TYPES.register("achievement_icon",
            () -> DataComponentType.<AchievementIconComponent>builder()
                    .persistent(AchievementIconComponent.CODEC)
                    .networkSynchronized(AchievementIconComponent.STREAM_CODEC)
                    .cacheEncoding()
                    .build()
    );

    public static final Supplier<DataComponentType<MeatMaskComponent>> MEAT_MASK = DATA_COMPONENT_TYPES.register("meat_mask",
            () -> DataComponentType.<MeatMaskComponent>builder()
                    .persistent(MeatMaskComponent.CODEC)
                    .networkSynchronized(MeatMaskComponent.STREAM_CODEC)
                    .cacheEncoding()
                    .build()
    );

    public static final Supplier<DataComponentType<EntityWithStandSkin.StandSkinPath>> DINO_ITEM = DATA_COMPONENT_TYPES.registerComponentType("dino_item",
            builder -> builder
                    .persistent(EntityWithStandSkin.StandSkinPath.CODEC)
                    .networkSynchronized(EntityWithStandSkin.StandSkinPath.STREAM_CODEC));

    public static final Supplier<DataComponentType<NumberPlate>> NUMBER_PLATE = DATA_COMPONENT_TYPES.registerComponentType("number_plate",
            builder -> builder
                    .persistent(NumberPlate.CODEC)
                    .networkSynchronized(NumberPlate.STREAM_CODEC));

    public static final Supplier<DataComponentType<ItemSpinCharge>> SPIN_CHARGE = DATA_COMPONENT_TYPES.register("item_spin_charge",
            () -> DataComponentType.<ItemSpinCharge>builder()
                    .persistent(ItemSpinCharge.CODEC)
                    .networkSynchronized(ItemSpinCharge.STREAM_CODEC)
                    .cacheEncoding()
                    .build());


    public static final Supplier<DataComponentType<BNRWKItemBombComponent>> BNRWK_BOMBS = DATA_COMPONENT_TYPES.registerComponentType("item_bnrwk_bombs",
            builder -> builder
                    .persistent(BNRWKItemBombComponent.CODEC)
                    .networkSynchronized(BNRWKItemBombComponent.STREAM_CODEC)
                    .cacheEncoding());

    public static final Supplier<DataComponentType<Integer>> CIGARETTE_BURN = DATA_COMPONENT_TYPES.registerComponentType("cigarette_burn",
            builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final Supplier<DataComponentType<Integer>> CIGARETTE_COUNT = DATA_COMPONENT_TYPES.registerComponentType("cigarette_count",
            builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final Supplier<DataComponentType<Long>> GUN_AIM_END_TICK = DATA_COMPONENT_TYPES.registerComponentType("gun_aim_end_tick",
            builder -> builder
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG));

    public static final Supplier<DataComponentType<Long>> GUN_LAST_SHOT_TICK = DATA_COMPONENT_TYPES.registerComponentType("gun_last_shot_tick",
            builder -> builder
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG));

    public static final Supplier<DataComponentType<Long>> GUN_RELOAD_START_TICK = DATA_COMPONENT_TYPES.registerComponentType("gun_reload_start_tick",
            builder -> builder
                    .persistent(Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG));

    public static final Supplier<DataComponentType<Integer>> GUN_RELOAD_TICKS =DATA_COMPONENT_TYPES.registerComponentType("gun_reload_ticks",
            builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final Supplier<DataComponentType<DetonatorItemComponent>> DETONATOR = DATA_COMPONENT_TYPES.registerComponentType("item_detonator",
            builder -> builder
                    .persistent(DetonatorItemComponent.CODEC)
                    .networkSynchronized(DetonatorItemComponent.STREAM_CODEC));

    public static final Supplier<DataComponentType<DetonativeItemComponent>> DETONATIVE = DATA_COMPONENT_TYPES.registerComponentType("item_detonative",
            builder -> builder
                    .persistent(DetonativeItemComponent.CODEC)
                    .networkSynchronized(DetonativeItemComponent.STREAM_CODEC)
                    .cacheEncoding());

    public static final Supplier<DataComponentType<UUID>> COVERED_IN_BLOOD = DATA_COMPONENT_TYPES.registerComponentType("covered_in_blood",
            builder -> builder
                    .persistent(UUIDUtil.CODEC)
                    .networkSynchronized(UUIDUtil.STREAM_CODEC));
}
