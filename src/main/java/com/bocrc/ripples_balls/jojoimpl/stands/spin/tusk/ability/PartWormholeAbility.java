package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.body_parts.SeveredPartEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

public class PartWormholeAbility extends TuskAbility {
    private final boolean head;

    public PartWormholeAbility(AbilityType<?> abilityType, AbilityId abilityId, boolean head) {
        super(abilityType, abilityId, type -> new PartWormhole(type, head));
        this.head = head;
    }

    @Override
    public int requiredAct() {
        return 2;
    }

    private static BodyPartType partOf(LivingEntity user, boolean head) {
        return head ? BodyPartType.HEAD : BodyPartType.fromArm(user.getMainArm());
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        BodyPartType part = partOf(context.getUser(), head);
        if (WormholeEntity.partThrough(context.getUser(), part) == null) {
            WormholeEntity aimed = WormholeEntity.aimedHole(context.getUser());
            if (aimed == null) {
                return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.aim_at_wormhole"));
            }
            if (!aimed.hasPair()) {
                return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_exit_wormhole"));
            }
            if (!LivingBodyPartsData.hasPart(context.getUser(), part)) {
                return ConditionCheck.NEGATIVE;
            }
        }
        return super.checkSpecificConditions(context);
    }

    public static class PartWormhole extends EntityActionInstance {
        private final boolean head;

        public PartWormhole(EntityActionType ability, boolean head) {
            super(ability);
            this.head = head;
        }

        @Override
        public void actionPerformStart() {
            if (!head) {
                getPowerUser().swing(InteractionHand.MAIN_HAND, true);
            }
            if (level().isClientSide()) return;
            BodyPartType partType = partOf(getPowerUser(), head);
            SeveredPartEntity through = WormholeEntity.partThrough(getPowerUser(), partType);
            if (through != null) {
                LivingBodyPartsData.get(getPowerUser()).reattach(partType);
                through.discard();
                return;
            }
            WormholeEntity hole = WormholeEntity.aimedHole(getPowerUser());
            if (hole == null || hole.pair() == null) return;
            SeveredPartEntity part = LivingBodyPartsData.get(getPowerUser()).detach(partType, true, true);
            if (part != null) {
                hole.sendThrough(part);
            }
        }
    }
}
