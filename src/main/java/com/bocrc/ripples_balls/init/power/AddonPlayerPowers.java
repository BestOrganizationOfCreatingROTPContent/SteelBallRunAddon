package com.bocrc.ripples_balls.init.power;

import com.bocrc.ripples_balls.jojoimpl.spin.SpinPowerType;
import com.bocrc.ripples_balls.SteelBallRipplesAddon;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class AddonPlayerPowers {
    public static final DeferredRegister<PlayerPowerType<?>> PLAYER_POWERS = DeferredRegister.create(JojoRegistries.PLAYER_POWER_TYPES_REG, SteelBallRipplesAddon.MOD_ID);

    public static final Supplier<SpinPowerType> SPIN = SpinPowerType.SPIN;
}
