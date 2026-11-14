package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.HemispatialNeglectEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonMobEffects {

    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, RipplesAddon.MOD_ID);

    public static final DeferredHolder<MobEffect, MobEffect> HEMISPATIAL_NEGLECT = EFFECTS.register("hemispatial_neglect", HemispatialNeglectEffect::new);

//    public static final DeferredHolder<MobEffect, MobEffect> TOUGH_SKIN = EFFECTS.register(
//            "tough_skin",
//            id -> new AddonMobEffect(MobEffectCategory.BENEFICIAL, 16284963).addAttributeModifier(Attributes., ResourceLocation.withDefaultNamespace("effect.tough_skin"), 4.0, AttributeModifier.Operation.ADD_VALUE));
}
