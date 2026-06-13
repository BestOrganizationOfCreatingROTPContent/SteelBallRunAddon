package com.bocrc.ripples_balls.jojoimpl.spin;

import com.bocrc.ripples_balls.jojoimpl.spin.abilities.BallThrowAbility;
import com.bocrc.ripples_balls.jojoimpl.spin.abilities.ChargeSpinAbility;
import com.bocrc.ripples_balls.jojoimpl.spin.abilities.MountDashAbility;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.controls.InputUseVanillaMapping;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;

import static com.bocrc.ripples_balls.init.power.AddonPlayerPowers.PLAYER_POWERS;
import static com.github.standobyte.jojo.core.JojoRegistries.ABILITY_TYPES;

public class SpinPowerType extends PlayerPowerType<SpinData> {
    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> CHARGE_SPIN = ABILITY_TYPES.register(
            "charge_spin", key -> new AbilityType<>(key, ChargeSpinAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> MOUNT_DASH = ABILITY_TYPES.register(
            "mount_dash", key -> new AbilityType<>(key, MountDashAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> THROW_BALL = ABILITY_TYPES.register(
            "throw_ball", key -> new AbilityType<>(key, BallThrowAbility::new));


    public static final DeferredHolder<PlayerPowerType<?>, SpinPowerType> SPIN = PLAYER_POWERS.register(
            "spin", key -> new SpinPowerType(key, new MovesetBuilder()
                    .makeMovesetGroup("moveset_group.spin.combat", new InputUseVanillaMapping("jojo_ripples.key.non_stand_mode"))

                    .addAbility("charge_spin", CHARGE_SPIN)
                    .withBind("moveset_group.spin.combat", InputMethod.HOLD, InputKey.RMB)

                    .addAbility("throw_ball", THROW_BALL)
                    .withBind("moveset_group.spin.combat", InputMethod.CLICK, InputKey.LMB)

                    .addAbility("mount_dash", MOUNT_DASH)
                    .withBind("moveset_group.spin.combat", InputMethod.CLICK, InputKey.X)
            ));

    protected SpinPowerType(ResourceLocation registryKey, MovesetBuilder abilitySet) {
        super(registryKey, abilitySet);
    }

    @Override
    public SpinData newDataInstance() {
        return new SpinData();
    }
}