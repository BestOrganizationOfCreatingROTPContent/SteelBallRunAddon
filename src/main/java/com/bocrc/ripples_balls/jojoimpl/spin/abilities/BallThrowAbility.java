package com.bocrc.ripples_balls.jojoimpl.spin.abilities;

import com.bocrc.ripples_balls.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.item.SteelBallItem;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class BallThrowAbility extends EntityActionAbility {
    public BallThrowAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, BallThrow::new);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        ItemStack mainHandtem = context.getUser().getMainHandItem();
        ItemStack offHandItem = context.getUser().getOffhandItem();
        if (mainHandtem.getItem() instanceof SteelBallItem || offHandItem.getItem() instanceof SteelBallItem){
            return ConditionCheck.POSITIVE;
        }
        return ConditionCheck.NEGATIVE;
    }

    public static class BallThrow extends EntityActionInstance {
        public BallThrow(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onActionSet(@Nullable EntityActionInstance prevAction) {
            ItemStack mainHandtem = performer.getMainHandItem();
            ItemStack offHandItem = performer.getOffhandItem();
            SteelBallProjectile projectile = null;
            if (mainHandtem.getItem() instanceof SteelBallItem){
                ItemStack copyOfBall = mainHandtem.copy();
                projectile = new SteelBallProjectile(performer, level(), copyOfBall);
                mainHandtem.shrink(1);
            }
            else if (offHandItem.getItem() instanceof SteelBallItem) {
                ItemStack copyOfBall = offHandItem.copy();
                projectile = new SteelBallProjectile(performer, level(), copyOfBall);
                offHandItem.shrink(1);
            }
            if (projectile != null){
                projectile.moveTo(performer.getEyePosition());
                projectile.shootFromRotation(performer, 1.0F, 0.0F);
                level().addFreshEntity(projectile);
            }
        }
    }
}
