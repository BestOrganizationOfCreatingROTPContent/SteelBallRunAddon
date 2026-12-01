package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects;

import com.bocrc.ripples_balls.client.particle.AddonParticleUtil;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.particles.IronSandParticle;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.init.ModEntityAttributes;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandStatFormulas;
import com.github.standobyte.jojo.util.functions.MathUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Stream;

public class MagnetBindingEffect extends StandEffectInstance {
    public double safeDistance = 7.0;
    public double threshold = 3.0;

    public LivingEntity target;
    public LivingEntity chainedWith;
    private int _targetId = -1;
    private int _chainedWithId = -1;

    private static double DETAILING_LEVEL = 10d;

    private IronSandParticle[] particles;

    public MagnetBindingEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
    }

    public MagnetBindingEffect(LivingEntity target, LivingEntity chainedWith) {
        super(AddonStandEffects.EFFECT_MAGNET_BINDING.get());
        this.target = target;
        this.chainedWith = chainedWith;
    }

    /**
     * @see com.github.standobyte.jojo.powersystem.standpower.effect.UserStandEffects#getEffectsInRange
     */
    public static Stream<MagnetBindingEffect> getEffectsInRange(StandPower power, double range, LivingEntity user) {
        double rangeSqr = range * range;
        return power.userStandEffects.getEffectsOfType(AddonStandEffects.EFFECT_MAGNET_BINDING.get())
                .filter(effect -> {
                    return effect.target != null && effect.chainedWith != null &&
                            (effect.target.distanceToSqr(user) < rangeSqr || effect.chainedWith.distanceToSqr(user) < rangeSqr);
                });
    }

    private void createParticleConnection() {
        if (this.particles == null) this.particles = new IronSandParticle[(int)(Math.ceil(6 + Math.pow(safeDistance + threshold, 2)) * DETAILING_LEVEL)];
        for (int i = 0; i < particles.length; i++) {
            particles[i] = AddonParticleUtil.createIronSandParticle(Vec3.ZERO);
            particles[i].setRemovable(false);
        }
    }

    private void deleteParticleConnection() {
        if (this.particles == null) return;
        for (IronSandParticle particle : particles) {
            particle.setRemovable(true);
            particle.remove();
        }
        this.particles = null;
    }

    @Override
    protected void start() {
        if (level.isClientSide()) createParticleConnection();
    }

    private void updateParticleConnection(Vec3 start, Vec3 finish) {
        Vec3 between = start.vectorTo(finish);
        double stretchValue = Math.clamp(between.length()/(safeDistance + threshold), 1.0d, 2.0d);
        for (int i = 0; i < particles.length; i += 1) {
            particles[i].setVisible(i < between.length() * DETAILING_LEVEL / stretchValue);
            Vec3 offset = between.normalize().scale((double) i/DETAILING_LEVEL).scale(stretchValue);
            Vec3 particleOldPos = particles[i].getPos();
            Vec3 particleNewPos = start.add(offset);
            Vec3 delta = particleNewPos.subtract(particleOldPos);
            particles[i].move(delta.x(), delta.y(), delta.z());
        }
    }

    @Override
    protected void tick() {
        if (level.isClientSide()) {
            if (target == null || target.isRemoved())
                target = level.getEntity(_targetId) instanceof LivingEntity e ? e : null;
            if (chainedWith == null || chainedWith.isRemoved())
                chainedWith = level.getEntity(_chainedWithId) instanceof LivingEntity e ? e : null;
            if (chainedWith == null || target == null) return;

            updateParticleConnection(
                    target.position().add(0, target.getBbHeight() * 0.4f, 0),
                    chainedWith.position().add(0, target.getBbHeight() * 0.4f, 0));

        } else if (chainedWith == null || target == null || !chainedWith.isAlive() || !target.isAlive()) {
            remove();
            return;
        }
        if (userPower == null) return;

        // ставлю свои 0 на 100, что эта параша не будет крашить (в противном случае юзать AttributeUtil)
        double rangeEffective = getStandUser().getAttribute(ModEntityAttributes.STAND_EFFECTIVE_RANGE).getValue() * 3.0;
        double rangeMax = getStandUser().getAttribute(ModEntityAttributes.STAND_MAX_RANGE).getValue() * 3.0;
        double standStrength = getStandUser().getAttribute(ModEntityAttributes.STAND_STRENGTH).getValue() / 5.0;
        double distance = target.distanceTo(userPower.getUser());

        if (chainDistance() > rangeEffective || target.distanceTo(getStandUser()) > rangeMax) {
            remove();
            return;
        }

        double rangeFactor = StandStatFormulas.rangeStrengthFactor(rangeEffective, rangeMax, distance);
        if (startsResisting()) {
            double spaceLeft = chainDistance() - safeDistance;
            double leftRatio = spaceLeft / threshold;
            Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.4f, 0);
            Vec3 chainedWithPos = chainedWith.position().add(0, target.getBbHeight() * 0.4f, 0);
            Vec3 toChained = chainedWithPos.subtract(targetPos).normalize();


            Vec3 resistance = toChained.scale(Math.min(0.1 * Math.pow(leftRatio, 4), 0.4)).scale(standStrength * rangeFactor);
            if (chainedWith instanceof Mob mob && mob.isNoAi()) {
                TotBUtil.pushOnControllingSide(this.target, resistance);
            } else if (userPower.getSummonedStandEntity() != target) {
                double sizeRatio = this.chainedWith.getBoundingBox().getSize() / this.target.getBoundingBox().getSize();
                sizeRatio = sizeRatio == 1.0 ? 0.5 : sizeRatio;

                TotBUtil.pushOnControllingSide(this.target, resistance.scale(sizeRatio));
                if (userPower.getSummonedStandEntity() != chainedWith)
                    TotBUtil.pushOnControllingSide(this.chainedWith, resistance.reverse().scale(1 / sizeRatio));
            }
        }
        userPower.consumeStamina(0.5f, true);
        userPower.addExp(0.001f);
    }

    @Override
    protected void stop() {
        if (level.isClientSide()) {
             deleteParticleConnection();
        }
    }

    @Override
    public void writeAdditionalPacketData(FriendlyByteBuf buf, boolean sendingToUser) {
        super.writeAdditionalPacketData(buf, sendingToUser);
        buf.writeInt(target != null ? target.getId() : -1);
        buf.writeInt(chainedWith != null ? chainedWith.getId() : -1);
        buf.writeDouble(safeDistance);
        buf.writeDouble(threshold);
    }

    @Override
    public void readAdditionalPacketData(FriendlyByteBuf buf, boolean clientIsUser) {
        super.readAdditionalPacketData(buf, clientIsUser);
        _targetId = buf.readInt();
        _chainedWithId = buf.readInt();
        safeDistance = buf.readDouble();
        threshold = buf.readDouble();
    }

    public void setChainLength(double safeDistance, double threshold) {
        this.safeDistance = safeDistance;
        this.threshold = threshold;
    }

    public double chainDistance() {
        if (chainedWith == null || target == null) return 0.0;

        return MathUtil.getAABBDistance(chainedWith.getBoundingBox(), target.getBoundingBox());
    }

    public boolean startsResisting() {
        return chainDistance() > safeDistance;
    }
}
