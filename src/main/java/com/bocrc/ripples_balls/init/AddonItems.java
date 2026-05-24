package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.item.CorpsePartItem;
import com.bocrc.ripples_balls.item.SteelBallItem;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseInventory;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.CreamStarterItem;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.MeatMaskItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public final class AddonItems {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RipplesAddon.MOD_ID);
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RipplesAddon.MOD_ID);

	public static final DeferredItem<Item> CREAM_STARTER = ITEMS.registerItem("cream_starter", CreamStarterItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> MEAT_MASK = ITEMS.registerItem("meat_mask", MeatMaskItem::new, new Item.Properties().stacksTo(1));

	public static final DeferredItem<Item> STEEL_BALL = ITEMS.registerItem("steel_ball", SteelBallItem::new, new SteelBallItem.Properties()
            .stacksTo(1));


    public static final DeferredItem<CorpsePartItem> SAINTS_EYE = ITEMS.registerItem("saints_eye",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.EYES), new Item.Properties()
                    .stacksTo(2)
                    .rarity(Rarity.UNCOMMON)
    );

    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, RipplesAddon.MOD_ID);

    public static final ResourceLocation BASE_ATTACK_SPEED_ID = RipplesAddon.resLoc("base_attack_speed");
    public static final ResourceLocation BASE_COOLDOWN_REDUCER_ID = RipplesAddon.resLoc("base_cooldown_reducer");

    public static final DeferredItem<CorpsePartItem> SAINTS_SKULL = ITEMS.registerItem("saints_skull",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.SKULL), new Item.Properties()
            .stacksTo(1)
            .rarity(Rarity.UNCOMMON));

    public static final DeferredItem<CorpsePartItem> SAINTS_BODY = ITEMS.registerItem("saints_body",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.BODY), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));

    public static final DeferredItem<CorpsePartItem> SAINTS_SPINE = ITEMS.registerItem("saints_spine",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.SPINE), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));

    public static final DeferredItem<CorpsePartItem> SAINTS_HEART = ITEMS.registerItem("saints_heart",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.HEART), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));

    public static final DeferredItem<CorpsePartItem> SAINTS_RIGHT_ARM = ITEMS.registerItem("saints_right_arm",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.RIGHT_ARM), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
                    .attributes(ItemAttributeModifiers.builder()
                            .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, Math.PI / 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                            .add(Attributes.MINING_EFFICIENCY, new AttributeModifier(BASE_ATTACK_SPEED_ID, Math.PI / 2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()));

    public static final DeferredItem<CorpsePartItem> SAINTS_LEFT_ARM = ITEMS.registerItem("saints_left_arm",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.LEFT_ARM), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));

    public static final DeferredItem<CorpsePartItem> SAINTS_RIGHT_LEG = ITEMS.registerItem("saints_right_leg",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.RIGHT_LEG), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));

    public static final DeferredItem<CorpsePartItem> SAINTS_LEFT_LEG = ITEMS.registerItem("saints_left_leg",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.LEFT_LEG), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));


    public static final DeferredItem<Item> SAINTS_BONE = ITEMS.registerItem("saints_bone",
            p -> new CorpsePartItem(p, CorpseInventory.CorpseParts.ANY), new Item.Properties()
            .stacksTo(1)
            .rarity(Rarity.EPIC));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ADDON_TAB = CREATIVE_MODE_TABS.register(RipplesAddon.MOD_ID + "_main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + RipplesAddon.MOD_ID + "_main"))
            .icon(() -> SAINTS_BONE.value().getDefaultInstance())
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

                output.accept(SteelBallItem.withSpinCharge(0));
            }).build());
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void addToModCreativeTabLast(BuildCreativeModeTabContentsEvent event) {}
}