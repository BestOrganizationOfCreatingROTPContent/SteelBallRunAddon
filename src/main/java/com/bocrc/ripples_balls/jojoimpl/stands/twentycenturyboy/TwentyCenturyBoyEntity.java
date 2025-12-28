package com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy;

import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class TwentyCenturyBoyEntity extends StandEntity {
    public TwentyCenturyBoyEntity(EntityType<? extends StandEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();

        // todo: redirect all damage
    }

    @Override
    public void updatePosition(LivingEntity user) {
        if (user != null) {
            Vec3 pos = offsetFromUser.getPosition(user);
            setPos(pos.x, pos.y, pos.z);
            copyStandUserRotation(user);
            copyPosition(user);
        }
        lookAtCurTarget(rotO);
    }

    @Override
    public void setManuallyControlled(boolean value) {
        userPower.getUser().sendSystemMessage(Component.literal("bla bla bla youcant do this"));
    }
}
