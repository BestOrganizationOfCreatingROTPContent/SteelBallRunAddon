package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.BNRWKPowerType;
import com.github.standobyte.jojo.init.power.ModStandAbilities;
import com.github.standobyte.jojo.init.power.ModStands;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import net.minecraft.resources.ResourceLocation;

public class StandInitBNRWK {
    public static BNRWKPowerType create(ResourceLocation id) {
        return new BNRWKPowerType(
                new StandStats.Builder()
                        .power(13)
                        .speed(9)
                        .range(7, 10)
                        .durability(13)
                        .precision(3)
                        .build(),

                new MovesetBuilder()
                        .addSkill(new StandUnlockableSkill("punch").setIsStartingSkill())
                        .addSkill(new StandUnlockableSkill("place_bomb").setIsStartingSkill())
                        .addSkill(new StandUnlockableSkill("place_item_bomb").setIsStartingSkill())
                        .addSkill(new StandUnlockableSkill("place_particle_bomb").setIsStartingSkill())
                        .addAbility("punch", ModStandAbilities.PUNCH)
                        .addAbility("punch2", ModStandAbilities.PUNCH, punch -> {
                            punch.setDefaultPhaseLength(ActionPhase.WINDUP, 5); }
                        )
                        .addAbility("place_bomb", AddonStandAbilities.BNRWK_BOMB)
                        .addAbility("place_item_bomb", AddonStandAbilities.BNRWK_ITEM_BOMB)
                        .addAbility("place_particle_bomb", AddonStandAbilities.BNRWK_PARTICLE_BOMB)
                        .addAbility("place_inventory_item_bomb", AddonStandAbilities.BNRWK_INVENTORY_ITEM_BOMB)
                        .makeControlScheme("hotbar")
                        .bind("punch", InputMethod.CLICK, InputKey.LMB)
                        .bind("place_bomb", InputMethod.CLICK, InputKey.RMB)
                        .bind("place_item_bomb", InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))
                        .bind("place_inventory_item_bomb", InputMethod.CLICK, InputKey.X)
                        .finalizeControlScheme()
                , id)
                .discTooltipWIP()
                .init(stand -> stand.discStoryPartPriority = 23);
    }
}
