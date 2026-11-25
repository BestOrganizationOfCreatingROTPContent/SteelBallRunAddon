package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.EntityMagnetsEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.entity.SandProjectileEntity;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = ServerLevel.class, remap = true)
public abstract class ProjectileEffectAdderMixin {
    @ModifyVariable(method = "addFreshEntity", at = @At("HEAD"), argsOnly = true)
    public Entity addFreshEntity(Entity entity) {
        if (entity instanceof Projectile projectile) {
            Entity shooter = projectile.getOwner();
            if (shooter instanceof LivingEntity living) {
                StandPower stand = StandPower.get(living);
                if (stand != null && stand.getPowerType() == AddonStands.TOMB_OF_THE_BOOM.get()) {
                    boolean isEnabled = stand.getUser() instanceof Player p?
                            RipplesAddon.config.getPlayerBroadcast(p).totbMagnifyProjectiles.getAsBoolean(): true;
                    if (stand.getCurTypeData().isSkillUnlocked("projectile_magnets") && isEnabled &&
                            !(projectile instanceof SandProjectileEntity)) {
                        var effect = new EntityMagnetsEffect(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get());
                        stand.userStandEffects.addEffect(effect);
                        effect.setTargetEntity(projectile);
                        effect.withStand(stand);
                    }
                    if (stand.getCurTypeData().isSkillUnlocked("projectile_share_magnetism") &&
                            !(projectile instanceof SandProjectileEntity)) {
                        projectile.setData(AddonDataAttachmentTypes.PROJECTILE_SHARE_MAGNETISM, true);
                    }
                }
            }
        }
        return entity;
    }
}
