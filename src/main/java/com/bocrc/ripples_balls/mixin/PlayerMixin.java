package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.ScaryMonstersHitboxPart;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity {
    @Unique
    private ScaryMonstersHitboxPart[] ripples_balls$dinoParts;

    protected PlayerMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ripples_balls$addDinoParts(Level level, BlockPos pos, float yRot, GameProfile gameProfile, CallbackInfo ci) {
        ripples_balls$dinoParts = ScaryMonstersHitboxPart.createParts((Player) (Object) this);
        setId(ENTITY_COUNTER.getAndAdd(ripples_balls$dinoParts.length + 1) + 1);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void ripples_balls$tickDinoParts(CallbackInfo ci) {
        ScaryMonstersHitboxPart.tickParts((Player) (Object) this, ripples_balls$dinoParts);
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (ripples_balls$dinoParts == null) return;
        for (int i = 0; i < ripples_balls$dinoParts.length; i++) {
            ripples_balls$dinoParts[i].setId(id + i + 1);
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return ripples_balls$dinoParts;
    }
}
