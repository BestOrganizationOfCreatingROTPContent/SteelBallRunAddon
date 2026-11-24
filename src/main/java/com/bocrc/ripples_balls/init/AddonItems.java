package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.item.*;
import com.bocrc.ripples_balls.item.component.AchievementIconComponent;
import com.bocrc.ripples_balls.item.component.DetonativeItemComponent;
import com.bocrc.ripples_balls.item.component.DetonatorItemComponent;
import com.bocrc.ripples_balls.item.guns.RevolverGunItem;
import com.bocrc.ripples_balls.item.guns.ShotgunItem;
import com.bocrc.ripples_balls.item.guns.WinchesterRifleItem;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseInventory;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlate;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlateDyeRecipe;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlateRecipe;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlateItem;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.WreckingBallItem;
import com.bocrc.ripples_balls.jojoimpl.stands.catchtr.core.RainBladeItem;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.CreamStarterItem;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.MeatMaskItem;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.mechanics.clothes.ClothesItem;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesDataComponent;
import com.github.standobyte.jojo.mechanics.standdisc.StandDiscItem;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.BooleanAttribute;
import net.neoforged.neoforge.common.PercentageAttribute;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public final class AddonItems {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RipplesAddon.MOD_ID);
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RipplesAddon.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, RipplesAddon.MOD_ID);

	public static final DeferredItem<Item> CREAM_STARTER = ITEMS.registerItem("cream_starter", CreamStarterItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> MEAT_MASK = ITEMS.registerItem("meat_mask", MeatMaskItem::new, new Item.Properties().stacksTo(1));

	public static final DeferredItem<Item> STEEL_BALL = ITEMS.register("steel_ball", () -> new SteelBallItem(new SteelBallItem.Properties()
            .component(AddonItemComponents.SPIN_CHARGE, new ItemSpinCharge(UUID.fromString("00000000-0000-0000-0000-000000000000"), 10, 0, false, false, 100))
            .component(DataComponents.DYED_COLOR, new DyedItemColor(0xFFFFFF, true))
            .stacksTo(1)));


    public static final DeferredItem<Item> WRECKING_BALL = ITEMS.register("wrecking_ball", () -> new WreckingBallItem(new WreckingBallItem.Properties()
            .component(AddonItemComponents.SPIN_CHARGE, new ItemSpinCharge(UUID.fromString("00000000-0000-0000-0000-000000000000"), 10, 0, false, false, 100))
            .component(DataComponents.DYED_COLOR, new DyedItemColor(0xFFFFFF, true))
            .stacksTo(1)));

    public static final DeferredItem<BlockItem> CHOCO_SPIKE = ITEMS.registerSimpleBlockItem(AddonBlocks.CHOCO_SPIKE);

    public static final DeferredItem<Item> RINGO_CLOCK = ITEMS.registerItem("ringo_clock", RingosWatchItem::new, new RingosWatchItem.Properties()
            .stacksTo(1));

    public static final DeferredItem<Item> ACHIEVEMENT_ICON = ITEMS.registerSimpleItem("achievement_icon", new Item.Properties().stacksTo(1));

    public static final DeferredItem<Item> RAIN_BLADE = ITEMS.registerItem("rain_knife", RainBladeItem::new,new RainBladeItem.Properties().attributes(RainBladeItem.createAttributes(4,-2.4F)));

    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, RipplesAddon.MOD_ID);

    // <====== Attributes ======>
    public static final Holder<Attribute> BASE_ABILITY_COOLDOWN = ATTRIBUTES.register("generic.base_ability_cooldown",
            () -> new PercentageAttribute("attributes." + RipplesAddon.MOD_ID + ".generic.base_ability_cooldown", 1, 0, 1024).setSyncable(true).setSentiment(Attribute.Sentiment.NEGATIVE));
    public static final Holder<Attribute> BASE_ITEM_COOLDOWN = ATTRIBUTES.register("generic.base_item_cooldown",
            () -> new PercentageAttribute("attributes." + RipplesAddon.MOD_ID + ".generic.base_item_cooldown", 1, 0, 1024).setSyncable(true).setSentiment(Attribute.Sentiment.NEGATIVE));
    public static final Holder<Attribute> BASE_NEGATIVE_EFFECTS_DURATION = ATTRIBUTES.register("generic.base_negative_effect_duration",
            () -> new PercentageAttribute("attributes." + RipplesAddon.MOD_ID + ".generic.base_negative_effect_duration", 1, 0, 1024).setSentiment(Attribute.Sentiment.NEGATIVE));
    public static final Holder<Attribute> BASE_POWER_ENERGY_COST = ATTRIBUTES.register("generic.base_power_energy_cost",
            () -> new PercentageAttribute("attributes." + RipplesAddon.MOD_ID + ".generic.base_power_energy_cost", 1, 0, 1024).setSentiment(Attribute.Sentiment.NEGATIVE));
    public static final Holder<Attribute> BASE_STAND_STAMINA_COST = ATTRIBUTES.register("generic.base_stand_stamina_cost",
            () -> new PercentageAttribute("attributes." + RipplesAddon.MOD_ID + ".generic.base_stand_stamina_cost", 1, 0, 1024).setSentiment(Attribute.Sentiment.NEGATIVE));
    public static final Holder<Attribute> SUPERSTITION = ATTRIBUTES.register("generic.superstition",
            () -> new BooleanAttribute("attributes." + RipplesAddon.MOD_ID + ".generic.superstition", false));

    public static final ResourceLocation BASE_ATTACK_SPEED_ID = RipplesAddon.resLoc("base_attack_speed");
    public static final ResourceLocation BURNING_TIME_ID = RipplesAddon.resLoc("burning_time");
    public static final ResourceLocation EXPLOSION_KNOCKBACK_RESISTANCE_ID = RipplesAddon.resLoc("explosion_knockback_resistance");
    public static final ResourceLocation LUCK_ID = RipplesAddon.resLoc("luck");
    public static final ResourceLocation BLOCK_REACH_ID = RipplesAddon.resLoc("block_interaction_range");
    public static final ResourceLocation ENTITY_REACH_ID = RipplesAddon.resLoc("entity_interaction_range");
    public static final ResourceLocation ARMOR_ID = RipplesAddon.resLoc("armor");
    public static final ResourceLocation ARMOR_TOUGHNESS_ID = RipplesAddon.resLoc("armor_toughness");
    public static final ResourceLocation KNOCKBACK_RESISTANCE_ID = RipplesAddon.resLoc("knockback_resistance");
    public static final ResourceLocation FALL_DAMAGE_MULTIPLIER_ID = RipplesAddon.resLoc("fall_damage_multiplier");
    public static final ResourceLocation SAFE_FALL_DISTANCE_ID = RipplesAddon.resLoc("safe_fall_distance");

    public static final ResourceLocation STAND_STRENGTH_ID = RipplesAddon.resLoc("stand_strength");
    public static final ResourceLocation STAND_SPEED_ID = RipplesAddon.resLoc("stand_speed");
    public static final ResourceLocation STAND_EFFECTIVE_RANGE_ID = RipplesAddon.resLoc("stand_effective_range");
    public static final ResourceLocation STAND_MAX_RANGE_ID = RipplesAddon.resLoc("stand_max_range");
    public static final ResourceLocation STAND_DURABILITY_ID = RipplesAddon.resLoc("stand_durability");
    public static final ResourceLocation STAND_PRECISION_ID = RipplesAddon.resLoc("stand_precision");
    public static final ResourceLocation SUN_BURN_DAMAGE_ID = RipplesAddon.resLoc("sun_burn_damage");

    public static final ResourceLocation BASE_ABILITY_COOLDOWN_ID = RipplesAddon.resLoc("base_ability_cooldown");
    public static final ResourceLocation BASE_ITEM_COOLDOWN_ID = RipplesAddon.resLoc("base_item_cooldown");
    public static final ResourceLocation BASE_NEGATIVE_EFFECTS_DURATION_ID = RipplesAddon.resLoc("base_negative_effect_duration");
    public static final ResourceLocation BASE_POWER_ENERGY_COST_ID = RipplesAddon.resLoc("base_power_energy_cost"); // needs to be checked with each power type
    public static final ResourceLocation BASE_STAND_STAMINA_COST_ID = RipplesAddon.resLoc("base_stand_stamina_cost");
    public static final ResourceLocation SUPERSTITION_ID = RipplesAddon.resLoc("superstition"); // todo corpse finder events

    @SubscribeEvent
    public static void addAttributes(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> entity : event.getTypes()) {
            event.add(entity, BASE_ABILITY_COOLDOWN);
            event.add(entity, BASE_NEGATIVE_EFFECTS_DURATION);
            event.add(entity, BASE_POWER_ENERGY_COST);
            event.add(entity, BASE_STAND_STAMINA_COST);

            if (entity.equals(EntityType.PLAYER)) {
                event.add(entity, BASE_ITEM_COOLDOWN);
                event.add(entity, SUPERSTITION);
            }
        }
    }


    // <====== Items ======>
    public static final DeferredItem<Item> RINGOS_WATCH = ITEMS.registerItem("ringos_watch", RingosWatchItem::new, new RingosWatchItem.Properties()
            .stacksTo(1));

    public static final DeferredItem<Item> EXPLOSIVE = ITEMS.registerItem("explosive",
            ThrowableExplosiveItem::new, new Item.Properties()
                    .stacksTo(16));
    public static final DeferredItem<Item> KAMIKAZE_BELT = ITEMS.register("kamikaze_belt",
            () -> new KamikazeBeltItem(new Item.Properties()
                    .component(AddonItemComponents.DETONATIVE, new DetonativeItemComponent(Optional.empty(), 3f))
                    .stacksTo(1)));
    public static final DeferredItem<Item> DETONATOR = ITEMS.register("detonator",
            () -> new DetonatorItem(new Item.Properties()
                    .component(AddonItemComponents.DETONATOR, new DetonatorItemComponent(DetonatorItem.DEFAULT_DELAY, -1))
                    .stacksTo(1)));

    public static final DeferredItem<Item> CIGARETTE = ITEMS.registerItem("cigarette",
            CigaretteItem::new, new Item.Properties()
                    .stacksTo(8));
    public static final DeferredItem<Item> CIGARETTE_PACK = ITEMS.register("cigarette_pack",
            () -> new CigarettePackItem(new Item.Properties()
                    .component(AddonItemComponents.CIGARETTE_COUNT, 0)
                    .stacksTo(1)));

    public static final DeferredItem<Item> REVOLVER = ITEMS.register("revolver",
            () -> new RevolverGunItem(new Item.Properties()
                    .component(ModItemDataComponents.GUN_AMMO, RevolverGunItem.MAX_AMMO)
                    .stacksTo(1)));

    public static final DeferredItem<Item> SHOTGUN = ITEMS.register("shotgun",
            () -> new ShotgunItem(new Item.Properties()
                    .component(ModItemDataComponents.GUN_AMMO, ShotgunItem.MAX_AMMO)
                    .stacksTo(1)));

    public static final DeferredItem<Item> WINCHESTER_RIFLE = ITEMS.register("winchester_rifle",
            () -> new WinchesterRifleItem(new Item.Properties()
                    .component(ModItemDataComponents.GUN_AMMO, WinchesterRifleItem.MAX_AMMO)
                    .stacksTo(1)));

    public static final DeferredItem<Item> NUMBER_PLATE = ITEMS.register("number_plate",
            () -> new NumberPlateItem(new Item.Properties()
                    .component(AddonItemComponents.NUMBER_PLATE, NumberPlate.DEFAULT)
                    .stacksTo(1)));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<NumberPlateRecipe>> NUMBER_PLATE_RECIPE = RECIPE_SERIALIZERS.register("number_plate",
            NumberPlateRecipe.Serializer::new);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<NumberPlateDyeRecipe>> NUMBER_PLATE_DYE = RECIPE_SERIALIZERS.register("number_plate_dye",
            () -> new SimpleCraftingRecipeSerializer<>(NumberPlateDyeRecipe::new));

    public static final DeferredItem<Item> KUMA_CHAN = ITEMS.register("kuma_chan",
            () -> new Item(new Item.Properties().stacksTo(1)) {
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
                    tooltipComponents.add(Component.translatable(String.format("tooltip.%s.kuma_chan", RipplesAddon.MOD_ID)).withStyle(ChatFormatting.GRAY));
                }
            });


    // <====== Saint's corpse ======>
    public static final DeferredItem<CorpsePartItem> SAINTS_EYE = ITEMS.registerItem("saints_eye",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.EYES), new Item.Properties()
                    .stacksTo(2)
                    .rarity(Rarity.UNCOMMON)
                    .attributes(ItemAttributeModifiers.builder()
                            .add(ModEntityAttributes.STAND_PRECISION, new AttributeModifier(STAND_PRECISION_ID, 0.7, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.HEAD)
                            .add(Attributes.LUCK, new AttributeModifier(LUCK_ID, Math.PI, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD)
                            .add(SUPERSTITION, new AttributeModifier(SUPERSTITION_ID, 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD)
                            .build())
    );

    public static final DeferredItem<CorpsePartItem> SAINTS_SKULL = ITEMS.registerItem("saints_skull",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.SKULL), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
                    .attributes(ItemAttributeModifiers.builder()
                            .add(BASE_POWER_ENERGY_COST, new AttributeModifier(BASE_POWER_ENERGY_COST_ID, -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.HEAD)
                            .add(BASE_STAND_STAMINA_COST, new AttributeModifier(BASE_STAND_STAMINA_COST_ID, -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.HEAD)
                            .build()));

    public static final DeferredItem<CorpsePartItem> SAINTS_BODY = ITEMS.registerItem("saints_body",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.BODY), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
                    .attributes(ItemAttributeModifiers.builder()
                            .add(ModEntityAttributes.STAND_DURABILITY, new AttributeModifier(STAND_DURABILITY_ID, 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.CHEST)
                            .add(Attributes.ARMOR, new AttributeModifier(ARMOR_ID, 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.CHEST)
                            .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(ARMOR_TOUGHNESS_ID, 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.CHEST)
                            .build()));

    public static final DeferredItem<CorpsePartItem> SAINTS_SPINE = ITEMS.registerItem("saints_spine",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.SPINE), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
                    .attributes(ItemAttributeModifiers.builder()
                            .add(ModEntityAttributes.SUN_BURN_DAMAGE, new AttributeModifier(SUN_BURN_DAMAGE_ID, -0.6, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.CHEST)
                            .add(Attributes.BURNING_TIME, new AttributeModifier(BURNING_TIME_ID, -0.6, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.CHEST)
                            .add(BASE_NEGATIVE_EFFECTS_DURATION, new AttributeModifier(BASE_NEGATIVE_EFFECTS_DURATION_ID, -0.45, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.CHEST)
                            .build()));

    public static final DeferredItem<CorpsePartItem> SAINTS_HEART = ITEMS.registerItem("saints_heart",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.HEART), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
                    .attributes(ItemAttributeModifiers.builder()
                            .add(BASE_ITEM_COOLDOWN, new AttributeModifier(BASE_ITEM_COOLDOWN_ID, -0.6, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.CHEST)
                            .add(BASE_ABILITY_COOLDOWN, new AttributeModifier(BASE_ABILITY_COOLDOWN_ID, -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.CHEST)
                            .build()));

    public static final DeferredItem<CorpsePartItem> SAINTS_RIGHT_ARM = ITEMS.registerItem("saints_right_arm",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.RIGHT_ARM), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
                    .attributes(ItemAttributeModifiers.builder()
                            .add(ModEntityAttributes.STAND_SPEED, new AttributeModifier(STAND_SPEED_ID, 0.6, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND)
                            .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                            .add(Attributes.MINING_EFFICIENCY, new AttributeModifier(BASE_ATTACK_SPEED_ID, 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                            .build()));

    public static final DeferredItem<CorpsePartItem> SAINTS_LEFT_ARM = ITEMS.registerItem("saints_left_arm",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.LEFT_ARM), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
                    .attributes(ItemAttributeModifiers.builder()
                            .add(ModEntityAttributes.STAND_MAX_RANGE, new AttributeModifier(STAND_MAX_RANGE_ID, 0.8, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.OFFHAND)
                            .add(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(BLOCK_REACH_ID, 3, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.OFFHAND)
                            .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(ENTITY_REACH_ID, 3, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.OFFHAND)
                            .build()));

    public static final DeferredItem<CorpsePartItem> SAINTS_RIGHT_LEG = ITEMS.registerItem("saints_right_leg",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.RIGHT_LEG), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
                    .attributes(ItemAttributeModifiers.builder()
                            .add(ModEntityAttributes.STAND_STRENGTH, new AttributeModifier(STAND_STRENGTH_ID, 0.6, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.LEGS)
                            .add(Attributes.SAFE_FALL_DISTANCE, new AttributeModifier(SAFE_FALL_DISTANCE_ID, 8, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.LEGS)
                            .add(Attributes.FALL_DAMAGE_MULTIPLIER, new AttributeModifier(FALL_DAMAGE_MULTIPLIER_ID, -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.LEGS)
                            .build()));

    public static final DeferredItem<CorpsePartItem> SAINTS_LEFT_LEG = ITEMS.registerItem("saints_left_leg",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.LEFT_LEG), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
                    .attributes(ItemAttributeModifiers.builder()
                            .add(ModEntityAttributes.STAND_EFFECTIVE_RANGE, new AttributeModifier(STAND_EFFECTIVE_RANGE_ID, 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.LEGS)
                            .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(KNOCKBACK_RESISTANCE_ID, 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.LEGS)
                            .add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, new AttributeModifier(EXPLOSION_KNOCKBACK_RESISTANCE_ID, 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.LEGS)
                            .build()));


    public static final DeferredItem<Item> SAINTS_BONE = ITEMS.registerItem("saints_bone",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.ANY), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.EPIC));

    public static final DeferredHolder<CreativeModeTab, AddonItemsCreativeTab> ADDON_TAB = CREATIVE_MODE_TABS.register(RipplesAddon.MOD_ID + "_main", () -> (AddonItemsCreativeTab) CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + RipplesAddon.MOD_ID + "_main"))
            .icon(() -> Util.make(ACHIEVEMENT_ICON.toStack(), icon -> icon.set(AddonItemComponents.ACHIEVEMENT_ICON.get(), AchievementIconComponent.texture(RipplesAddon.resLoc("gui/addon_icon")))))
            .displayItems((CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) -> {
                output.accept(SAINTS_EYE);
                output.accept(SAINTS_SKULL);
                output.accept(SAINTS_BODY);
                output.accept(SAINTS_SPINE);
                output.accept(SAINTS_HEART);
                output.accept(SAINTS_RIGHT_ARM);
                output.accept(SAINTS_LEFT_ARM);
                output.accept(SAINTS_RIGHT_LEG);
                output.accept(SAINTS_LEFT_LEG);
                output.accept(STEEL_BALL.get().getDefaultInstance());
//                output.accept(WRECKING_BALL.get().getDefaultInstance());
//                output.accept(RINGOS_WATCH);
                output.accept(EXPLOSIVE);
                output.accept(KAMIKAZE_BELT);
                output.accept(DETONATOR);
                output.accept(CHOCO_SPIKE);
                output.accept(CIGARETTE);
                output.accept(CIGARETTE_PACK);
                output.accept(Util.make(CIGARETTE_PACK.toStack(), pack -> pack.set(AddonItemComponents.CIGARETTE_COUNT.get(), 16)));
                output.accept(KUMA_CHAN);
                output.accept(REVOLVER);
                output.accept(SHOTGUN);
                output.accept(WINCHESTER_RIFLE);
                parameters.holders().lookupOrThrow(Registries.ENCHANTMENT).listElements()
                        .filter(enchantment -> enchantment.key().location().getNamespace().equals(RipplesAddon.MOD_ID))
                        .forEach(enchantment -> output.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, 1))));
            })
            .withTabFactory(AddonItemsCreativeTab::new).build());

    public static boolean isSBRAddonDisc(ItemStack stack) {
        return stack.getItem() instanceof StandDiscItem disc && RipplesAddon.MOD_ID.equals(disc.getCreatorModId(stack));
    }

    public static boolean isHumanSBRClothes(ItemStack stack) {
        if (!(stack.getItem() instanceof ClothesItem clothesItem)) return false;
        ClothesDataComponent data = clothesItem.getPiece(stack);
        if (data == null) return false;
        return !isHorseClothes(stack) && data.getClothesSet().unwrapKey()
                .map(key -> key.location().getNamespace().equals(RipplesAddon.MOD_ID))
                .orElse(false);
    }

    public static boolean isHorseClothes(ItemStack stack) {
        if (!(stack.getItem() instanceof ClothesItem clothesItem)) return false;
        ClothesDataComponent data = clothesItem.getPiece(stack);
        if (data == null) return false;
        var clothesSet = data.getClothesSet();
        return clothesSet.is(AddonTags.Clothes.HORSE) || clothesSet.is(AddonTags.Clothes.MULE) || clothesSet.is(AddonTags.Clothes.CAMEL) || clothesSet.is(AddonTags.Clothes.PIG);
    }
}