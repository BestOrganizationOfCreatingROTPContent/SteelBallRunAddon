package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.ChargeNailSpinAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.NailBarrageAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.NailScratchAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.ShootNailAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.TuskAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.ability.ShootYourselfAbility;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.client.entityanim.AnimationLoader;
import com.github.standobyte.jojo.client.entityanim.AnimationSet;
import com.github.standobyte.jojo.client.entityanim.LivingAnimState;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.action.AnimInstructionTimelines;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityanim.pose.AnimatedEntity;
import com.github.standobyte.jojo.client.entityrender.replace_player_model.ReplacePlayerModel;
import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import com.github.standobyte.jojo.event.client.ReplacePlayerModelEvent;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.util.objects_java.OptionalFloat;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class TuskPlayerAnim extends RotpAnimDefinition {
    private static final TuskPlayerAnim ANIM_CRUTCH = new TuskPlayerAnim();
    private static RotpAnimDefinition curAnim;
    private static float curSeconds;

    private TuskPlayerAnim() {
        super(0, OptionalFloat.empty(), new HashMap<>(), new AnimInstructionTimelines(), null);
    }

    private static class ShootState {
        EntityActionInstance lastShot;
        float shotTick = -1000;
        EntityActionInstance lastScratch;
        float scratchTick = -1000;
        boolean charging;
        float chargeEndTick = -1000;
        boolean barraging;
        float barrageEndTick = -1000;
    }

    private static final Map<Player, ShootState> states = new WeakHashMap<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void playTuskAnim(ReplacePlayerModelEvent event) {
        if (event.replacingModel != null || event.animation != null || event.animVariables.animId != null) return;
        if (!(event.entity instanceof Player)) return;
        Player player = (Player) event.entity;
        if (player.isSleeping() || player.isFallFlying() || player.isVisuallySwimming() || player.isSpectator() || player.isUsingItem()) return;
        if (!LivingBodyPartsData.hasPart(player, BodyPartType.fromArm(player.getMainArm()))) return;

        if (StandPower.get(player) == null || !(StandPower.get(player).getPowerType() instanceof TuskPowerType) || ActDataStandEffect.currentAct(StandPower.get(player)) >= 3 && !TuskAbility.isAct4ShootMode(player)) return;
        if (StandPower.get(player).getSummonedStandEntity() == null) return;

        EntityActionInstance action = LivingComponentAction.getCurEntityAction(StandPower.get(player).getSummonedStandEntity());
        if (action != null && !(action instanceof ShootNailAbility.ShootNail) && !(action instanceof ChargeNailSpinAbility.ChargeNailSpin)
                && !(action instanceof NailScratchAbility.NailScratch) && !(action instanceof NailBarrageAbility.NailBarrage)
                && !(action instanceof ShootYourselfAbility.ShootYourself)) return;

        AnimationSet anims = AnimationLoader.getInstance().getAnimSet(RipplesAddon.resLoc("tusk_player"));
        if (anims == null) return;

        if (!states.containsKey(player)) {
            states.put(player, new ShootState());
        }
        ShootState state = states.get(player);
        float tick = player.tickCount + event.partialTick;
        if (state.charging && !(action instanceof ChargeNailSpinAbility.ChargeNailSpin)) {
            state.chargeEndTick = tick;
        }
        state.charging = action instanceof ChargeNailSpinAbility.ChargeNailSpin;
        if (state.barraging && !(action instanceof NailBarrageAbility.NailBarrage)) {
            state.barrageEndTick = tick;
        }
        state.barraging = action instanceof NailBarrageAbility.NailBarrage;
        if (action instanceof ShootNailAbility.ShootNail && action != state.lastShot) {
            state.lastShot = action;
            state.shotTick = tick - action.getAnimFullTicksPassed(event.partialTick);
        }
        if (action instanceof NailScratchAbility.NailScratch && action != state.lastScratch) {
            state.lastScratch = action;
            state.scratchTick = tick - action.getAnimFullTicksPassed(event.partialTick);
        }

        String name;
        if (action instanceof ShootYourselfAbility.ShootYourself) {
            name = "tusk_shoot_yourself";
            curSeconds = action.getAnimFullTicksPassed(event.partialTick) / 20;
        } else if (action instanceof NailBarrageAbility.NailBarrage) {
            name = "tusk_barrage";
            curSeconds = action.getAnimFullTicksPassed(event.partialTick) / 20;
            if (curSeconds > 0.3f) {
                curSeconds = 0.1f + (curSeconds - 0.1f) % 0.2f;
            }
        } else if (action instanceof ChargeNailSpinAbility.ChargeNailSpin) {
            name = "tusk_charge";
            curSeconds = action.getAnimFullTicksPassed(event.partialTick) / 20;
            if (curSeconds > 0.6f) {
                curSeconds = 0.2f + (curSeconds - 0.2f) % 0.4f;
            }
        } else if ((tick - state.scratchTick) / 20 < 0.4f && state.scratchTick > state.shotTick) {
            name = "tusk_scratch";
            curSeconds = (tick - state.scratchTick) / 20;
        } else if ((tick - state.shotTick) / 20 < 0.3f) {
            name = "tusk_shot";
            curSeconds = (tick - state.shotTick) / 20;
        } else if ((tick - state.barrageEndTick) / 20 < 0.15f) {
            name = "tusk_barrage_end";
            curSeconds = (tick - state.barrageEndTick) / 20;
        } else if ((tick - state.chargeEndTick) / 20 < 0.2f) {
            name = "tusk_charge_end";
            curSeconds = (tick - state.chargeEndTick) / 20;
        } else {
            name = "tusk_hold";
            curSeconds = 0;
        }
        if (player.getMainArm() == HumanoidArm.LEFT) {
            name += "_l";
        }

        curAnim = anims.getNamedAnim(ActionAnimIdentifier.getOrCreate(name));
        if (curAnim == null) return;
        event.animation = ANIM_CRUTCH;
    }



    @SubscribeEvent
    public static void hideBodyInFirstPerson(RenderLivingEvent.Pre<?, ?> event) {
        if (!FirstPersonRender.isRenderingFirstPersonAnim || !(event.getRenderer().getModel() instanceof PlayerModel<?> model)) {
            return;
        }

        ReplacePlayerModel replacement = ReplacePlayerModel.get(event.getEntity());
        if (replacement == null || replacement.animation != ANIM_CRUTCH) return;

        model.body.visible = false;
        model.jacket.visible = false;
        model.leftLeg.visible = false;
        model.rightLeg.visible = false;
        model.leftPants.visible = false;
        model.rightPants.visible = false;

        AnimFramePose pose = ((AnimatedEntity) event.getEntity()).jojo_ripples$getModelPose(AnimatedEntity.PoseType.FINAL);
        if (pose == null) return;

        if (pose.getIfPresent("left_arm") == null) {
            model.leftArm.visible = false;
            model.leftSleeve.visible = false;
        }
        if (pose.getIfPresent("right_arm") == null) {
            model.rightArm.visible = false;
            model.rightSleeve.visible = false;
        }
    }

    @Override
    public float getAnimTime(LivingAnimState entityAction) {
        return curSeconds;
    }

    @Override
    public void calcAnimPose(AnimFramePose dest, float seconds, float animSpeed, AnimMolangVariables animVariables, AnimFramePose prevPunchPose) {
        curAnim.calcAnimPose(dest, seconds, animSpeed, animVariables, prevPunchPose);
    }
}