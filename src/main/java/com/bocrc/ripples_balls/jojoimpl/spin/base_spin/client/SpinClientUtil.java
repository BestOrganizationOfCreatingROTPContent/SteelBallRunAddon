package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinPowerType;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import net.minecraft.client.Minecraft;

public class SpinClientUtil {
    public static SpinData spinData() {
        return Minecraft.getInstance().player == null ? null : PlayerPower.getPowerData(Minecraft.getInstance().player, AddonPlayerPowers.SPIN).orElse(null);
    }
    public static PlayerPower spinPower() {
        return Minecraft.getInstance().player == null || PlayerPower.get(Minecraft.getInstance().player).getPowerType() == AddonPlayerPowers.SPIN ? null : PlayerPower.get(Minecraft.getInstance().player);
    }
}
