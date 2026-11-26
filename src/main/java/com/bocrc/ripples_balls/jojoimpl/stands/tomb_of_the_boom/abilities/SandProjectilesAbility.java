package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.entity.SandProjectileEntity;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.AbilityUsageContext;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import net.minecraft.world.entity.LivingEntity;

public class SandProjectilesAbility extends StandEntityAbility {
    public static final int COOLDOWN = 10;
    public static final float STAMINA_COST = 25;

    public SandProjectilesAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, SandProjectiles::new);
    }

    @Override
    public ConditionCheck checkMainModLogicConditions(AbilityUsageContext context) {
        if (context.power instanceof StandPower power && !power.hasStamina(STAMINA_COST)) return ConditionCheck.NEGATIVE;
        return super.checkMainModLogicConditions(context);
    }

    public static class SandProjectiles extends EntityActionInstance {
        public SandProjectiles(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (!level().isClientSide()) {
                for (int i = 0; i < 5; i++) {
                    LivingEntity shooter = getPerformer();
                    SandProjectileEntity sand = new SandProjectileEntity(StandUtil.getStandUser(shooter), level());
                    sand.shootFromRotation(shooter, 1f, 1.0f);
                    sand.setDamageFactor(0.2f);
                    level().addFreshEntity(sand);
                    sand.setData(AddonDataAttachmentTypes.PROJECTILE_SHARE_MAGNETISM, true);

                    StandPower standPower = StandPower.get(powerUser.getEntityLiving(level()));
                    if (standPower != null) standPower.consumeStamina(STAMINA_COST / 5);
                }
            }
        }

        @Override
        public void setPhase(ActionPhase phase, int tick) {
            if (phase == ActionPhase.RECOVERY)
                AbilityCooldownTracker.setCooldown(getPowerUser(), this.ability.getAbilityId(), COOLDOWN);
            super.setPhase(phase, tick);
        }
    }
}
