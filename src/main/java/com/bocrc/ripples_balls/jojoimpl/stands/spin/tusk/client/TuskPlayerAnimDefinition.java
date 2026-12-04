package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entityanim._animbase.PlayerAnimDefinition;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.NailData;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.*;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHudControlsElement;
import com.github.standobyte.jojo.event.client.ReplacePlayerModelEvent;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

public class TuskPlayerAnimDefinition extends PlayerAnimDefinition {
    public static final TuskPlayerAnimDefinition ANIM = new TuskPlayerAnimDefinition();

    @Override
    protected boolean pickAnimation(ReplacePlayerModelEvent event) {
        if (event.animVariables.animId != null || !(event.entity instanceof Player player) || isUnavailableToAnimPlayer(player) || player.isUsingItem()) {
            return false;
        }
        StandPower power = StandPower.get(player);
        if (power == null || !(power.getPowerType() instanceof TuskPowerType) || power.getSummonedStandEntity() == null || ActDataStandEffect.currentAct(power) >= 3 && !TuskAbility.isAct4ShootMode(player)) {
            return false;
        }

        EntityActionInstance action = TuskAbility.getNailAction(player, power.getSummonedStandEntity());
        NailData nails = player.getData(AddonDataAttachmentTypes.NAILS.get());
        if (action instanceof ShootNailAbility.ShootNail && !LivingBodyPartsData.hasPart(player, BodyPartType.fromArm(nails.lastShotFromOffHand ? player.getMainArm().getOpposite() : player.getMainArm()))) {
            action = null;
        }
        if (action instanceof ShootNailAbility.ShootNail || action instanceof ShootYourselfAbility.ShootYourself) {
            arm = nails.lastShotFromOffHand ? player.getMainArm().getOpposite() : player.getMainArm();
        }
        else {
            arm = !nails.hasNailOnHand(false) && nails.hasNailOnHand(true) || !LivingBodyPartsData.hasPart(player, BodyPartType.fromArm(player.getMainArm())) ? player.getMainArm().getOpposite() : player.getMainArm();
        }
        if (!LivingBodyPartsData.hasPart(player, BodyPartType.fromArm(arm))) {
            return false;
        }

        if (action == null) {
            return (player != ClientProxy.getClientPlayer() || !InputHandler.inputsDisabled && PowerHudControlsElement.controlsHaveTypeAndAbility(PowerClass.STAND, AddonStands.TUSK.get())) && playAnim(player, "tusk_hold", 0);
        }

        float seconds = action.getAnimFullTicksPassed(event.partialTick) / 20;
        float recoverySeconds = action.getAnimPhaseTick(event.partialTick) / 20;
        boolean recovery = action.getPhase() == ActionPhase.RECOVERY;
        if (action instanceof ShootYourselfAbility.ShootYourself) {
            return playAnim(player, "tusk_shoot_yourself", seconds);
        }
        else if (action instanceof ShootNailAbility.ShootNail) {
            return playAnim(player, "tusk_shot", seconds);
        }
        else if (action instanceof NailScratchAbility.NailScratch) {
            return playAnim(player, "tusk_scratch", seconds);
        }
        else if (action instanceof NailBarrageAbility.NailBarrage) {
            return recovery ? playAnim(player, "tusk_barrage_end", recoverySeconds) : playAnim(player, "tusk_barrage", seconds > 0.3f ? 0.1f + (seconds - 0.1f) % 0.2f : seconds);
        }
        else if (action instanceof ChargeNailSpinAbility.ChargeNailSpin) {
            return recovery ? playAnim(player, "tusk_charge_end", recoverySeconds) : playAnim(player, "tusk_charge", seconds > 0.6f ? 0.2f + (seconds - 0.2f) % 0.4f : seconds);
        }
        return playAnim(player, "tusk_hold", 0);
    }

    private HumanoidArm arm;

    private boolean playAnim(Player player, String name, float seconds) {
        return playAnimation(RipplesAddon.resLoc("tusk_player"), arm == HumanoidArm.LEFT ? name + "_l" : name, seconds);
    }
}
