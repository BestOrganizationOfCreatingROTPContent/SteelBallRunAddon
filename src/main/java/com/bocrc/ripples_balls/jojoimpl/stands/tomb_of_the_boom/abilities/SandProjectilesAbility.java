package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.sidecontent.item.tommygun.BulletEntity;
import net.minecraft.world.entity.LivingEntity;

public class SandProjectilesAbility extends StandEntityAbility {
    public SandProjectilesAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, SandProjectiles::new);
    }

    public static class SandProjectiles extends EntityActionInstance {
        public SandProjectiles(EntityActionType ability) { super(ability); }

        @Override
        public void actionPerformStart() {
            if (!level().isClientSide()) {
                for (int i = 0; i < 5; i++) {
                    LivingEntity shooter = getPerformer();
                    BulletEntity sand = new BulletEntity(StandUtil.getStandUser(shooter), level()) {
                        @Override
                        public void tick() {
                            super.tick();
                            this.applyGravity();
                        }

                        @Override
                        protected float knockbackMultiplier() {
                            return 0.1f;
                        }

                        @Override
                        protected boolean hasGravity() {
                            return false;
                        }

                        @Override
                        protected double getDefaultGravity() {
                            return 0.05;
                        }

                        @Override
                        protected double getGravityAcceleration() {
                            return 0.01;
                        }
                    };
                    sand.shootFromRotation(shooter, 1f, 1.0f);
                    sand.setDamageFactor(0.2f);
                    level().addFreshEntity(sand);
                    sand.setData(AddonDataAttachmentTypes.PROJECTILE_SHARE_MAGNETISM, true);
                }
            }
        }
    }
}
