package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.NailProjectile;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;

// TODO разброс при разных актах

public class ShootNailAbility extends TuskAbility {
    public ShootNailAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ShootNail::new);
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
                nail.shootFromRotation(getPowerUser(), 1, 0);
                level().addFreshEntity(nail);
            }
        }
    }
}
