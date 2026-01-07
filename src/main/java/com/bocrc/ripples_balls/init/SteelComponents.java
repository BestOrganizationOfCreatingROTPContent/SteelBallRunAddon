package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.CreamStarterData;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.MeatMaskComponent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class SteelComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENT_TYPES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, RipplesAddon.MOD_ID);

    public static final Supplier<DataComponentType<CreamStarterData>> CREAM_STARTER = DATA_COMPONENT_TYPES.register("cream_starter",
            ()-> DataComponentType.<CreamStarterData>builder()
                    .persistent(CreamStarterData.CODEC)
                    .networkSynchronized(CreamStarterData.STREAM_CODEC)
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
}
