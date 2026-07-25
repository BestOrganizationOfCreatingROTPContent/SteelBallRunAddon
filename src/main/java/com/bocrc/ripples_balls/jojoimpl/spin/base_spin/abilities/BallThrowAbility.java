package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class BallThrowAbility extends SpinActionAbility {
    public BallThrowAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, BallThrow::new);
    }

    @Override
    protected boolean requireSteelBall(){
        return true;
    }

    public static class BallThrow extends EntityActionInstance {
        public BallThrow(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void onActionSet(@Nullable EntityActionInstance prevAction) {
            ItemStack mainHandItem = performer.getMainHandItem();
            ItemStack offHandItem = performer.getOffhandItem();
            SteelBallProjectile projectile = null;
            if (mainHandItem.getItem() instanceof SteelBallItem){
                ItemStack copyOfBall = mainHandItem.copy();
                projectile = getProjectile(copyOfBall);
                mainHandItem.shrink(1);
            }
            else if (offHandItem.getItem() instanceof SteelBallItem) {
                ItemStack copyOfBall = offHandItem.copy();
                projectile = getProjectile(copyOfBall);
                offHandItem.shrink(1);
            }
            if (projectile != null){
                projectile.moveTo(performer.getEyePosition());
                projectile.shootFromRotation(performer, 2.0F, 0.0F);
                level().addFreshEntity(projectile);
            }
        }

        public SteelBallProjectile getProjectile(ItemStack ballStack) {
            return new SteelBallProjectile(performer, level(), ballStack, SteelBallProjectile.BallThrow.BASE_THROW);
        }
    }
}
