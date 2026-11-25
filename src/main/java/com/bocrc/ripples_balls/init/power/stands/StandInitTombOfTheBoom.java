package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.TombOfTheBoomPowerType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

import static com.github.standobyte.jojo.init.power.ModStands.SWITCH_SPECIAL;
import static com.github.standobyte.jojo.init.power.ModStands.USE_SPECIAL;

public class StandInitTombOfTheBoom {
    @ApiStatus.Internal
    public static TombOfTheBoomPowerType create(ResourceLocation id) {
        return new TombOfTheBoomPowerType(
                new StandStats.Builder()
                        .power(5)
                        .speed(8)
                        .range(6.5, 10)
                        .durability(11)
                        .precision(8)
                        .build(),

                new MovesetBuilder()
                        .addAbility("magnify_particles", AddonStandAbilities.MAGNIFY_PARTICLES)
                        .addAbility("cancel_magnify_particles", AddonStandAbilities.CANCEL_MAGNIFY_PARTICLES)
                        .addAbility("magnet_binding", AddonStandAbilities.MAGNET_BINDING)
                        .addAbility("cancel_magnet_binding", AddonStandAbilities.CANCEL_MAGNET_BINDING)
                        .addAbility("entity_magnets", AddonStandAbilities.ENTITY_MAGNETS)
                        .addAbility("cancel_entity_magnets", AddonStandAbilities.CANCEL_ENTITY_MAGNETS)
                        .addAbility("sand_projectiles", AddonStandAbilities.SAND_PROJECTILES)
                        .addAbility("disguise", AddonStandAbilities.DISGUISE)
                        .addAbility("chase_target", AddonStandAbilities.CHASE_TARGET)
                        .addAbility("blademail", AddonStandAbilities.BLADEMAIL)
                        .addAbility("absorb_iron", AddonStandAbilities.ABSORB_IRON)
                        .addAbility("absorb_iron_from_item", AddonStandAbilities.ABSORB_IRON_FROM_ITEM)

                        .makeControlScheme("hotbar")
                        .bind("absorb_iron", InputMethod.HOLD, InputKey.LMB)

                        .bind("absorb_iron_from_item", InputMethod.HOLD, InputKey.I)

                        .makeHotbar(0, USE_SPECIAL, SWITCH_SPECIAL)
                        .addToHotbar("magnify_particles", 0, InputMethod.CLICK)
                        .addHotbarSlotVariation("cancel_magnify_particles", "magnify_particles", InputKey.Modifier.CONTROL, InputMethod.CLICK)
                        .addToHotbar("magnet_binding", 0, InputMethod.CLICK)
                        .addHotbarSlotVariation("cancel_magnet_binding", "magnet_binding", InputKey.Modifier.CONTROL, InputMethod.CLICK)
                        .addToHotbar("entity_magnets", 0, InputMethod.CLICK)
                        .addHotbarSlotVariation("cancel_entity_magnets", "entity_magnets", InputKey.Modifier.CONTROL, InputMethod.CLICK)
                        .addToHotbar("sand_projectiles", 0, InputMethod.CLICK)
                        .addToHotbar("disguise", 0, InputMethod.CLICK)
                        .addToHotbar("chase_target", 0, InputMethod.CLICK)
                        .addToHotbar("blademail", 0, InputMethod.CLICK)
                        .finalizeControlScheme()

                        .addSkill(StandUnlockableSkill.unlockableAbility("absorb_iron", 30))
                        .addSkill(StandUnlockableSkill.unlockableAbility("absorb_iron_from_item", 0).prerequisiteSkill("absorb_iron"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("magnify_particles", 75).withAbility("cancel_magnify_particles"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("magnet_binding", 70).withAbility("cancel_magnet_binding"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("chase_target", 60).prerequisiteSkill("magnet_binding"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("entity_magnets", 90).withAbility("cancel_entity_magnets"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("projectile_magnets", 45).prerequisiteSkill("entity_magnets"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("projectile_share_magnetism", 100).prerequisiteSkill("entity_magnets"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("sand_projectiles", 60).prerequisiteSkill("entity_magnets"))
                        .addSkill(StandUnlockableSkill.unlockableAbility("disguise", 50))
                        .addSkill(StandUnlockableSkill.unlockableAbility("blademail", 70))
                        .addSkill(new StandUnlockableSkill("item_use").setIsStartingSkill())
                        .addHumanoidStandStuff()
                , id)
                .standDimensions(0.466f, 1.4f)
                .init(stand -> stand.discStoryPartPriority = 15);
    }
}
