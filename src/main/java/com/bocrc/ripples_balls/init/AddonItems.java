package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.item.RingoClockItem;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.CreamStarterItem;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.MeatMaskItem;
import com.bocrc.ripples_balls.item.SteelBallItem;
import net.minecraft.world.item.Item;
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

    public static final DeferredItem<Item> RINGO_CLOCK = ITEMS.registerItem("ringo_clock", RingoClockItem::new, new RingoClockItem.Properties()
            .stacksTo(1));

    @SubscribeEvent
    public static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == MAIN_TAB.getKey()) {
            event.accept(SteelBallItem.withSpinCharge(0));
            event.accept(RINGO_CLOCK);
        }
    }
}