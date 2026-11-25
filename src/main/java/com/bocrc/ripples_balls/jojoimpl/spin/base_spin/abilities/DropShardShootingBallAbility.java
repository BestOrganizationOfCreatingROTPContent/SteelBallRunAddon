package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallOnGround;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.item.ItemStack;

public class DropShardShootingBallAbility extends SpinActionAbility {
    public DropShardShootingBallAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, DropShardShootingBallAbility.DropShardShootingBall::new);
        cooldown = 100;
        usageGroup = AbilityUsageGroup.COMBAT;
        setDefaultPhaseLength(ActionPhase.WINDUP, 4);
        setDefaultPhaseLength(ActionPhase.PERFORM, 1);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 8);
    }

    @Override
    protected boolean requireSteelBall(){
        return true;
    }

    public static class DropShardShootingBall extends SpinAction {
        public DropShardShootingBall(EntityActionType ability) {
            super(ability);
        }

        @Override
        public ActionAnimIdentifier getEntityAnim() {
            if (__anim == null && performer != null) {
                __anim = ((SpinActionAbility) ability).ballHandAnim(this);
            }
            return __anim != null ? __anim : super.getEntityAnim();
        }
        private ActionAnimIdentifier __anim;

        @Override
        public void actionPerformStart() {
            ItemStack mainHandItem = performer.getMainHandItem();
            ItemStack offHandItem = performer.getOffhandItem();
            SteelBallOnGround projectile = null;
            if (mainHandItem.getItem() instanceof SteelBallItem){
                ItemStack copyOfMainHandBall = mainHandItem.copy();
                projectile = getProjectile(copyOfMainHandBall);
                mainHandItem.shrink(1);

            }
            else if (offHandItem.getItem() instanceof SteelBallItem) {
                ItemStack copyOfOffHandBall = offHandItem.copy();
                projectile = getProjectile(copyOfOffHandBall);
                offHandItem.shrink(1);
            }
            if (projectile != null){
                projectile.moveTo(performer.blockPosition().getBottomCenter().add(0, 0.5, 0));
                projectile.absRotateTo(performer.getYHeadRot(), performer.getXRot());
                level().addFreshEntity(projectile);
            }
        }

        public SteelBallOnGround getProjectile(ItemStack ballStack) {
            return new SteelBallOnGround(performer, level(), ballStack, SteelBallOnGround.BallEffect.SHOOTING_SHARDS);
        }
    }
}
