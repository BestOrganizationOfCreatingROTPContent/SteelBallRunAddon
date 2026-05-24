package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKItemBombComponent;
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

    public static final Supplier<DataComponentType<BNRWKItemBombComponent>> BNRWK_BOMBS = DATA_COMPONENT_TYPES.registerComponentType("bnrwk_bombs",
            builder -> builder
                    .persistent(BNRWKItemBombComponent.CODEC)
                    .networkSynchronized(BNRWKItemBombComponent.STREAM_CODEC)
                    .cacheEncoding());
}
