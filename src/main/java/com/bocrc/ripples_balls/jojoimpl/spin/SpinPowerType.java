package com.bocrc.ripples_balls.jojoimpl.spin;

import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.ability.controls.InputUseVanillaMapping;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerType;
import com.bocrc.ripples_balls.jojoimpl.spin.abilities.SpinBeatAbility;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;

import static com.bocrc.ripples_balls.init.power.AddonPlayerPowers.PLAYER_POWERS;
import static com.github.standobyte.jojo.core.JojoRegistries.ABILITY_TYPES;

public class SpinPowerType extends PlayerPowerType<SpinData> {
    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> SPIN_BEAT = ABILITY_TYPES.register(
            "spin_beat", key -> new AbilityType<>(key, SpinBeatAbility::new));

    public static final DeferredHolder<PlayerPowerType<?>, SpinPowerType> SPIN = PLAYER_POWERS.register(
            "spin", key -> new SpinPowerType(key, new MovesetBuilder()
                    .makeMovesetGroup("moveset_group.spin.combat", new InputUseVanillaMapping("jojo_ripples.key.non_stand_mode"))

                    .addAbility("spin_beat", SPIN_BEAT)
                    .withBind("moveset_group.spin.combat", InputMethod.CLICK, InputKey.LMB)
            ));

    protected SpinPowerType(ResourceLocation registryKey, MovesetBuilder abilitySet) {
        super(registryKey, abilitySet);
    }

    @Override
    public SpinData newDataInstance() {
        return new SpinData();
    }
}