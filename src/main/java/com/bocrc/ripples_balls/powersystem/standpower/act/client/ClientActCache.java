package com.bocrc.ripples_balls.powersystem.standpower.act.client;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public class ClientActCache {
    public static int act = -1;

    public static int clientAct() {
        if (act >= 0) return act;

        Player player = Minecraft.getInstance().player;
        if (player == null) return -1;

        StandPower standPower = StandPower.get(player);
        if (standPower == null || !(standPower.getPowerType() instanceof ActedStandType)) return -1;

        return ActDataStandEffect.currentAct(standPower);
    }
}
