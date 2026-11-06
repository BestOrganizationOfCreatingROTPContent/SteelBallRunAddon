package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.RipplesAddon;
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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class ArmWormholeAbility extends TuskAbility {
    public ArmWormholeAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, ArmWormhole::new);
    }

    @Override
    public int requiredAct() {
        return 2;
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> context) {
        if (WormholeEntity.armOf(context.getUser()) == null && WormholeEntity.holesOf(context.getUser()).isEmpty()) {
            return ConditionCheck.createNegative(Component.translatable("ripples_balls.message.no_wormholes"));
        }
        if (WormholeEntity.armOf(context.getUser()) == null && !LivingBodyPartsData.hasPart(context.getUser(), BodyPartType.fromArm(context.getUser().getMainArm()))) {
            return ConditionCheck.NEGATIVE;
        }
        return super.checkSpecificConditions(context);
    }

    @SubscribeEvent
    public static void returnArmOnLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (WormholeEntity.armOf(event.getEntity()) != null) {
            WormholeEntity.armOf(event.getEntity()).discard();
        }
    }


    public static class ArmWormhole extends EntityActionInstance {
        public ArmWormhole(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionPerformStart() {
            getPowerUser().swing(InteractionHand.MAIN_HAND, true);
            if (!level().isClientSide()) {
                if (WormholeEntity.armOf(getPowerUser()) != null) {
                    WormholeEntity.armOf(getPowerUser()).discard();
                } else if (!WormholeEntity.holesOf(getPowerUser()).isEmpty()) {
                    SeveredPartEntity part = LivingBodyPartsData.get(getPowerUser()).detach(BodyPartType.fromArm(getPowerUser().getMainArm()), true, true);
                    if (part != null) {
                        WormholeEntity hole = WormholeEntity.holesOf(getPowerUser()).get(WormholeEntity.holesOf(getPowerUser()).size() - 1);
                        if (part.startRiding(hole, true)) {
                            hole.lifeLeft = 600;
                        }
                    }
                }
            }
        }
    }

}
