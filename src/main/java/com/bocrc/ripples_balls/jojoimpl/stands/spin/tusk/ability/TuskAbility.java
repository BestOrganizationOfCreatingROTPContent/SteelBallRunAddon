package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import net.minecraft.world.entity.LivingEntity;

import java.util.function.Function;

public class TuskAbility extends StandEntityAbility {
    public TuskAbility(AbilityType<?> abilityType, AbilityId abilityId, Function<EntityActionType, ? extends EntityActionInstance> createActionObj) {
        super(abilityType, abilityId, createActionObj);
    }

    public int requiredAct(){
        return -1;
    }

    public boolean isNailAttack() {
        return false;
    }

    public static boolean isAct4ShootMode(LivingEntity user) {
        ActDataStandEffect actData = ActDataStandEffect.get(StandPower.get(user));
        return actData != null && actData.act4ShootMode;
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, ActionInputBuffer.BufferingState bufferingState) {
        if (isNailAttack() && ActDataStandEffect.currentAct(StandPower.get(user)) == 3) {
            if (level.isClientSide()) return null;
            return setOrBufferAction(level, user, user, inputMethod, extraClientInput, clickHoldResolveTime, bufferingState);
        }
        return super.onKeyPress(level, user, extraClientInput, inputMethod, clickHoldResolveTime, bufferingState);
    }

    @Override
    protected LivingEntity getPerformer(LivingEntity user) {
        return isNailAttack() && ActDataStandEffect.currentAct(StandPower.get(user)) == 3 ? user : super.getPerformer(user);
    }

    @Nullable
    public static EntityActionInstance getNailAction(LivingEntity user, StandEntity stand) {
        return LivingComponentAction.getCurEntityAction(user) instanceof EntityActionInstance userAction && userAction.ability instanceof TuskAbility ? userAction
                : LivingComponentAction.getCurEntityAction(stand) instanceof EntityActionInstance standAction && standAction.ability instanceof TuskAbility ? standAction
                : null;
    }

    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        return null;
    }

    @Override
    public boolean isAbilityAvailable(Power<?> context) {
        if (isNailAttack()) {
            return super.isAbilityAvailable(context)
                    && (ActDataStandEffect.currentAct(StandPower.get(context.getUser())) < 3 || isAct4ShootMode(context.getUser()));
        }
        if (requiredAct() == -1) return super.isAbilityAvailable(context);

        int currAct = ActDataStandEffect.currentAct(StandPower.get(context.getUser()));
        return super.isAbilityAvailable(context) && currAct == requiredAct();
    }
}
