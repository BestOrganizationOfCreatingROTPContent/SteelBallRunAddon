package com.bocrc.ripples_balls.jojoimpl.devil_palm;

import com.bocrc.ripples_balls.entity.structure.StructureEntity;
import com.bocrc.ripples_balls.item.CorpsePartItem;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DevilPalmEntity extends StructureEntity {
    public static final double RADIUS = 16;
    public static final int DEPTH = 2;
    private static final float REWARD_EXP = 100;
    private static final int DESPAWN_TICKS = 100;

    private final Set<UUID> rewarded = new HashSet<>();
    private int despawnTimer = -1;

    public DevilPalmEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    public boolean isInside(Entity entity) {
        double dx = entity.getX() - getX();
        double dz = entity.getZ() - getZ();
        return dx * dx + dz * dz <= RADIUS * RADIUS && Math.abs(entity.getY() - getY()) <= RADIUS;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;

        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || !player.isAlive() || !isInside(player) || !rewarded.add(player.getUUID()))
                continue;
            reward(player);
            if (despawnTimer < 0) {
				despawnTimer = DESPAWN_TICKS;
			}
        }
        if (despawnTimer >= 0 && --despawnTimer < 0) {
	        discard();
		}
    }

    private void reward(ServerPlayer player) {
        StandPower power = StandPower.get(player);
        if (power == null) return;
        if (power.hasPower()) {
            power.addExp(REWARD_EXP);
            player.displayClientMessage(Component.literal("the Devil's Palm made your stand stronger"), true);
            return;
        }
        StandType stand = CorpsePartItem.pickStandToGive(player, null);
        if (stand == null) return;
        power.setStand(stand);
        player.displayClientMessage(Component.literal("the Devil's Palm awakened something in you"), true);
    }
}
