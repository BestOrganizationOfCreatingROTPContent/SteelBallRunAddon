package com.bocrc.ripples_balls.jojoimpl.stands.wired.ability;

import org.jetbrains.annotations.Nullable;

import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredPortalTargeting;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredPortalTargeting.Exit;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class WiredAmbushAbility extends WiredAbility {
    public WiredAmbushAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    @Override
    public ConditionCheck checkSpecificConditions(Power<?> power) {
        LivingEntity user = power.getUser();
        ConditionCheck check = checkBait(user);
        if (!check.isPositive()) return check;

        if (findWater(user) == null) return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.no_water"));
        if (WiredPortalTargeting.find(user, getBait(user), getHooked(user)) == null) return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.no_exit"));
        return ConditionCheck.POSITIVE;
    }

    @Override
    public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
        if (level.isClientSide()) return;

        Water water = findWater(user);
        Exit exit = WiredPortalTargeting.find(user, getBait(user), getHooked(user));
        if (water == null || exit == null || getHooks(user).size() >= maxHooks) return;

        if (exit.chest() != null) WiredPortalTargeting.animateChest(level, exit.chest(), true);
        WiredHookEntity hook = new WiredHookEntity(user, level);
        hook.ambush(exit.victim(), water.pos(), exit.pos());
        hook.openedChest = exit.chest();
        level.addFreshEntity(hook);
        useBucket(user, water);

        level.playSound(null, BlockPos.containing(water.pos()), SoundEvents.FISHING_BOBBER_SPLASH, user.getSoundSource(), 0.8F, 1.0F);
        level.playSound(null, BlockPos.containing(exit.pos()), SoundEvents.FISHING_BOBBER_RETRIEVE, user.getSoundSource(), 0.7F, 0.85F);
    }

    @Nullable
    private Water findWater(LivingEntity user) {
        Vec3 eye = user.getEyePosition();
        BlockHitResult hit = user.level().clip(new ClipContext(eye, eye.add(user.getLookAngle().scale(6)), ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, user));
        if (hit.getType() == HitResult.Type.BLOCK && isWater(user.level(), hit.getBlockPos())) {
            return new Water(Vec3.atCenterOf(hit.getBlockPos()).add(0, 1, 0), false);
        }
        return bucketWater(user);
    }
}
