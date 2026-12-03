package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities.ChaseEntityAbility;
import com.bocrc.ripples_balls.powersystem.standpower.type.TombOfTheBoomPowerType;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.sprites.AbilityIconSprites;
import com.github.standobyte.jojo.client.ui.skill_tree.StandSkillIconRenderer;
import com.github.standobyte.jojo.client.ui.utils.Orientation;
import com.github.standobyte.jojo.init.power.ModStandAbilities;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import com.github.standobyte.jojo.powersystem.unlockableskill.UnlockableSkill;
import net.minecraft.client.gui.GuiGraphics;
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
                        //.addAbility("sand_projectiles", AddonStandAbilities.SAND_PROJECTILES)
                        .addAbility("disguise", AddonStandAbilities.DISGUISE)
                        .addAbility("chase_target", AddonStandAbilities.CHASE_TARGET)
                        .addAbility("blademail", AddonStandAbilities.BLADEMAIL)
                        .addAbility("absorb_iron", AddonStandAbilities.ABSORB_IRON)
                        .addAbility("absorb_iron_from_item", AddonStandAbilities.ABSORB_IRON_FROM_ITEM)
                        .addAbility("guard", AddonStandAbilities.TOTB_GUARD)
                        .addAbility("guard_disassemble", AddonStandAbilities.GUARD_DISASSEMBLE)

                        .makeControlScheme("hotbar")
                        .bind("absorb_iron", InputMethod.HOLD, InputKey.LMB)
                        .bind("guard", InputMethod.CLICK, InputKey.MMB)
                        .bind("guard_disassemble", InputMethod.CLICK, InputKey.MMB.withModifier(InputKey.Modifier.CONTROL))

                        .bind("absorb_iron_from_item", InputMethod.HOLD, InputKey.I)

                        .makeHotbar(0, USE_SPECIAL, SWITCH_SPECIAL)
                        .addToHotbar("magnify_particles", 0, InputMethod.CLICK)
                        .addHotbarSlotVariation("cancel_magnify_particles", "magnify_particles", InputKey.Modifier.CONTROL, InputMethod.CLICK)
                        .addToHotbar("magnet_binding", 0, InputMethod.CLICK)
                        .addHotbarSlotVariation("cancel_magnet_binding", "magnet_binding", InputKey.Modifier.CONTROL, InputMethod.CLICK)
                        .addToHotbar("entity_magnets", 0, InputMethod.CLICK)
                        .addHotbarSlotVariation("cancel_entity_magnets", "entity_magnets", InputKey.Modifier.CONTROL, InputMethod.CLICK)
                        //.addToHotbar("sand_projectiles", 0, InputMethod.CLICK)
                        .addToHotbar("disguise", 0, InputMethod.CLICK)
                        .addToHotbar("chase_target", 0, InputMethod.CLICK)
                        .addToHotbar("blademail", 0, InputMethod.CLICK)
                    .finalizeControlScheme()

                    .addSkill(StandUnlockableSkill.startingAbility("absorb_iron"))
                    .addSkill(StandUnlockableSkill.unlockableAbility("absorb_iron_from_item", 15).prerequisiteSkill("absorb_iron"))
                    .addSkill(StandUnlockableSkill.unlockableAbility("magnify_particles", 35).withAbility("cancel_magnify_particles"))
                    .addSkill(StandUnlockableSkill.unlockableAbility("magnet_binding", 60).withAbility("cancel_magnet_binding"))
                    .addSkill(StandUnlockableSkill.unlockableAbility("chase_target", 30).prerequisiteSkill("magnet_binding").withIconRender(new StandSkillIconRenderer() {
                        @Override
                        public void drawSkillIcon(UnlockableSkill skill, AbilityIconSprites abilityIconSprites, StandSkin standSkin,
                                                  GuiGraphics guiGraphics, int x, int y, boolean drawAsSilhouette) {
                            ChaseEntityAbility.cl_renderStand(standSkin, ClientProxy.getClientPlayer(), guiGraphics, x, y,
                                    StandSkillIconRenderer.skillSpriteColor(drawAsSilhouette));
                            StandSkillIconRenderer.super.drawSkillIcon(skill, abilityIconSprites, standSkin, guiGraphics, x, y, drawAsSilhouette);
                        }
                    }))
                    .addSkill(StandUnlockableSkill.unlockableAbility("entity_magnets", 70).withAbility("cancel_entity_magnets"))
                    .addSkill(StandUnlockableSkill.unlockableAbility("projectile_magnets", 35).prerequisiteSkill("entity_magnets"))
                    .addSkill(StandUnlockableSkill.unlockableAbility("projectile_share_magnetism", 45).prerequisiteSkill("entity_magnets"))
                    //.addSkill(StandUnlockableSkill.unlockableAbility("sand_projectiles", 30).prerequisiteSkill("entity_magnets"))
                    .addSkill(StandUnlockableSkill.unlockableAbility("disguise", 25))
                    .addSkill(StandUnlockableSkill.unlockableAbility("blademail", 50))
                    .addSkill(new StandUnlockableSkill("guard").setIsStartingSkill())
                    .addSkill(StandUnlockableSkill.unlockableAbility("guard_disassemble", 40).prerequisiteSkill("guard"))
                    .addSkill(new StandUnlockableSkill("item_use").setIsStartingSkill())
                    .addHumanoidStandStuff()
                .generateSkillTreeUI(layout -> {
                    layout.setPosition("absorb_iron", 27, 55);
                    layout.setPosition("absorb_iron_from_item", 40, 89);
                    layout.setConnectivityDirection("absorb_iron", "absorb_iron_from_item", Orientation.VERTICAL);
                    layout.setPosition("entity_magnets", 100, 72);
                    layout.setPosition("projectile_magnets", 82, 124);
                    layout.setPosition("projectile_share_magnetism", 118, 124);
                    //layout.setPosition("sand_projectiles", 126, 124);
                    layout.setConnectivityDirection("entity_magnets", "projectile_magnets", Orientation.VERTICAL);
                    layout.setConnectivityDirection("entity_magnets", "projectile_share_magnetism", Orientation.VERTICAL);
                    layout.setConnectivityDirection("entity_magnets", "sand_projectiles", Orientation.VERTICAL);
                    layout.setPosition("magnet_binding", 173, 58);
                    layout.setPosition("chase_target", 160, 89);
                    layout.setConnectivityDirection("magnet_binding", "chase_target", Orientation.VERTICAL);
                    layout.setPosition("magnify_particles", 160, 124);
                    layout.setPosition("blademail", 40, 124);
                    layout.setPosition("disguise", 100, 160);
                    layout.setPosition("guard", 82, 42);
                    layout.setPosition("guard_disassemble", 118, 42);
                    layout.setConnectivityDirection("guard", "guard_disassemble", Orientation.HORIZONTAL);
                }, true ) // <- left it in case you want to see how to hot-swap a layout
                , id)
                .standDimensions(0.466f, 1.4f)
                .init(stand -> stand.discStoryPartPriority = 15);
    }
}
