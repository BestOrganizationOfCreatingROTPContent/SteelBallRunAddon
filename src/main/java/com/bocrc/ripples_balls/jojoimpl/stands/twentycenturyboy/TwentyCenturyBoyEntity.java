package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy;

import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandOffsetFromUser;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TwentyCenturyBoyEntity extends StandEntity {
    public TwentyCenturyBoyEntity(EntityType<? extends StandEntity> type, Level level) {
        super(type, level);
        this.offsetFromUser = new StandOffsetFromUser(this, Vec3.ZERO, StandOffsetFromUser.Rotations.BODY);
    }

//    @Override
//    public void tick() {
//        super.tick();
//
//        LivingEntity user = getUser();
//        if (user != null && isFollowingUser()) {
//            Vec3 movement = user.getDeltaMovement();
//            user.setDeltaMovement(0, movement.y, 0);
//
//            if (movement.y > 0 && user.onGround()) {
//                user.setDeltaMovement(0, 0, 0);
//            }
//        }
//    }

    @Override
    public boolean isArmsOnlyMode() {
        return false;
    }

    @Override
    public void setManuallyControlled(boolean value) {
        if (value && getUser() != null) {
            getUser().sendSystemMessage(Component.translatable("ripples_sbr.msg.cant_control_stand"));
        } else {
            super.setManuallyControlled(false);
        }
    }
}
