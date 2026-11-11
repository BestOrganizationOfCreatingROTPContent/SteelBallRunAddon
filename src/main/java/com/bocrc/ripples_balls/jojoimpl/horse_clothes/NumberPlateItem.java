package com.bocrc.ripples_balls.jojoimpl.horse_clothes;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

import java.util.List;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class NumberPlateItem extends Item {
    public NumberPlateItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        NumberPlate plate = stack.get(AddonItemComponents.NUMBER_PLATE);
        if (plate == null) return;
        tooltip.add(Component.translatable("tooltip.ripples_balls.number_plate", plate.number()).withStyle(ChatFormatting.GRAY));
    }

    public static ItemStack canon(String name, NumberPlate plate) {
        ItemStack stack = AddonItems.NUMBER_PLATE.toStack();
        stack.set(AddonItemComponents.NUMBER_PLATE, plate);
        stack.set(DataComponents.ITEM_NAME, Component.translatable("item.ripples_balls.number_plate." + name));
        return stack;
    }

    @SubscribeEvent
    public static void renameToNumber(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        String name = event.getName();
        if (!left.is(AddonItems.NUMBER_PLATE) || !event.getRight().isEmpty() || name == null) return;
        String number = name.trim();
        if (!number.matches("\\d{1,3}")) return;
        NumberPlate plate = left.getOrDefault(AddonItemComponents.NUMBER_PLATE, NumberPlate.DEFAULT);
        if (number.equals(plate.number()) && !left.has(DataComponents.CUSTOM_NAME)) return;

        ItemStack output = left.copy();
        output.set(AddonItemComponents.NUMBER_PLATE, new NumberPlate(number, plate.cloth(), plate.plate(), plate.text()));
        output.remove(DataComponents.CUSTOM_NAME);
        event.setOutput(output);
        event.setCost(1);
    }
}
