package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.config.core.types.ConfigFloat;
import com.github.standobyte.jojo.config.stand.AbilityConfigField;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.AbilityUsageContext;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.settings.KeyModifier;

public class BlademailAbility extends StandEntityAbility {
    public static int COOLDOWN = 10;
    public static final float STAMINA_COST = 50f;
    @AbilityConfigField
    public static ConfigFloat THORNS_DAMAGE_MULTIPLIER;
    @AbilityConfigField
    public static ConfigFloat THORNS_CONTACT_DAMAGE;
    // todo split ts for mobs with powers compatability
    public BlademailAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, Blademail::new);

        THORNS_DAMAGE_MULTIPLIER = new ConfigFloat(0.15f);
        THORNS_CONTACT_DAMAGE = new ConfigFloat(2.0f);
    }

    @Override
    public ConditionCheck checkMainModLogicConditions(AbilityUsageContext context) {
        if (context.power instanceof StandPower power && !power.hasStamina(STAMINA_COST)) return ConditionCheck.NEGATIVE;
        return super.checkMainModLogicConditions(context);
    }

    @Override
    public String getSpriteName(Power<?> context) {
        if (context instanceof StandPower standPower) {
            LivingEntity aiming = standPower.getSummonedStandEntity() != null ? standPower.getSummonedStandEntity() : standPower.getUser();
            boolean selfCast = InputHandler.getInstance().isModifierKeyPressed(KeyModifier.CONTROL);
            String self = selfCast? "_self": "";
            Entity target = selfCast? standPower.getUser():
                    aiming == null? null: LivingComponentAction.getAim(aiming).getTarget().getEntity();
            String state = "";
            if (target instanceof LivingEntity living)
                state = standPower.userStandEffects.getEffectTargeting(AddonStandEffects.EFFECT_BLADEMAIL.get(), living).isPresent()? "_off": "";

            return this.spriteName + self + state;
        }
        return super.getSpriteName(context);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (context instanceof StandPower power) {
            LivingEntity aiming = power.getSummonedStandEntity() != null ? power.getSummonedStandEntity() : power.getUser();

            // fixme ts works only on client side (shock) & uncomment this entire method
//            if (power.getUser().level().isClientSide()) {
//                if (InputHandler.getInstance().isModifierKeyPressed(KeyModifier.CONTROL)) return super.checkSpecificConditions(context);
//            }
            // remove me
            return super.checkSpecificConditions(context);

//            ActionTargetAim target = LivingComponentAction.getAim(aiming);
//            if (target != null && target.getTarget().getEntity() instanceof LivingEntity livingEntity &&
//                    ActionTarget.TargetType.ENTITY.equals(target.getTarget().getType())) {
//                return super.checkSpecificConditions(context);
//            }
        }
        return ConditionCheck.NEGATIVE;
    }

    @Override
    public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
        if (isClientPlayer) {
            serverboundBuf.writeBoolean(InputHandler.getInstance().isModifierKeyPressed(KeyModifier.CONTROL));
        }
    }

    public static class Blademail extends EntityActionInstance {
        protected boolean castOnSelf;

        public Blademail(EntityActionType ability) { super(ability); }

        @Override
        public void extraClientInput(FriendlyByteBuf input) {
            castOnSelf = input.readBoolean();
        }

        @Override
        public void actionPerformStart() {
            StandEntity stand = performer instanceof StandEntity s ? s : null;
            if (stand == null) return;
            StandPower power = stand.getUserPower();
            if (power == null) return;
            if (!level().isClientSide()) {
                Entity target = castOnSelf? power.getUser(): LivingComponentAction.getAim(performer).getTarget().getEntity();

                if (target instanceof LivingEntity) {
                    var effect = power.userStandEffects.getEffectTargeting(AddonStandEffects.EFFECT_BLADEMAIL.get(), (LivingEntity) target);
                    if (effect.isPresent()) {
                        effect.get().remove();
                        return;
                    }
                }
                if (target != null) {
                    castAbilityOn(power, target);
                    power.addExp(0.005f);
                }
            }
            power.consumeStamina(STAMINA_COST);
        }

        private static void castAbilityOn(StandPower power, Entity target) {
            float damage = BlademailAbility.THORNS_CONTACT_DAMAGE.getAsFloat();
            if (target == power.getUser()) damage *= 2;
            target.hurt(target.level().damageSources().thorns(target), damage);

            addEffect(power, target);
        }

        private static void addEffect(StandPower power, Entity target) {
            var effect = AddonStandEffects.EFFECT_BLADEMAIL.get().create(target.level());
            effect.withTarget(target);
            effect.withStand(power);
            power.userStandEffects.addEffect(effect);
        }

        @Override
        public void setPhase(ActionPhase phase, int tick) {
            if (phase == ActionPhase.RECOVERY)
                AbilityCooldownTracker.setCooldown(getPowerUser(), this.ability.getAbilityId(), COOLDOWN);
            super.setPhase(phase, tick);
        }
    }
}
