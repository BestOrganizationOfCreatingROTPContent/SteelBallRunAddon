package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonAchievements;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities.BlademailAbility;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectsTarget;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class TotBEvents {
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDamageTaken(LivingDamageEvent.Post event) {
        damageDisguise(event);
        blademailThorns(event);
    }

    private static void damageDisguise(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof Player player && event.getSource().getEntity() != null) {
            if (player.hasData(AddonDataAttachmentTypes.PLAYER_DISGUISE)) {
                var data = player.getData(AddonDataAttachmentTypes.PLAYER_DISGUISE);
                if (!data.getProfile().equals(TotBDisguiseData.EMPTY_PROFILE)) {
                    boolean resetDisguise = data.damage(event.getNewDamage());
                    if (resetDisguise) {
                        TotBUtil.setDisguise(player, null);
                        if (event.getSource().getEntity() instanceof LivingEntity attacker
                                && StandUtil.getStandUser(attacker) instanceof Player p && p != player) {
                            AddonAchievements.grant(p, "break_disguise");
                        }
                    } else player.setData(AddonDataAttachmentTypes.PLAYER_DISGUISE, data);
                }
            }
        }
    }

    private static void blademailThorns(LivingDamageEvent.Post event) {
        if (!event.getEntity().level().isClientSide() && event.getSource().getEntity() instanceof LivingEntity attacking) {
            if (StandEffectsTarget.getEffectsTargetedBy(event.getEntity(), AddonStandEffects.EFFECT_BLADEMAIL.get()).findAny().isPresent()) {
                float damageBack = event.getNewDamage() * BlademailAbility.THORNS_DAMAGE_MULTIPLIER.getAsFloat();
                attacking.hurt(attacking.level().damageSources().thorns(event.getEntity()), damageBack);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        cancelDisguise(event);
    }

    public static void cancelDisguise(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player player) {
            var data = player.getData(AddonDataAttachmentTypes.PLAYER_DISGUISE);
            if (!data.getProfile().equals(TotBDisguiseData.EMPTY_PROFILE)) {
                player.setData(AddonDataAttachmentTypes.PLAYER_DISGUISE, new TotBDisguiseData(player));
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide()) {
            var data = player.getData(AddonDataAttachmentTypes.PLAYER_DISGUISE);
            if (!data.getProfile().equals(TotBDisguiseData.EMPTY_PROFILE)) {
                StandPower standPower = StandPower.get(player);
                if (standPower != null) {
                    standPower.addExp(0.1f / 20 / 100);
                }
            }
        }
    }
}
