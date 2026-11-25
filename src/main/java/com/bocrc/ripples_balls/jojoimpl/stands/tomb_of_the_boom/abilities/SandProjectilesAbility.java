package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.entity.SandProjectileEntity;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import net.minecraft.world.entity.LivingEntity;

public class SandProjectilesAbility extends StandEntityAbility {
    public SandProjectilesAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, SandProjectiles::new);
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
                    if (standPower != null) standPower.consumeStamina(5);
                }
            }
        }
    }
}
