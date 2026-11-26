package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability;

import com.bocrc.ripples_balls.client.entityanim._animbase.FirstPersonParts;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.input.ActionInputBuffer.BufferingState;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.HeldInput;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class CSSelectEntity extends EntityActionAbility implements FirstPersonParts {
    private static final ActionAnimIdentifier PRESS_ANIM = ActionAnimIdentifier.getOrCreate("cs_bracer_press", false);
    private static final ActionAnimIdentifier PRESS_ANIM_LEFT = ActionAnimIdentifier.getOrCreate("cs_bracer_press_l", false);

    public CSSelectEntity(AbilityType<?> type, AbilityId id) {
        super(type, id, EntityActionInstance::new);
        setDefaultPhaseLength(ActionPhase.PERFORM, 15);
    }

    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        if (action.getPowerUser() instanceof LivingEntity user && user.getMainArm() == HumanoidArm.LEFT) return PRESS_ANIM_LEFT;
        return PRESS_ANIM;
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, BufferingState bufferingState) {
        HeldInput heldInput = super.onKeyPress(level, user, extraClientInput, inputMethod, clickHoldResolveTime, bufferingState);
        selectAimedEntity(level, user);
        return heldInput;
    }

    private static void selectAimedEntity(Level level, LivingEntity user) {
        if (level.isClientSide()) return;

        StandPower power = StandPower.get(user);
        if (power == null) return;

        power.userStandEffects.getEffectOfType(AddonStandEffects.CHOCOLATE_DISCO.get()).ifPresent(effect -> {
            int maxSelectRange = 40;
            Vec3 view = user.getViewVector(1.0F);
            Vec3 eyePos = user.getEyePosition();
            Vec3 endPos = eyePos.add(view.scale(maxSelectRange));
            BlockHitResult blockHit = level.clip(new ClipContext(eyePos, endPos,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user));
            double blockDistSqr = blockHit.getType() != HitResult.Type.MISS
                    ? blockHit.getLocation().distanceToSqr(eyePos)
                    : maxSelectRange * maxSelectRange;

            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(user, eyePos, endPos,
                    user.getBoundingBox().expandTowards(view.scale(maxSelectRange)).inflate(1.0),
                    e -> e instanceof LivingEntity && e != user && e.isAlive() && e.isPickable(),
                    blockDistSqr);
            effect.setTrackedEntity(entityHit != null ? entityHit.getEntity() : null);
        });
    }
}
