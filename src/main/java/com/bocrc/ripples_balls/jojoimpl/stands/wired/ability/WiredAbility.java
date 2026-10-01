package com.bocrc.ripples_balls.jojoimpl.stands.wired.ability;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.condition.AbilityUsageContext;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class WiredAbility extends Ability {
    public record Water(Vec3 pos, boolean bucket) {}
    protected int maxHooks = 2;

    public WiredAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    @Override
    public ConditionCheck checkConditions(AbilityUsageContext context) {
        if (!(context.power instanceof StandPower stand) || !stand.isSummoned()) return ConditionCheck.NEGATIVE;
        return super.checkConditions(context);
    }

    protected ConditionCheck checkBait(LivingEntity user) {
        if (getBait(user).isEmpty()) return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.no_bait"));
        if (getHooks(user).size() >= maxHooks) return ConditionCheck.createNegative(Component.translatable("jojo_ripples.ability.wired.hooks_busy"));
        return ConditionCheck.POSITIVE;
    }

    protected List<WiredHookEntity> getHooks(LivingEntity user) {
        return user.level().getEntitiesOfClass(WiredHookEntity.class, user.getBoundingBox().inflate(96), hook -> hook.isAlive() && hook.getOwner() == user);
    }

    protected Set<Integer> getHooked(LivingEntity user) {
        Set<Integer> ids = new HashSet<>();
        for (WiredHookEntity hook : getHooks(user)) {
            if (hook.target != null) ids.add(hook.target.getId());
        }
        return ids;
    }

    protected ItemStack getBait(LivingEntity user) {
        ItemStack mainHand = user.getMainHandItem();
        if (!mainHand.isEmpty()) return mainHand;

        ItemStack offHand = user.getOffhandItem();
        return offHand.is(Items.WATER_BUCKET) ? ItemStack.EMPTY : offHand;
    }

    @Nullable
    protected Water bucketWater(LivingEntity user) {
        if (!user.getOffhandItem().is(Items.WATER_BUCKET)) return null;

        Vec3 look = user.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        if (flat.length() < 0.01) flat = Vec3.directionFromRotation(0, user.getYRot());
        return new Water(user.position().add(flat.normalize().scale(1.1)).add(0, 0.6, 0), true);
    }

    protected void useBucket(LivingEntity user, Water water) {
        if (!water.bucket() || !user.getOffhandItem().is(Items.WATER_BUCKET)) return;

        Vec3 pos = water.pos();
        if (user.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SPLASH, pos.x, pos.y, pos.z, 14, 0.25, 0.2, 0.25, 0);
            serverLevel.sendParticles(ParticleTypes.BUBBLE_POP, pos.x, pos.y, pos.z, 6, 0.2, 0.2, 0.2, 0);
        }
        user.level().playSound(null, BlockPos.containing(pos), SoundEvents.BUCKET_EMPTY, user.getSoundSource(), 0.8F, 1.0F);

        if (user instanceof Player player && player.getAbilities().instabuild) return;
        user.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BUCKET));
    }

    protected static boolean isWater(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(Blocks.WATER_CAULDRON) || level.getFluidState(pos).is(FluidTags.WATER);
    }
}
