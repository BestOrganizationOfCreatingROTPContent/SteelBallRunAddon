package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.IronUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Mixin(Projectile.class)
public abstract class ProjectileMixin extends Entity {

    @Shadow
    @Nullable
    public abstract Entity getOwner();

    public ProjectileMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "getMovementToShoot", at = @At("RETURN"), cancellable = true)
    private void changeMovementSpeedAndInaccuracyWithSpinCharge(double x, double y, double z, float velocity, float inaccuracy, CallbackInfoReturnable<Vec3> cir) {
        if (this instanceof ItemSupplier projectileWithItem){
            ItemStack spinningItem = projectileWithItem.getItem();
            if (spinningItem.getItem() instanceof SteelBallItem || !spinningItem.has(AddonItemComponents.SPIN_CHARGE.get())) return;
            ItemSpinCharge spinCharge = spinningItem.get(AddonItemComponents.SPIN_CHARGE.get());
            velocity = velocity * (1 + (0.05f * spinCharge.getSpinCharge()));
            inaccuracy = inaccuracy * (0.05f * (spinCharge.getSpinCharge()));
            Vec3 result = (new Vec3(x, y, z)).normalize().add(this.random.triangle((double)0.0F, 0.0172275 * (double)inaccuracy), this.random.triangle((double)0.0F, 0.0172275 * (double)inaccuracy), this.random.triangle((double)0.0F, 0.0172275 * (double)inaccuracy)).scale((double)velocity);
            cir.setReturnValue(result);
        }
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void onHitEntity(EntityHitResult result, CallbackInfo ci) {
        IronUtil.addMagnetism(result.getEntity(), ((Projectile) (Object) this));
    }
}
