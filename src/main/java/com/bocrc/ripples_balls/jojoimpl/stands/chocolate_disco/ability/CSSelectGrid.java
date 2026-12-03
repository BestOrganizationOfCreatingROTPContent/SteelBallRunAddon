package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability;

import com.bocrc.ripples_balls.client.entityanim._animbase.FirstPersonParts;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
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
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class CSSelectGrid extends EntityActionAbility implements FirstPersonParts {
    private static final ActionAnimIdentifier HOLD_ANIM = ActionAnimIdentifier.getOrCreate("cs_bracer_hold", false);
    private static final ActionAnimIdentifier HOLD_ANIM_LEFT = ActionAnimIdentifier.getOrCreate("cs_bracer_hold_l", false);

    public CSSelectGrid(AbilityType<?> type, AbilityId id) {
        super(type, id, SelectGridAction::new);
        setDefaultPhaseLength(ActionPhase.WINDUP, 3);
        setButtonHoldPhase(ActionPhase.PERFORM);
        setDefaultPhaseLength(ActionPhase.RECOVERY, 3);
    }

    @Override
    public ActionAnimIdentifier getEntityAnim(EntityActionInstance action) {
        if (action.getPowerUser() instanceof LivingEntity user && user.getMainArm() == HumanoidArm.LEFT) return HOLD_ANIM_LEFT;
        return HOLD_ANIM;
    }

    @Override
    public HeldInput onKeyPress(Level level, LivingEntity user, FriendlyByteBuf extraClientInput, InputMethod inputMethod, float clickHoldResolveTime, BufferingState bufferingState) {
        HeldInput heldInput = super.onKeyPress(level, user, extraClientInput, inputMethod, clickHoldResolveTime, bufferingState);
        selectAimedCell(level, user);
        return heldInput;
    }

    private static void selectAimedCell(Level level, LivingEntity user) {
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

            int oldLetter = effect.getSelectedLetter();
            int oldNumber = effect.getSelectedNumber();
            boolean selected = false;
            effect.setTrackedEntity(null);

            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(user, eyePos, endPos,
                    user.getBoundingBox().expandTowards(view.scale(maxSelectRange)).inflate(1.0),
                    e -> e instanceof LivingEntity && e != user && e.isAlive() && e.isPickable(),
                    blockDistSqr);
            if (entityHit != null) {
                Entity target = entityHit.getEntity();
                selected = effect.selectCellAt(target.getX(), target.getZ());
            }

            if (!selected && blockHit.getType() != HitResult.Type.MISS) {
                Vec3 loc = blockHit.getLocation().add(view.scale(0.01));
                effect.selectCellAt(loc.x, loc.z);
            }

            effect.placeGridInFront(user);
            // FIXME sound spams, I think we need better sounds here
            if (effect.getSelectedLetter() != oldLetter || effect.getSelectedNumber() != oldNumber) {
//                level.playSound(null, user.blockPosition(), AddonSoundEvents.CHOCOLATE_DISCO_SLOT_CHANGE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        });
    }

    public static class SelectGridAction extends EntityActionInstance {
        public SelectGridAction(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            if (getPhase() == ActionPhase.PERFORM) selectAimedCell(level(), getPowerUser());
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
