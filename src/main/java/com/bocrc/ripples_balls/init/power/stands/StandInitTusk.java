package com.bocrc.ripples_balls.init.power.stands;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.power.AddonStandAbilities;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.sprites.AbilityIconSprites;
import com.github.standobyte.jojo.client.ui.skill_tree.StandSkillIconRenderer;
import com.github.standobyte.jojo.client.ui.utils.Orientation;
import com.github.standobyte.jojo.init.power.ModStands;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.ability.controls.InputKey;
import com.github.standobyte.jojo.powersystem.ability.controls.InputMethod;
import com.github.standobyte.jojo.powersystem.standpower.StandInstance;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import com.github.standobyte.jojo.powersystem.unlockableskill.UnlockableSkill;
import com.github.standobyte.jojo.client.ui.utils.GuiIcon;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public class StandInitTusk {
    public static TuskPowerType create(ResourceLocation id) {
        return new TuskPowerType(
                new StandStats[]{
                new StandStats.Builder()
                        .power(3)
                        .speed(3)
                        .range(2, 2)
                        .durability(12)
                        .precision(3)
                        .build(),
                new StandStats.Builder()
                        .power(5)
                        .speed(5)
                        .range(5, 7)
                        .durability(10)
                        .precision(8)
                        .build(),
                new StandStats.Builder()
                        .power(7)
                        .speed(7)
                        .range(5, 7)
                        .durability(7)
                        .precision(10)
                        .build(),
                new StandStats.Builder()
                        .power(18.5)
                        .speed(14)
                        .range(8, 12)
                        .durability(16)
                        .precision(13)
                        .build()
                },
                new MovesetBuilder()
                .addAbility("shoot_nail", AddonStandAbilities.SHOOT_NAIL)
                .addAbility("charge_nail_spin", AddonStandAbilities.CHARGE_NAIL_SPIN)
                .addAbility("golden_rectangle", AddonStandAbilities.GOLDEN_RECTANGLE)
                .addAbility("shoot_yourself", AddonStandAbilities.SHOOT_YOURSELF)
                .addAbility("nail_scratch", AddonStandAbilities.NAIL_SCRATCH)
                .addAbility("nail_barrage", AddonStandAbilities.NAIL_BARRAGE)
                .addAbility("create_wormhole", AddonStandAbilities.CREATE_WORMHOLE)
                .addAbility("arm_wormhole", AddonStandAbilities.ARM_WORMHOLE)
                .addAbility("head_wormhole", AddonStandAbilities.HEAD_WORMHOLE)
                .addAbility("infinite_rotation_nail", AddonStandAbilities.INFINITE_ROTATION_NAIL)
                .addAbility("infinite_rotation_barrage", AddonStandAbilities.INFINITE_ROTATION_BARRAGE)
                .addAbility("space_distortion", AddonStandAbilities.SPACE_DISTORTION)
                .addAbility("punch", AddonStandAbilities.TUSK_PUNCH)
                .addAbility("punch2", AddonStandAbilities.TUSK_PUNCH)
                .addAbility("punch3", AddonStandAbilities.TUSK_PUNCH)
                .addAbility("barrage", AddonStandAbilities.TUSK_BARRAGE)
                .addAbility("heavy_punch", AddonStandAbilities.TUSK_HEAVY_PUNCH)
                .addAbility("heavy_charged", AddonStandAbilities.TUSK_HEAVY_CHARGED)
                .addAbility("finisher", AddonStandAbilities.TUSK_HEAVY_PUNCH, punch -> {
                    punch.initIsFinisher();
                })
                .addAbility("block_toss", AddonStandAbilities.TUSK_BLOCK_TOSS)
                .addAbility("manual_control", AddonStandAbilities.TUSK_MANUAL_CONTROL)
                .addAbility("act4_mode", AddonStandAbilities.ACT4_MODE)
                .addAbility("guard", AddonStandAbilities.TUSK_GUARD)
                .addAbility("grab", AddonStandAbilities.TUSK_GRAB)
                .addAbility("grab_punch", AddonStandAbilities.TUSK_PUNCH, punch -> {
                    punch.initIsGrabVariation();
                })
                .addAbility("grab_barrage", AddonStandAbilities.TUSK_BARRAGE, punch -> {
                    punch.initIsGrabVariation();
                })
                .addAbility("grab_heavy_punch", AddonStandAbilities.TUSK_HEAVY_PUNCH, punch -> {
                    punch.initIsGrabVariation();
                })
                .addAbility("grab_finisher", AddonStandAbilities.TUSK_HEAVY_PUNCH, punch -> {
                    punch.initIsGrabVariation();
                    punch.initIsFinisher("grab_heavy_punch");
                })
                .addAbility("act_1", AddonStandAbilities.SELECT_ACT_1)
                .addAbility("act_2", AddonStandAbilities.SELECT_ACT_2)
                .addAbility("act_3", AddonStandAbilities.SELECT_ACT_3)
                .addAbility("act_4", AddonStandAbilities.SELECT_ACT_4)

                .makeControlScheme("hotbar")
                .bind("shoot_nail", InputMethod.CLICK, InputKey.RMB)
                .bind("charge_nail_spin", InputMethod.HOLD, InputKey.RMB)
                .bind("golden_rectangle", InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))
                .bind("nail_scratch", InputMethod.CLICK, InputKey.LMB)
                .bind("nail_barrage", InputMethod.HOLD, InputKey.LMB)
                .bind("punch", InputMethod.CLICK, InputKey.LMB)
                .bind("barrage", InputMethod.HOLD, InputKey.LMB)
                .bind("heavy_punch", InputMethod.CLICK, InputKey.RMB)
                .bind("heavy_charged", InputMethod.HOLD, InputKey.RMB)
                .bind("guard", InputMethod.CLICK, InputKey.MMB)
                .bind("grab", InputMethod.CLICK, InputKey.RMB.withModifier(InputKey.Modifier.CONTROL))
                .bind("block_toss", InputMethod.HOLD, InputKey.LMB)
//                .bind("guard", InputMethod.CLICK, InputKey.MMB)
                .bind("act4_mode", InputMethod.CLICK, InputKey.MMB.withModifier(InputKey.Modifier.CONTROL))

                // Act 2
                .makeHotbar(1, ModStands.USE_SPECIAL, ModStands.SWITCH_SPECIAL)
                .addToHotbar("shoot_yourself", 1, InputMethod.CLICK)

                // Act 3
                .makeHotbar(2, ModStands.USE_SPECIAL, ModStands.SWITCH_SPECIAL)
                .addToHotbar("create_wormhole", 2, InputMethod.CLICK)
                .addToHotbar("arm_wormhole", 2, InputMethod.CLICK)
                .addToHotbar("head_wormhole", 2, InputMethod.CLICK)

                // Act 4
                .makeHotbar(3, ModStands.USE_SPECIAL, ModStands.SWITCH_SPECIAL)
                .addToHotbar("infinite_rotation_nail", 3, InputMethod.CLICK)
                .addToHotbar("space_distortion", 3, InputMethod.CLICK)
                .finalizeControlScheme()
                // Act 1
                .addSkill(StandUnlockableSkill.startingAbility("act_1"))
                .addSkill(StandUnlockableSkill.startingAbility("charge_nail_spin").prerequisiteSkill("act_1"))
                .addSkill(StandUnlockableSkill.startingAbility("shoot_nail").prerequisiteSkill("act_1"))
                .addSkill(StandUnlockableSkill.startingAbility("nail_scratch").prerequisiteSkill("act_1", "charge_nail_spin"))
                .addSkill(StandUnlockableSkill.startingAbility("nail_barrage").prerequisiteSkill("act_1", "charge_nail_spin", "nail_scratch"))

                // Act 2
                .addSkill(StandUnlockableSkill.unlockableAbility("act_2", 75).prerequisiteSkill("act_1"))
                .addSkill(StandUnlockableSkill.unlockableAbility("golden_rectangle", 50).prerequisiteSkill("act_2", "charge_nail_spin"))
                .addSkill(StandUnlockableSkill.unlockableAbility("voids", 100).prerequisiteSkill("golden_rectangle", "act_2"))

                // Act 3
                .addSkill(StandUnlockableSkill.unlockableAbility("act_3", 100).prerequisiteSkill("act_1","act_2", "golden_rectangle", "voids"))
                .addSkill(StandUnlockableSkill.unlockableAbility("create_wormhole", 75).prerequisiteSkill("act_3", "golden_rectangle", "voids"))
                .addSkill(StandUnlockableSkill.unlockableAbility("arm_wormhole", 50).prerequisiteSkill("create_wormhole", "act_3"))
                .addSkill(StandUnlockableSkill.unlockableAbility("head_wormhole", 50).prerequisiteSkill("create_wormhole", "act_3"))

                // Act 4
                .addSkill(StandUnlockableSkill.unlockableAbility("act_4", 350).prerequisiteSkill("act_1","act_2", "act_3", "create_wormhole"))
                .addSkill(StandUnlockableSkill.unlockableAbility("infinite_rotation_nail", 250).prerequisiteSkill("act_4", "create_wormhole", "golden_rectangle", "charge_nail_spin"))
                .addSkill(StandUnlockableSkill.unlockableAbility("space_distortion", 150).prerequisiteSkill("infinite_rotation_nail"))
                .addSkill(StandUnlockableSkill.unlockableAbility("punch", 0).prerequisiteSkill("act_4"))
                .addSkill(StandUnlockableSkill.unlockableAbility("barrage", 0).prerequisiteSkill("punch"))
                .addSkill(StandUnlockableSkill.unlockableAbility("heavy_punch", 0).prerequisiteSkill("barrage"))
                .addSkill(StandUnlockableSkill.unlockableAbility("heavy_charged", 0).prerequisiteSkill("heavy_punch"))
                .addSkill(StandUnlockableSkill.unlockableAbility("finisher", 0).prerequisiteSkill("heavy_charged"))
                .addSkill(StandUnlockableSkill.unlockableAbility("grab", 0).prerequisiteSkill("finisher"))
                .addSkill(StandUnlockableSkill.unlockableAbility("guard", 0).prerequisiteSkill("grab"))
                .addSkill(StandUnlockableSkill.unlockableAbility("item_use", 0).prerequisiteSkill("guard"))
                .addSkill(StandUnlockableSkill.unlockableAbility("block_toss", 0).prerequisiteSkill("item_use"))
                .addSkill(new StandUnlockableSkill("manual_control") {
                    @Override
                    public MutableComponent getSkillControlsHint(StandInstance standWithSkin) {
                        return Component.keybind("jojo_ripples.key.stand_remote_control");
                    }
                }.withAbility("manual_control").prerequisiteSkill("block_toss")
                .withIconRender(new StandSkillIconRenderer() {
                    @Override
                    public void drawSkillIcon(UnlockableSkill skill, AbilityIconSprites abilityIconSprites, StandSkin standSkin,
                            GuiGraphics guiGraphics, int x, int y, boolean drawAsSilhouette) {
                        int color = StandSkillIconRenderer.skillSpriteColor(drawAsSilhouette);
                        PoseStack poseStack = guiGraphics.pose();
                        guiGraphics.enableScissor(x, y, x + 16, y + 16);
                        poseStack.pushPose();
                        poseStack.scale(0.5F, 0.5F, 1);
                        poseStack.translate(x, y, 0);
                        RenderSystem.enableBlend();
                        RenderSystem.defaultBlendFunc();
                        ClientUtil.renderEntityFace(poseStack, x + 16, y, ClientProxy.getClientPlayer(), drawAsSilhouette ? color : ARGB32.multiply(color, 0x60FFFFFF), false);
                        poseStack.popPose();
                        GuiIcon standIcon = standSkin.getStandIcon();
                        GuiIcon act4Icon = new GuiIcon(standSkin.getTexture(standSkin.standTypeId.withPath("textures/ability/act_4.png"), standIcon.file), 16, 16);
                        RenderSystem.enableBlend();
                        RenderSystem.defaultBlendFunc();
                        act4Icon.render(poseStack, x - 2, y, color);
                        RenderSystem.disableBlend();
                        guiGraphics.disableScissor();
                    }
                }))
                .addSkill(StandUnlockableSkill.unlockableAbility("leap", 0).prerequisiteSkill("manual_control").setNotYetImplemented())
                .addSkill(StandUnlockableSkill.unlockableAbility("ledge_grab", 0).prerequisiteSkill("leap").setNotYetImplemented())

                // 200x200, skill box 26х26, for default abilities 26 + 10 and for humanoid skills 26 + 5
                // com/bocrc/ripples_balls/init/power/stands/StandInitTombOfTheBoom.java:91 for hot-swaps
                .generateSkillTreeUI(layout -> {
                    layout.setPosition("act_1", 		 0,  0);
                    layout.setPosition("act_2", 	 40,  0);
                    layout.setPosition("act_3", 			80,  0);
                    layout.setPosition("act_4", 		172,  0);
                    layout.setConnectivityDirection("act_2", "act_3", Orientation.HORIZONTAL);
                    layout.setConnectivityDirection("act_3", "act_4", Orientation.HORIZONTAL);

                    layout.setPosition("charge_nail_spin", 				 0, 39);
                    layout.setConnectivityDirection("act_1", "charge_nail_spin", Orientation.VERTICAL);
//                    layout.setConnectivityDirection("charge_nail_spin", "golden_rectangle", Orientation.VERTICAL);
                    layout.setPosition("shoot_nail", 				 0, 70);
                    layout.setConnectivityDirection("act_1", "shoot_nail", Orientation.VERTICAL);
                    layout.setPosition("nail_scratch", 				 0, 101);
                    layout.setConnectivityDirection("act_1", "nail_scratch", Orientation.VERTICAL);
                    layout.setPosition("nail_barrage", 				 0, 132);
                    layout.setConnectivityDirection("act_1", "nail_barrage", Orientation.VERTICAL);

                    layout.setPosition("golden_rectangle", 				 40, 39);
                    layout.setConnectivityDirection("act_2", "golden_rectangle", Orientation.VERTICAL);
                    layout.setPosition("voids", 				 40, 75);
                    layout.setConnectivityDirection("voids", "golden_rectangle", Orientation.VERTICAL);

                    layout.setPosition("create_wormhole", 				 80, 39);
                    layout.setConnectivityDirection("act_3", "create_wormhole", Orientation.VERTICAL);
                    layout.setPosition("arm_wormhole", 				 80, 75);
                    layout.setConnectivityDirection("create_wormhole", "arm_wormhole", Orientation.VERTICAL);
                    layout.setPosition("head_wormhole", 				 80, 111);
                    layout.setConnectivityDirection("create_wormhole", "head_wormhole", Orientation.VERTICAL);

                    // 172 акт 4, 190 правая часть и 154 левая часть, ровно и вкусно
                    layout.setConnectivityDirection("act_4", "punch", Orientation.VERTICAL);
                    layout.setPosition("punch", 				 190, 39);
                    layout.setPosition("barrage", 				 190, 70);
                    layout.setConnectivityDirection("punch", "barrage", Orientation.VERTICAL);
                    layout.setPosition("heavy_punch", 				 190, 101);
                    layout.setConnectivityDirection("barrage", "heavy_punch", Orientation.VERTICAL);
                    layout.setPosition("heavy_charged", 				 190, 132);
                    layout.setConnectivityDirection("heavy_punch", "heavy_charged", Orientation.VERTICAL);
                    layout.setPosition("finisher", 				 190, 163);
                    layout.setConnectivityDirection("heavy_charged", "finisher", Orientation.VERTICAL);
                    layout.setPosition("grab", 				 190, 198);
                    layout.setConnectivityDirection("finisher", "grab", Orientation.VERTICAL);
                    layout.setPosition("guard", 				 154, 198);
                    layout.setConnectivityDirection("grab", "guard", Orientation.HORIZONTAL);
                    layout.setPosition("item_use", 				 123, 198);
                    layout.setConnectivityDirection("guard", "item_use", Orientation.HORIZONTAL);
                    layout.setPosition("block_toss", 				 92, 198);
                    layout.setConnectivityDirection("item_use", "block_toss", Orientation.HORIZONTAL);
                    layout.setPosition("manual_control", 				 61, 198);
                    layout.setConnectivityDirection("block_toss", "manual_control", Orientation.HORIZONTAL);
                    layout.setPosition("leap", 				 30, 198);
                    layout.setConnectivityDirection("manual_control", "leap", Orientation.HORIZONTAL);
                    layout.setPosition("ledge_grab", 				 30, 163);
                    layout.setConnectivityDirection("leap", "ledge_grab", Orientation.HORIZONTAL);

                    layout.setPosition("infinite_rotation_nail", 				 154, 39);
                    layout.setConnectivityDirection("act_4", "infinite_rotation_nail", Orientation.VERTICAL);
                    layout.setPosition("space_distortion", 				 154, 75);
                    layout.setConnectivityDirection("infinite_rotation_nail", "space_distortion", Orientation.VERTICAL);
                }, true)
                , AddonEntityTypes.ACTED_STAND.get(),
                id)
                .init(stand -> stand.discStoryPartPriority = 0 /* 26 */);
    }
}
