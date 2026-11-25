package com.bocrc.ripples_balls.jojoimpl.stands.bnrwk;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.customobjects.explosion.CustomExplosion;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.util.functions.FriendlyFireCheck;
import com.github.standobyte.jojo.util.functions.JojoModUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Iterator;
import java.util.List;

public class BNRWKExplosion extends CustomExplosion {
    protected LivingEntity attacker;
    @Nullable protected StandEntity attackerAsStand;

    public BNRWKExplosion(Level pLevel, double pToBlowX, double pToBlowY, double pToBlowZ, float pRadius) {
        super(pLevel, pToBlowX, pToBlowY, pToBlowZ, pRadius);
    }

    public BNRWKExplosion(Level pLevel, LivingEntity attacker,
                               @Nullable DamageSource pDamageSource,
                               Vec3 pToBlow,
                               float pRadius, boolean pFire, Explosion.BlockInteraction pBlockInteraction) {
        super(pLevel, attacker,
                pDamageSource,
                pToBlow.x(), pToBlow.y(), pToBlow.z(),
                pRadius, pFire, pBlockInteraction,
                ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE);
        this.attacker = attacker;
        this.attackerAsStand = attacker instanceof StandEntity ? (StandEntity) attacker : null;
    }

    public float getKnockbackMultiplier(Entity entity) {
        return entity instanceof Player player && player.getAbilities().flying ? 0 : 0.25F;
    }

    @Override
    protected void filterEntities(List<Entity> entities) {
        Iterator<Entity> iter = entities.iterator();
        while (iter.hasNext()) {
            Entity entity = iter.next();
            if (!(entity instanceof LivingEntity && (attacker != null && FriendlyFireCheck.isAllowedToHurt(attacker, entity)) || entity instanceof PrimedTnt)) {
                iter.remove();
            }
        }
    }

    public float getEntityDamageAmount(Entity entity, double impact) {
        double diameter = radius() * 2;
        return (float)((impact * impact + impact) * diameter + 1.0);
    }

    @Override
    protected void explodeBlocks() {
        if (level.isClientSide()) return;
        super.explodeBlocks();
    }

    public static final ResourceLocation EXPLOSION_TYPE = RipplesAddon.resLoc("bnrwk_bomb");
    @Override
    public ResourceLocation getExplosionType() {
        return EXPLOSION_TYPE;
    }
}
