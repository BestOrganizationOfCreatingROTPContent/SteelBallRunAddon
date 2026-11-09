package com.bocrc.ripples_balls.jojoimpl.spin.base_spin;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.abilities.*;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinUnlockableSkill;
import com.github.standobyte.jojo.init.power.ModStands;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPowerType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;

import static com.bocrc.ripples_balls.init.power.AddonPlayerPowers.PLAYER_POWERS;
import static com.bocrc.ripples_balls.init.power.AddonPlayerPowers.ABILITY_TYPES;

public class SpinPowerType extends PlayerPowerType<SpinData> {
    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> CHARGE_SPIN = ABILITY_TYPES.register(
            "charge_spin", key -> new AbilityType<>(key, ChargeSpinAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> GOLDEN_RECTANGLE = ABILITY_TYPES.register(
            "golden_rectangle", key -> new AbilityType<>(key, GoldenRectangleAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> SPIN_PUSH = ABILITY_TYPES.register(
            "spin_push", key -> new AbilityType<>(key, SpinPushAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> MOUNT_DASH = ABILITY_TYPES.register(
            "mount_dash", key -> new AbilityType<>(key, MountDashAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> THROW_BALL = ABILITY_TYPES.register(
            "throw_ball", key -> new AbilityType<>(key, BallThrowAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> THROW_PROJECTILE = ABILITY_TYPES.register(
            "throw_projectile", key -> new AbilityType<>(key, SpinningProjectileThrowAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> THROW_DISARMING_BALL = ABILITY_TYPES.register(
            "throw_disarming_ball", key -> new AbilityType<>(key, DisarmingThrowAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> THROW_SCANNING_BALL = ABILITY_TYPES.register(
            "throw_scanning_ball", key -> new AbilityType<>(key, VibrationSensingBallThrowAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> THROW_REDIRECTING_BALL = ABILITY_TYPES.register(
            "throw_redirecting_ball", key -> new AbilityType<>(key, RedirectingThrowAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> TIGHTEN_SKIN = ABILITY_TYPES.register(
            "tighten_skin", key -> new AbilityType<>(key, TightenSkinAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> BALL_BARRAGE = ABILITY_TYPES.register(
            "ball_barrage", key -> new AbilityType<>(key, BallBarrageAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> DROP_SHARD_SHOOTING_BALL = ABILITY_TYPES.register(
            "drop_shard_shooting_ball", key -> new AbilityType<>(key, DropShardShootingBallAbility::new));

    public static final DeferredHolder<AbilityType<?>, AbilityType<Ability>> OPTICAL_ILLUSIONS = ABILITY_TYPES.register(
            "optical_illusions", key -> new AbilityType<>(key, OpticalIllusionsAbility::new));


    // TODO spin mastery rebalance
    // TODO cooldowns

    public static final DeferredHolder<PlayerPowerType<?>, SpinPowerType> SPIN = PLAYER_POWERS.register(
            "spin", key -> new SpinPowerType(key, new MovesetBuilder()
                    .addSkill(new SpinUnlockableSkill("charge_spin").setIsStartingSkill())
                    .addSkill(new SpinUnlockableSkill("body_spin_charge").setPassive().prerequisiteSkill("charge_spin"))
                    .addSkill(new SpinUnlockableSkill("projectile_spin").prerequisiteSkill("charge_spin").withAbility("throw_ball").withAbility("throw_projectile"))
                    .addSkill(new SpinUnlockableSkill("spin_push").setSpinMasteryToUnlock(250).prerequisiteSkill("body_spin_charge"))
                    .addSkill(new SpinUnlockableSkill("spin_rotate_enemy").setSpinMasteryToUnlock(500).setPassive().prerequisiteSkill("spin_push"))
                    .addSkill(new SpinUnlockableSkill("throw_disarming_ball").setSpinMasteryToUnlock(250).prerequisiteSkill("projectile_spin").withAbility("throw_disarming_ball"))
                    .addSkill(new SpinUnlockableSkill("throw_redirecting_ball").setSpinMasteryToUnlock(250).prerequisiteSkill("throw_disarming_ball").withAbility("throw_redirecting_ball"))
                    .addSkill(new SpinUnlockableSkill("throw_scanning_ball").setSpinMasteryToUnlock(500).prerequisiteSkill("projectile_spin").withAbility("throw_scanning_ball"))
                    .addSkill(new SpinUnlockableSkill("optical_illusions").setSpinMasteryToUnlock(750).setPassive().prerequisiteSkill("throw_scanning_ball"))
                    .addSkill(new SpinUnlockableSkill("ball_creation").setSpinMasteryToUnlock(500).setPassive().prerequisiteSkill("projectile_spin").withAbility("ball_barrage", "drop_shard_shooting_ball"))
                    .addSkill(new SpinUnlockableSkill("tighten_skin").setSpinMasteryToUnlock(250).prerequisiteSkill("body_spin_charge").withAbility("tighten_skin"))
                    .addSkill(new SpinUnlockableSkill("bleeding_removal").setSpinMasteryToUnlock(250).setPassive().prerequisiteSkill("tighten_skin"))
                    .addSkill(new SpinUnlockableSkill("mount_dash").setSpinMasteryToUnlock(500).prerequisiteSkill("spin_push").withAbility("mount_dash"))
                    .addSkill(new SpinUnlockableSkill("golden_rectangle").setSpinMasteryToUnlock(1500).prerequisiteSkill("projectile_spin", "ball_creation", "bleeding_removal").withAbility("golden_rectangle"))
                    .addSkill(new SpinUnlockableSkill("unexpected_usages").setSpinMasteryToUnlock(250).setPassive().prerequisiteSkill("tighten_skin"))
                    .addSkill(new SpinUnlockableSkill("spin_leap").setPassive().prerequisiteSkill("mount_dash").setNotYetImplemented())
                    .addAbility("charge_spin", CHARGE_SPIN)
                    .addAbility("golden_rectangle", GOLDEN_RECTANGLE)
                    .addAbility("spin_push", SPIN_PUSH)
                    .addAbility("tighten_skin", TIGHTEN_SKIN)
                    .addAbility("throw_projectile", THROW_PROJECTILE)
                    .addAbility("throw_ball", THROW_BALL)
                    .addAbility("throw_disarming_ball", THROW_DISARMING_BALL)
                    .addAbility("throw_scanning_ball", THROW_SCANNING_BALL)
                    .addAbility("throw_redirecting_ball", THROW_REDIRECTING_BALL)
                    .addAbility("mount_dash", MOUNT_DASH)
                    .addAbility("ball_barrage", BALL_BARRAGE)
                    .addAbility("drop_shard_shooting_ball", DROP_SHARD_SHOOTING_BALL)
                    .addAbility("optical_illusions", OPTICAL_ILLUSIONS)
                    .makeControlScheme("keybinds")
                    .makeHotbar(1, InputKey.LMB, ModStands.SWITCH_SPECIAL)
                    .addToHotbar("throw_projectile", 1, InputMethod.CLICK)
                    .addToHotbar("spin_push", 1, InputMethod.CLICK)
                    .addToHotbar("throw_disarming_ball", 1, InputMethod.CLICK)
                    .addHotbarSlotVariation("throw_redirecting_ball", "throw_disarming_ball", InputKey.Modifier.CONTROL, InputMethod.CLICK)
                    .addToHotbar("throw_scanning_ball", 1, InputMethod.CLICK)
                    .addToHotbar("drop_shard_shooting_ball", 1, InputMethod.CLICK)
                    .addHotbarSlotVariation("ball_barrage", "drop_shard_shooting_ball", InputKey.Modifier.CONTROL, InputMethod.HOLD)
                    .bind("charge_spin", InputMethod.HOLD, InputKey.MMB)
                    .bind("golden_rectangle", InputMethod.CLICK, InputKey.MMB.withModifier(InputKey.Modifier.CONTROL))
                    .bind("tighten_skin", InputMethod.HOLD, InputKey.RMB)
                    .bind("optical_illusions", InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))
                    .bind("mount_dash", InputMethod.CLICK, InputKey.X)
                    .finalizeControlScheme()
            ));

    protected SpinPowerType(ResourceLocation registryKey, MovesetBuilder abilitySet) {
        super(registryKey, abilitySet);
    }

    @Override
    public SpinData newDataInstance() {
        return new SpinData();
    }
}