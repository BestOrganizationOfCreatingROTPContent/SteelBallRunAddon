package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class AddonItemDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENT_TYPES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, RipplesAddon.MOD_ID);
    public static final Supplier<DataComponentType<ItemSpinCharge>> SPIN_CHARGE = DATA_COMPONENT_TYPES.registerComponentType("item_spin_charge",
            builder -> builder
                    .persistent(ItemSpinCharge.CODEC)
                    .networkSynchronized(ItemSpinCharge.STREAM_CODEC)
                    .cacheEncoding());
}
