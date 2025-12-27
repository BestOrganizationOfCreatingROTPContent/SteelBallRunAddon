package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.SteelBallRipplesAddon;
import com.bocrc.ripples_balls.jojoimp.stands.cream_starter.item.component.CreamStarterData;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class SteelComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENT_TYPES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, SteelBallRipplesAddon.MOD_ID);

    public static final Supplier<DataComponentType<CreamStarterData>> CREAM_STARTER = DATA_COMPONENT_TYPES.registerComponentType("cream_starter",
            builder->builder.persistent(CreamStarterData.CODEC).networkSynchronized(CreamStarterData.STREAM_CODEC).cacheEncoding());


}
