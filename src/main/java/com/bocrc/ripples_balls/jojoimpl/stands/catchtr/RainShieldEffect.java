package com.bocrc.ripples_balls.jojoimpl.stands.catchtr;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class RainShieldEffect extends StandEffectInstance {

    public RainShieldEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
    }

    @Override
    protected void start() {

    }

    @Override
    protected void tick() {
        RipplesAddon.getLogger().debug("effect");
        if(userPower != null && getStandUser() != null){
            if(!level.isRainingAt(getStandUser().blockPosition())){
                this.remove();
            }
            userPower.consumeStamina(2,true);
            if(userPower.getStamina() < 2 || !level.isRainingAt(getStandUser().blockPosition()) || !userPower.isSummoned()){
                this.remove();
            }
        }
    }

    @Override
    protected void stop() {

    }

    @SubscribeEvent
    public static void onHurt(ProjectileImpactEvent event){
        RipplesAddon.getLogger().debug("is this happening?");
        HitResult result = event.getRayTraceResult();
        if (result.getType() == HitResult.Type.ENTITY){
            EntityHitResult entityHitResult = (EntityHitResult) result;
            if (entityHitResult.getEntity() instanceof LivingEntity performer){
                StandPower standPower = StandPower.get(performer);
                if(standPower != null && standPower.userStandEffects.getEffectsOfType(AddonStandAbilities.RAIN_SHIELDING.get()).findAny().isPresent()){
                    Projectile projectile = event.getProjectile();
                    if(projectile instanceof ModdedProjectileEntity projectileEntity){
                        if(projectileEntity.canBeDeflected(projectile) || (projectile instanceof SteelBallProjectile steelBallProjectile && steelBallProjectile.getSpinCharge()<20)){
                            projectileEntity.deflect(projectile.deflection(projectile),performer,projectile.getOwner(),(performer instanceof Player));
                            standPower.addExp(.2F);
                            standPower.consumeStamina(10,true);
                            event.setCanceled(true);
                        }
                    }else {
                        projectile.deflect(ProjectileDeflection.REVERSE, performer, projectile.getOwner(), (performer instanceof Player));
                        event.setCanceled(true);
                        standPower.addExp(.2F);
                        standPower.consumeStamina(10,true);
                    }
                }
            }
        }
    }

}
