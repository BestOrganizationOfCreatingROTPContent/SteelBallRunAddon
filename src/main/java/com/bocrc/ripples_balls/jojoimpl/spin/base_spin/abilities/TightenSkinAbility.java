package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class TightenSkinAbility extends SpinActionAbility {
    public TightenSkinAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, TightenSkinAbility.TightenSkin::new);
        setDefaultPhaseLength(ActionPhase.WINDUP, 1);
        setDefaultPhaseLength(ActionPhase.PERFORM, 100);
        setDefaultPhaseLength(ActionPhase.RECOVERY,1);
    }

    @Override
    protected boolean requireSteelBall() {
        return true;
    }

    @SubscribeEvent
    public static void reduceDamage(LivingDamageEvent.Pre event) {
        LivingEntity performer = event.getEntity();
        if (LivingComponentAction.getCurEntityAction(performer) instanceof TightenSkin) {
            event.setNewDamage(event.getOriginalDamage() * 0.25F);
        }

    }
    @SubscribeEvent
    public static void ricochetProjectile(ProjectileImpactEvent event) {
        HitResult result = event.getRayTraceResult();
        if (result.getType() == HitResult.Type.ENTITY){
            EntityHitResult entityHitResult = (EntityHitResult) result;
            if (entityHitResult.getEntity() instanceof LivingEntity performer){
                if (LivingComponentAction.getCurEntityAction(performer) instanceof TightenSkin) {
                    event.setCanceled(true);
                    event.getProjectile().deflect(ProjectileDeflection.REVERSE, performer, event.getProjectile().getOwner(), true);;
                }
            }
        }
    }
    public static class TightenSkin extends EntityActionInstance {
        public TightenSkin(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            performer.setDeltaMovement(performer.getDeltaMovement().multiply(0, 1, 0));
        }
        @Override
        public void onButtonStopHold() {
            if (getPhase() != ActionPhase.RECOVERY) {
                setPhaseStart(ActionPhase.RECOVERY);
                syncPhaseChanges();
            }
        }
    }
}
