package com.bocrc.ripples_balls.jojoimpl.stands.wired.ability;

import java.util.Comparator;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class WiredSendAwayAbility extends WiredAbility {
    public WiredSendAwayAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        LivingEntity user = power.getUser();
        ConditionCheck check = checkBait(user);
        if (!check.isPositive()) return check;

        if (aimedAt(user, getHooked(user)) == null) return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.no_target"));
        if (findWater(user) == null) return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.no_water_near"));
        if (farDrop(user, getBait(user)) == null) return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.no_exit"));
        return ConditionCheck.POSITIVE;
    }

    @Override
    public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
        if (level.isClientSide()) return;

        LivingEntity target = aimedAt(user, getHooked(user));
        Water water = findWater(user);
        Vec3 far = farDrop(user, getBait(user));
        if (target == null || water == null || far == null || getHooks(user).size() >= maxHooks) return;

        WiredHookEntity hook = new WiredHookEntity(user, level);
        hook.sendAway(target, water.pos(), far);
        level.addFreshEntity(hook);
        useBucket(user, water);

        level.playSound(null, BlockPos.containing(water.pos()), SoundEvents.FISHING_BOBBER_THROW, user.getSoundSource(), 0.7F, 0.85F);
        level.playSound(null, BlockPos.containing(far), SoundEvents.FISHING_BOBBER_SPLASH, user.getSoundSource(), 0.8F, 1.0F);
    }

    @Nullable
    private LivingEntity aimedAt(LivingEntity user, Set<Integer> ignore) {
        Vec3 eye = user.getEyePosition();
        Vec3 reach = user.getLookAngle().scale(12);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(user, eye, eye.add(reach), user.getBoundingBox().expandTowards(reach).inflate(1),
                e -> e instanceof LivingEntity && e != user && e != user.getVehicle() && e.isAlive() && e.isPickable() && !ignore.contains(e.getId()), 144);
        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }

    @Nullable
    private Water findWater(LivingEntity user) {
        BlockPos center = user.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-3, -3, -3), center.offset(3, 3, 3))) {
            if (isWater(user.level(), pos)) return new Water(Vec3.atCenterOf(pos).add(0, 1, 0), false);
        }
        return bucketWater(user);
    }

    @Nullable
    private Vec3 farDrop(LivingEntity user, ItemStack bait) {
        if (bait.isEmpty()) return null;

        return user.level().getEntitiesOfClass(ItemEntity.class, user.getBoundingBox().inflate(64), drop -> drop.isAlive() && drop.getItem().is(bait.getItem())).stream()
                .max(Comparator.comparingDouble(drop -> drop.distanceToSqr(user)))
                .map(drop -> drop.position().add(0, 0.2, 0))
                .orElse(null);
    }
}
