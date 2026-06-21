package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class CSSelectGrid extends Ability {
    public CSSelectGrid(AbilityType<?> type, AbilityId id) {
        super(type, id);
    }

    @Override
    public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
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

            boolean selected = false;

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
        });
    }
}