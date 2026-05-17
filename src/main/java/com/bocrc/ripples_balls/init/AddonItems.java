package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.item.CorpsePartItem;
import com.bocrc.ripples_balls.item.SteelBallItem;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseHolder;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.CreamStarterItem;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.MeatMaskItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.github.standobyte.jojo.init.ModItems.MAIN_TAB;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public final class AddonItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RipplesAddon.MOD_ID);

	public static final DeferredItem<Item> CREAM_STARTER = ITEMS.registerItem("cream_starter", CreamStarterItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> MEAT_MASK = ITEMS.registerItem("meat_mask", MeatMaskItem::new, new Item.Properties().stacksTo(1));

	public static final DeferredItem<Item> STEEL_BALL = ITEMS.registerItem("steel_ball", SteelBallItem::new, new SteelBallItem.Properties()
            .stacksTo(1));

    public static final DeferredItem<CorpsePartItem> SAINTS_EYE = ITEMS.registerItem("saints_eye",
            p -> new CorpsePartItem(p, CorpseHolder.CorpseParts.EYES), new Item.Properties()
                    .stacksTo(2)
                    .rarity(Rarity.UNCOMMON));
    public static final DeferredItem<CorpsePartItem> SAINTS_SKULL = ITEMS.registerItem("saints_skull",
            p -> new CorpsePartItem(p, CorpseHolder.CorpseParts.SKULL), new Item.Properties()
            .stacksTo(1)
            .rarity(Rarity.UNCOMMON));
    public static final DeferredItem<CorpsePartItem> SAINTS_BODY = ITEMS.registerItem("saints_body",
            p -> new CorpsePartItem(p, CorpseHolder.CorpseParts.BODY), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));
    public static final DeferredItem<CorpsePartItem> SAINTS_SPINE = ITEMS.registerItem("saints_spine",
            p -> new CorpsePartItem(p, CorpseHolder.CorpseParts.SPINE), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));
    public static final DeferredItem<CorpsePartItem> SAINTS_HEART = ITEMS.registerItem("saints_heart",
            p -> new CorpsePartItem(p, CorpseHolder.CorpseParts.HEART), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));
    public static final DeferredItem<CorpsePartItem> SAINTS_RIGHT_ARM = ITEMS.registerItem("saints_right_arm",
            p -> new CorpsePartItem(p, CorpseHolder.CorpseParts.RIGHT_ARM), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));
    public static final DeferredItem<CorpsePartItem> SAINTS_LEFT_ARM = ITEMS.registerItem("saints_left_arm",
            p -> new CorpsePartItem(p, CorpseHolder.CorpseParts.LEFT_ARM), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));
    public static final DeferredItem<CorpsePartItem> SAINTS_RIGHT_LEG = ITEMS.registerItem("saints_right_leg",
            p -> new CorpsePartItem(p, CorpseHolder.CorpseParts.RIGHT_LEG), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));
    public static final DeferredItem<CorpsePartItem> SAINTS_LEFT_LEG = ITEMS.registerItem("saints_left_leg",
            p -> new CorpsePartItem(p, CorpseHolder.CorpseParts.LEFT_LEG), new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON));


    @SubscribeEvent
    public static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == MAIN_TAB.getKey()) {
            event.accept(SteelBallItem.withSpinCharge(0));

            event.accept(SAINTS_EYE);
            event.accept(SAINTS_SKULL);
            event.accept(SAINTS_BODY);
            event.accept(SAINTS_SPINE);
            event.accept(SAINTS_HEART);
            event.accept(SAINTS_RIGHT_ARM);
            event.accept(SAINTS_LEFT_ARM);
            event.accept(SAINTS_RIGHT_LEG);
            event.accept(SAINTS_LEFT_LEG);
        }
    }
}