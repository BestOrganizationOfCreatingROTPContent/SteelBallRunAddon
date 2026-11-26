package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.NailProjectile;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

public class ShootNailAbility extends TuskAbility {
    public ShootNailAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ShootNail::new);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 5);
    }

    @Override
    public boolean isNailAttack() {
        return true;
    }

    public static class ShootNail extends EntityActionInstance {
        public ShootNail(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            NailProjectile nail = getPowerUser().getData(AddonDataAttachmentTypes.NAILS.get()).nailToShoot();
            if (level().isClientSide()) return;
            if (nail != null) {
                if (WormholeEntity.armOf(getPowerUser()) != null) {
                    Vec3 aimAt = level().clip(new ClipContext(getPowerUser().getEyePosition(), getPowerUser().getEyePosition().add(getPowerUser().getLookAngle().scale(64)),
                            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, getPowerUser())).getLocation();
                    Vec3 from = WormholeEntity.armOf(getPowerUser()).position().add(WormholeEntity.armOf(getPowerUser()).armDirection().scale(0.8));
                    nail.setPos(from);
                    nail.shoot(aimAt.x - from.x, aimAt.y - from.y, aimAt.z - from.z, 1, 0);
                } else {
                    int act = ActDataStandEffect.currentAct(StandPower.get(getPowerUser()));
                    nail.shootFromRotation(getPowerUser(), 1, act == 0 ? 2 : act == 1 ? 1F : .5F);
                }
                level().addFreshEntity(nail);
                level().playSound(null, getPowerUser().getX(), getPowerUser().getEyeY(), getPowerUser().getZ(),
                        AddonSoundEvents.TUSK_SHOT.get(), getPowerUser().getSoundSource(), 1, 0.95F + getPowerUser().getRandom().nextFloat() * 0.1F);
            }
        }
    }
}
