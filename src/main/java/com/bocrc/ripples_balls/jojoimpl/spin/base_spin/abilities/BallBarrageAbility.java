package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.BlockBallProjectile;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import static com.github.standobyte.jojoimpl.stands.crazydiamond.CrazyDBlockBulletAbility.hardMaterial;


public class BallBarrageAbility extends SpinActionAbility{
    public BallBarrageAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, BallBarrageAbility.BallBarrage::new);
        cooldown = 60;
        setButtonHoldPhase(ActionPhase.PERFORM);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 6);
    }

    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        return ballHandAnim(action);
    }

    @Override
    protected boolean requireSteelBall(){
        return true;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        LivingEntity user = power.getUser();
        ItemStack itemToShoot = user.getOffhandItem();
        if (itemToShoot == null || itemToShoot.isEmpty() || !(itemToShoot.getItem() instanceof BlockItem)) {
            return ConditionCheck.createNegative("block_offhand");
        }
        Block block = ((BlockItem) itemToShoot.getItem()).getBlock();
        BlockState blockState = block.defaultBlockState();
        if (!hardMaterial(blockState)) {
            return ConditionCheck.createNegative("item_hard_material");
        }
        return super.checkSpecificConditions(power);
    }

    public static class BallBarrage extends SpinAction {
        public BallBarrage(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            if (curPhaseTick % 3 == 0) {
                ItemStack item = performer.getOffhandItem();
                for (int i = 0; i < 3; i ++){
                    Block block = !item.isEmpty() && item.getItem() instanceof BlockItem blockItem ? blockItem.getBlock() : null;
                    if (block == null) return;
                    shootBlockBall(performer, level(), block);
                }
                item.consume(1, performer);
            }
        }

        public static void shootBlockBall(LivingEntity thrower, Level level, Block block) {
            BlockBallProjectile projectile = new BlockBallProjectile(thrower, level);
            projectile.setBlock(block);
            projectile.moveTo(thrower.getEyePosition());
            projectile.shootFromRotation(thrower, 1.0F, 10.0F);
            level.addFreshEntity(projectile);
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
