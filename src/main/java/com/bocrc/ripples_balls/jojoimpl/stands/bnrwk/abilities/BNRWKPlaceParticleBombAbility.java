package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.abilities;

import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BombUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client.BNRWKParticleAim;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class BNRWKPlaceParticleBombAbility extends StandEntityAbility {
    public BNRWKPlaceParticleBombAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId, BNRWKPlaceParticleBomb::new);
    }

    @Override
    public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
        if (isClientPlayer) {
            BNRWKParticleAim.writeAimedParticle(serverboundBuf, user);
        }
    }

    public static class BNRWKPlaceParticleBomb extends EntityActionInstance {
        private Vec3 particlePos;
        private Vec3 particleSpeed;

        public BNRWKPlaceParticleBomb(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void extraClientInput(FriendlyByteBuf input) {
            if (input == null || !input.isReadable() || !input.readBoolean()) return;
            particlePos = new Vec3(input.readDouble(), input.readDouble(), input.readDouble());
            particleSpeed = new Vec3(input.readDouble(), input.readDouble(), input.readDouble());
        }

        @Override
        public void actionPerformStart() {
            if (level().isClientSide() || particlePos == null) return;
            LivingEntity user = getPowerUser();
            if (user.position().distanceToSqr(particlePos) > 18 * 18) return;
            BombUtil.spawnFloatingBomb(level(), particlePos, particleSpeed, user, 40);
        }
    }
}
