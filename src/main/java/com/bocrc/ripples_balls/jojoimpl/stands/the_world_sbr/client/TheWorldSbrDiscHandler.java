package com.bocrc.ripples_balls.jojoimpl.stands.the_world_sbr.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.client.itemrender.standdisc.StandDiscRenderer;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.init.ModItems;
import com.github.standobyte.jojo.mechanics.standdisc.StandWrittenOnDisc;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class TheWorldSbrDiscHandler {
    @SubscribeEvent
    public static void registerDiscColor(RegisterColorHandlersEvent.Item event) {
        event.register((item, layer) -> isTheWorldSbr(item) ?
                StandDiscRenderer.getItemModelLayerColor(item, layer) | 0xFF000000 :
                StandDiscRenderer.getItemModelLayerColor(item, layer), ModItems.STAND_DISC.get());
    }

    @SubscribeEvent
    public static void removeExperimentalTooltip(ItemTooltipEvent event) {
        if (!isTheWorldSbr(event.getItemStack())) return;

        List<Component> extra = event.getItemStack().get(ModItemDataComponents.DISC_STAND.get()).getInstance().getStandType().discExtraTooltip;
        int start = extra.isEmpty() ? -1 : event.getToolTip().indexOf(extra.get(0));
        if (start < 1) return;

        event.getToolTip().subList(start - 1, start + extra.size()).clear();
    }

    private static boolean isTheWorldSbr(ItemStack item) {
        StandWrittenOnDisc discStand = item.get(ModItemDataComponents.DISC_STAND.get());
        return discStand != null && discStand.isValid()
                && discStand.getInstance().getSelectedSkin().equals(Optional.of(RipplesAddon.resLoc("the_world_sbr")));
    }
}
