package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.ui.PlayerDisguiseScreen;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.ability.condition.AbilityUsageContext;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.ability.cooldown.AbilityCooldownTracker;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;

public class DisguiseAbility extends EntityActionAbility {
    public static final int COOLDOWN = 10;
    public static final float STAMINA_COST = 140f;

    public DisguiseAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, DisguiseAbility.Disguise::new);
    }

    @Override
    public ConditionCheck checkMainModLogicConditions(AbilityUsageContext context) {
        if (context.power instanceof StandPower power && !power.hasStamina(STAMINA_COST)) return ConditionCheck.NEGATIVE;
        return super.checkMainModLogicConditions(context);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        LivingEntity user = power.getUser();
        if (user.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ArmorItem armorItem) {
            return ConditionCheck.createNegative("no_iron_armor");
        }
        return super.checkSpecificConditions(power);
    }

    public static class Disguise extends EntityActionInstance {
        public Disguise(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            if (this.level().isClientSide() && powerUser.getEntityLiving(level()) == ClientProxy.getClientPlayer()) {
                ClientProxy.openScreen(new PlayerDisguiseScreen());
            }
            StandPower standPower = StandPower.get(powerUser.getEntityLiving(level()));
            if (standPower != null) {
                standPower.consumeStamina(STAMINA_COST);
                if (!level().isClientSide())
                    standPower.addExp(0.00001f);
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
