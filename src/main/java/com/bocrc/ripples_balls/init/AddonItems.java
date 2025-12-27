package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.SteelBallRipplesAddon;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.CreamStarterItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.github.standobyte.jojo.init.ModItems.MAIN_TAB;

@EventBusSubscriber(modid = SteelBallRipplesAddon.MOD_ID)
public final class AddonItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SteelBallRipplesAddon.MOD_ID);

	public static final DeferredItem<Item> CREAM_STARTER = ITEMS.registerItem("cream_starter", CreamStarterItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> MEAT_MASK = ITEMS.registerItem("meat_mask", Item::new, new Item.Properties().stacksTo(1));

    @SubscribeEvent
    public static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == MAIN_TAB.getKey()) {
            //event.accept(EXAMPLE_ITEM);
        }
    }
}