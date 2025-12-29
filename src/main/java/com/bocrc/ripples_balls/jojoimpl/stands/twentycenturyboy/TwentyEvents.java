package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class TwentyEvents {
    @SubscribeEvent
    public static void onLivingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        float damageAmount = event.getAmount();

        StandPower standPower = StandPower.get(target);
        if (standPower != null
                && standPower.hasPower()
                && standPower.getPowerType() == AddonStands.TWENTY_CENTURY_BOY.get()) {

            if (standPower.isSummoned()) {
                if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
                float staminaCost = damageAmount/* * 20.0f*/;
                if (standPower.consumeStamina(staminaCost)) {
                    event.setCanceled(true);
                    target.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                            SoundEvents.ANVIL_LAND, target.getSoundSource(), 0.5f, 1.5f + target.getRandom().nextFloat() * 0.2f);
                } else {
                    standPower.getPowerType().forceUnsummon(target, standPower);
                    target.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                            SoundEvents.SHIELD_BREAK, target.getSoundSource(), 1.0f, 0.8f);
                }
            }
        }
    }
}