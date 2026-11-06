package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects;

import com.bocrc.ripples_balls.init.power.AddonCustomEffects;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffect;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectsClass;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectsMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.Optional;

@EventBusSubscriber
public class SpinRotatedCustomEffect extends EntityCustomEffect {
    public float yaw;

    public SpinRotatedCustomEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
    }

    public SpinRotatedCustomEffect() {
        super(AddonCustomEffects.SPIN_ROTATED.get());
    }

    @Override
    protected void start() {
    }

    @Override
    protected void tick() {
        if (tickCount > 30) {
            remove();
        }
    }

    @Override
    protected void stop() {
    }

    @Override
    protected void writeAdditionalSaveData(CompoundTag nbt, HolderLookup.Provider registries) {
        nbt.putFloat("Yaw", yaw);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt, HolderLookup.Provider registries) {
        yaw = nbt.getFloat("Yaw");
    }

    public static void spinRotate(LivingEntity entity, float yaw) {
        entity.setYRot(yaw);
        entity.setYHeadRot(yaw);
        entity.setYBodyRot(yaw);
        if (entity instanceof ServerPlayer player) {
            player.connection.teleport(player.getX(), player.getY(), player.getZ(), yaw, player.getXRot(), EnumSet.of(RelativeMovement.X, RelativeMovement.Y, RelativeMovement.Z, RelativeMovement.X_ROT));
            return;
        }
        if (entity instanceof Mob) {
            SpinRotatedCustomEffect effect = getSpinRotatedEffect(entity, true);
            effect.yaw = yaw;
            effect.tickCount = 0;
        }
    }

    @SubscribeEvent
    public static void addSpinRotatedGoal(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob) {
            mob.goalSelector.addGoal(-1, new SpinRotatedGoal(mob));
        }
    }

    @Nullable
    public static SpinRotatedCustomEffect getSpinRotatedEffect(LivingEntity entity, boolean createIfAbsent) {
        // closed beta: getCustomEffects was renamed to EntityCustomEffectsClass.getCustomNonStandEffects(entity, createIfAbsent)
        // FIXME this line is what crashes addon on the closed beta (NoSuchMethodError)
        EntityCustomEffectsMap<EntityCustomEffect> effects = EntityCustomEffectsClass.getCustomEffects(entity, createIfAbsent);
        if (effects != null) {
            Optional<SpinRotatedCustomEffect> existing = effects.getEffects().stream()
                    .filter(effect -> effect.is(AddonCustomEffects.SPIN_ROTATED) && !effect.isStopped())
                    .map(effect -> (SpinRotatedCustomEffect) effect)
                    .findAny();
            if (existing.isPresent()) return existing.get();

            if (createIfAbsent) {
                SpinRotatedCustomEffect newEffect = new SpinRotatedCustomEffect();
                effects.addEffect(newEffect);
                return newEffect;
            }
        }

        return null;
    }

    public static class SpinRotatedGoal extends Goal {
        private final Mob _mob;
        private SpinRotatedCustomEffect _effect;

        public SpinRotatedGoal(Mob mob) {
            this._mob = mob;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            _effect = getSpinRotatedEffect(_mob, false);
            return _effect != null;
        }

        @Override
        public boolean canContinueToUse() {
            return !_effect.isStopped();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            _mob.getNavigation().stop();
        }

        @Override
        public void tick() {
            _mob.setYRot(_effect.yaw);
            _mob.setYHeadRot(_effect.yaw);
            _mob.setYBodyRot(_effect.yaw);
            Vec3 look = Vec3.directionFromRotation(0, _effect.yaw);
            _mob.getLookControl().setLookAt(_mob.getX() + look.x * 8, _mob.getEyeY(), _mob.getZ() + look.z * 8);
        }

        @Override
        public void stop() {
            _effect = null;
        }
    }
}
