package com.bocrc.ripples_balls.jojoimpl.stands.civil_war.guilt;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class GuiltEvents {
    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || !(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker == victim) {
            return;
        }
        if (!(attacker instanceof Player) && !(victim instanceof Player)) return;

        boolean victimStartedIt = GuiltData.get(attacker).attackedFirstBy.contains(victim.getUUID())
                || victim instanceof Mob mob && mob.getTarget() == attacker;
        if (!victimStartedIt) GuiltData.get(victim).attackedFirstBy.add(attacker.getUUID());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead.level().isClientSide()) return;

        LivingEntity killer = event.getSource().getEntity() instanceof LivingEntity entity && entity != dead ? entity : null;
        if (killer instanceof Player && GuiltData.get(dead).attackedFirstBy.contains(killer.getUUID())) {
            GuiltData.get(killer).add(GuiltData.Guilt.of(GuiltData.GuiltType.KILLED, dead));
        }

        if (dead instanceof OwnableEntity pet) {
            LivingEntity owner = pet.getOwner();
            if (killer != null && !(killer instanceof Player)) GuiltData.get(killer).add(GuiltData.Guilt.of(GuiltData.GuiltType.KILLED, dead));
            if (owner != null && owner != killer) GuiltData.get(owner).add(GuiltData.Guilt.of(GuiltData.GuiltType.DEAD_PET, dead));
        }

        for (LivingEntity pet : dead.level().getEntitiesOfClass(LivingEntity.class, dead.getBoundingBox().inflate(16),
                entity -> entity instanceof OwnableEntity ownable && ownable.getOwner() == dead)) {
            GuiltData.get(pet).add(GuiltData.Guilt.of(GuiltData.GuiltType.DEAD_OWNER, dead));
        }
    }

    @SubscribeEvent
    public static void onItemExpire(ItemExpireEvent event) {
        if (event.getEntity().getOwner() instanceof LivingEntity thrower) {
            GuiltData.get(thrower).add(GuiltData.Guilt.of(GuiltData.GuiltType.LOST_ITEM, event.getEntity().getItem(), event.getEntity()));
        }
    }
}
