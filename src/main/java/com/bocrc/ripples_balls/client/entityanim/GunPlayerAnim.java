package com.bocrc.ripples_balls.client.entityanim;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.item.guns.GunItem;
import com.bocrc.ripples_balls.mixin.client.accessor.CameraAccessor;
import com.github.standobyte.jojo.client.entityanim.AnimationLoader;
import com.github.standobyte.jojo.client.entityanim.AnimationSet;
import com.github.standobyte.jojo.client.entityanim.LivingAnimState;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.action.AnimInstructionTimelines;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose.ModelPartFrame;
import com.github.standobyte.jojo.client.entityanim.pose.AnimatedEntity;
import com.github.standobyte.jojo.client.entityrender.replace_player_model.ReplacePlayerModel;
import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.event.client.ReplacePlayerModelEvent;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.util.objects_java.OptionalFloat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/*
    бля вот просто убейте меня за этот щиткод, это просто ужас. именно рейджбайт 100 из 100 из-за того, какой тут говнокод
    такое даже детям не покажешь
    https://i.ibb.co/wNLPKyRd/4913a8cb1753.png
*/
@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class GunPlayerAnim extends RotpAnimDefinition {
    private static final GunPlayerAnim ANIM_CRUTCH = new GunPlayerAnim();
    public static Player curPlayer;
    public static RotpAnimDefinition curAnim;
    public static float curSeconds;
    public static RotpAnimDefinition curHoldAnim;
    public static RotpAnimDefinition curAimAnim;
    public static float curAimAmount;

    private static final AnimFramePose OFF_POSE = new AnimFramePose();
    public static float curPartialTick;
    public static GunItem curGun;
    public static boolean curMirrored;
    public static boolean curOneHanded;
    public static GunItem curOffGun;
    public static RotpAnimDefinition curOffAnim;
    public static float curOffSeconds;
    private static float _pickedSeconds;

    private static final AnimFramePose AIM_POSE = new AnimFramePose();
    private static final AnimFramePose HOLD_POSE = new AnimFramePose();

    private GunPlayerAnim() {
        super(0, OptionalFloat.empty(), new HashMap<>(), new AnimInstructionTimelines(), null);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void playGunAnim(ReplacePlayerModelEvent event) {
        if (event.replacingModel != null || event.animation != null || event.animVariables.animId != null) return;
        if (!(event.entity instanceof Player player)) return;
        if (player.isSleeping() || player.isFallFlying() || player.isVisuallySwimming() || player.isSpectator()) return;

        ItemStack stack = player.getMainHandItem();
        ItemStack offStack = player.getOffhandItem();
        GunItem gun = stack.getItem() instanceof GunItem __ ? __ : null;
        GunItem offGun = offStack.getItem() instanceof GunItem __ ? __ : null;
        if (gun == null && offGun == null) return;

        AnimationSet anims = AnimationLoader.getInstance().getAnimSet(RipplesAddon.resLoc("gun_player"));
        if (anims == null) return;

        float sinceEquip = gun != null ? secondsSinceEquip(player, stack, event.partialTick) : Float.MAX_VALUE;

        curMirrored = offGun != null && (gun == null || GunItem.isReloading(offStack));
        curGun = curMirrored ? offGun : gun;
        curAnim = curMirrored ? pickAnim(anims, offGun, offStack, player, event.partialTick, Float.MAX_VALUE) : pickAnim(anims, gun, stack, player, event.partialTick, sinceEquip);
        curSeconds = _pickedSeconds;
        if (curAnim == null) return;

        curOneHanded = gun == null && !GunItem.isReloading(offStack);
        curOffGun = null;
        curOffAnim = null;
        if (gun != null && offGun != null && !curMirrored && !GunItem.isReloading(stack)) {
            curOffAnim = pickAnim(anims, offGun, offStack, player, event.partialTick, Float.MAX_VALUE);
            curOffSeconds = _pickedSeconds;
            curOffGun = curOffAnim != null ? offGun : null;
        }

        String prefix = curGun.getPlayerAnimName() + "_";
        curPlayer = player;
        curHoldAnim = getNamedAnim(anims, prefix + "hold");
        curAimAnim = getNamedAnim(anims, prefix + "aim");
        curAimAmount = GunItem.aimAmount(player, event.partialTick);
        curPartialTick = event.partialTick;
        event.animation = ANIM_CRUTCH;
    }

    private static class Equip {
        Item item;
        int slot;
        long startTick;
        long lastSeenTick;
    }

    private static final Map<Integer, Equip> _equips = new HashMap<>();
    private static ItemStack _equipStack;
    private static float _equipSeconds;

    private static float secondsSinceEquip(Player player, ItemStack stack, float partialTick) {
        long time = player.level().getGameTime();
        int slot = player.getInventory().selected;
        Equip equip = _equips.computeIfAbsent(player.getId(), __ -> new Equip());
        if (equip.item != stack.getItem() || equip.slot != slot || time - equip.lastSeenTick > 2) {
            equip.item = stack.getItem();
            equip.slot = slot;
            equip.startTick = time;
        }
        equip.lastSeenTick = time;

        _equipStack = stack;
        _equipSeconds = Math.max(time - equip.startTick + partialTick, 0) / 20;
        return _equipSeconds;
    }

    public static float equipSeconds(ItemStack stack) {
        return stack == _equipStack ? _equipSeconds : Float.MAX_VALUE;
    }

    private static RotpAnimDefinition getNamedAnim(AnimationSet anims, String name) {
        return anims.getNamedAnim(ActionAnimIdentifier.getOrCreate(name));
    }

    @SubscribeEvent
    public static void zoomWhenAiming(ComputeFovModifierEvent event) {
        Player player = event.getPlayer();
        float amount = GunItem.aimAmount(player, ClientUtil.partialTick(player));
        if (amount > 0 && player.getMainHandItem().getItem() instanceof GunItem gun) {
            event.setNewFovModifier(event.getNewFovModifier() * Mth.lerp(amount, 1, gun.getAimFovModifier()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hideOffhandInVanillaFirstPerson(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (event.getHand() == InteractionHand.OFF_HAND && player != null && player.getMainHandItem().getItem() instanceof GunItem) {
            event.setCanceled(true);
        }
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

    private static RotpAnimDefinition pickAnim(AnimationSet anims, GunItem gun, ItemStack stack, Player player, float partialTick, float sinceEquip) {
        String prefix = gun.getPlayerAnimName() + "_";
        RotpAnimDefinition shot = getNamedAnim(anims, prefix + "shot");
        RotpAnimDefinition reload = getNamedAnim(anims, prefix + "reload");
        RotpAnimDefinition equip = getNamedAnim(anims, prefix + "equip");
        float sinceShot = GunItem.secondsSinceShot(stack, player.level(), partialTick);

        _pickedSeconds = 0;
        if (GunItem.isReloading(stack) && reload != null) {
            _pickedSeconds = gun.reloadAnimSeconds(stack, player.level(), partialTick);
            return reload;
        }
        if (shot != null && sinceShot < shot.lengthInSeconds) {
            _pickedSeconds = sinceShot;
            return shot;
        }
        if (equip != null && sinceEquip < equip.lengthInSeconds) {
            _pickedSeconds = sinceEquip;
            return equip;
        }
        return getNamedAnim(anims, prefix + "hold");
    }

    private static void holdSecondGun(AnimFramePose dest, float animSpeed, AnimMolangVariables animVariables) {
        curOffAnim.calcAnimPose(OFF_POSE.clear(), curOffSeconds, animSpeed, animVariables, null);
        copyMirrored(OFF_POSE, "right_arm", dest, "left_arm");
        copyMirrored(OFF_POSE, "right_arm_bend", dest, "left_arm_bend");
        copyMirrored(OFF_POSE, "right_item", dest, "left_item");
        copyMirrored(OFF_POSE, "right_shoulder", dest, "left_shoulder");
    }

    private static void dropBone(AnimFramePose pose, String bone) {
        ModelPartFrame frame = pose.pose.remove(bone);
        if (frame != null) {
            frame.clear();
        }
    }

    private static void copyMirrored(AnimFramePose from, String bone, AnimFramePose to, String otherBone) {
        ModelPartFrame frame = to.getForModelPart(otherBone);
        frame.clear();
        ModelPartFrame source = from.getIfPresent(bone);
        if (source != null) {
            source.copyTo(frame);
            flipSide(frame);
        }
    }

    private static void aimFirstPerson(AnimFramePose pose, float pitch, float yaw, boolean leftHanded) {
        Quaternionf look = new Quaternionf().rotationZYX(0, yaw, pitch);
        pose.getForModelPart("head_rot").rotationOffset.set(pitch, yaw, 0);

        CameraAccessor camera = (CameraAccessor) Minecraft.getInstance().gameRenderer.getMainCamera();
        float eyeHeight = Mth.lerp(ClientUtil.partialTick(curPlayer), camera.ripples_balls$eyeHeightOld(), camera.ripples_balls$eyeHeight());
        float scale = curPlayer.getScale();
        float crouchOffset = curPlayer.isCrouching() ? scale * 2 / 16 : 0;
        float eyeY = (1.501f - (eyeHeight + crouchOffset) / (scale * 0.9375f)) * 16;

        Vector3f mainShift = viewShift(curGun, leftHanded, eyeY, look);
        Vector3f offShift = curOffGun != null ? viewShift(curOffGun, !leftHanded, eyeY, look) : mainShift;
        turnShoulderAroundEye(pose.getForModelPart("right_shoulder"), 1, eyeY, pitch, yaw, look, leftHanded ? offShift : mainShift);
        turnShoulderAroundEye(pose.getForModelPart("left_shoulder"), -1, eyeY, pitch, yaw, look, leftHanded ? mainShift : offShift);
    }

    private static void addAimPose(AnimFramePose dest, AnimMolangVariables animVariables) {
        curAimAnim.calcAnimPose(AIM_POSE.clear(), 0, 1, animVariables, null);
        curHoldAnim.calcAnimPose(HOLD_POSE.clear(), 0, 1, animVariables, null);
        for (var entry : AIM_POSE.pose.entrySet()) {
            ModelPartFrame hold = HOLD_POSE.getForModelPart(entry.getKey());
            ModelPartFrame frame = dest.getForModelPart(entry.getKey());
            frame.positionOffset.add(new Vector3f(entry.getValue().positionOffset).sub(hold.positionOffset).mul(curAimAmount));
            frame.rotationOffset.add(new Vector3f(entry.getValue().rotationOffset).sub(hold.rotationOffset).mul(curAimAmount));
        }
    }

    private static Vector3f viewShift(GunItem gun, boolean onLeftSide, float eyeY, Quaternionf look) {
        Vector3f viewShift = gun.getFirstPersonView().lerp(gun.getFirstPersonAimView(), curAimAmount);
        if (onLeftSide) {
            viewShift.x = -viewShift.x;
        }
        float standingEyeY = -3.63f;
        viewShift.y += eyeY - standingEyeY;
        return look.transform(viewShift);
    }

    @Override
    public void calcAnimPose(AnimFramePose dest, float seconds, float animSpeed, AnimMolangVariables animVariables, AnimFramePose prevPunchPose) {
        curAnim.calcAnimPose(dest, seconds, animSpeed, animVariables, null);
        if (curAimAmount > 0 && curAimAnim != null && curHoldAnim != null) {
            addAimPose(dest, animVariables);
        }
        if (curOffAnim != null) {
            holdSecondGun(dest, animSpeed, animVariables);
        }
        if (curOneHanded) {
            dropBone(dest, "left_arm");
            dropBone(dest, "left_arm_bend");
            dropBone(dest, "left_item");
            dropBone(dest, "left_shoulder");
        }
        boolean leftHanded = (curPlayer.getMainArm() == HumanoidArm.LEFT) != curMirrored;
        if (leftHanded) {
            swapSides(dest, "right_arm", "left_arm");
            swapSides(dest, "right_arm_bend", "left_arm_bend");
            swapSides(dest, "right_item", "left_item");
            swapSides(dest, "right_shoulder", "left_shoulder");
            ModelPartFrame head = dest.getIfPresent("head");
            if (head != null) {
                flipSide(head);
            }
        }

        float pitch = animVariables.xRot * Mth.DEG_TO_RAD;
        float yaw = animVariables.yRot * Mth.DEG_TO_RAD;
        Minecraft mc = Minecraft.getInstance();
        if (curPlayer == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) {
            float viewYaw = Mth.lerp(curPartialTick, curPlayer.yRotO, curPlayer.getYRot());
            float headYaw = Mth.rotLerp(curPartialTick, curPlayer.yHeadRotO, curPlayer.yHeadRot);
            aimFirstPerson(dest, pitch, yaw + Mth.wrapDegrees(viewYaw - headYaw) * Mth.DEG_TO_RAD, leftHanded);
        } else {
            aimThirdPerson(dest, pitch, yaw);
        }
    }

    private static void turnShoulderAroundEye(ModelPartFrame shoulder, float eyeX, float eyeY, float pitch, float yaw, Quaternionf look, Vector3f viewShift) {
        float shoulderY = 1.5f;
        Vector3f eyeFromPivot = new Vector3f(eyeX, eyeY - shoulderY, 0);
        Vector3f turned = look.transform(new Vector3f(eyeFromPivot));
        shoulder.rotationOffset.set(pitch, yaw, 0);
        look.transform(shoulder.positionOffset).add(eyeFromPivot.sub(turned)).add(viewShift);
    }

    private static void aimThirdPerson(AnimFramePose pose, float pitch, float yaw) {
        boolean crouching = curPlayer.isCrouching();
        float torsoYaw = yaw * 0.6f;
        float lean = crouching ? 0.5f : 0;
        pose.getForModelPart("torso").rotationOffset.set(lean, torsoYaw, 0);
        if (crouching) {
            pose.getForModelPart("body").positionOffset.add(0, 0, 4);
        }

        Vector3f angles = new Quaternionf().rotationZYX(0, torsoYaw, lean).conjugate()
                .mul(new Quaternionf().rotationZYX(0, yaw, pitch))
                .get(new Matrix3f())
                .getEulerAnglesZYX(new Vector3f());
        pose.getForModelPart("head_rot").rotationOffset.set(angles);

        Quaternionf turn = new Quaternionf().rotationZYX(angles.z, angles.y, angles.x);
        if (pose.getIfPresent("right_arm") != null) {
            turnShoulderThirdPerson(pose.getForModelPart("right_shoulder"), 1, angles, turn);
        }
        if (pose.getIfPresent("left_arm") != null) {
            turnShoulderThirdPerson(pose.getForModelPart("left_shoulder"), -1, angles, turn);
        }
    }

    private static void turnShoulderThirdPerson(ModelPartFrame shoulder, float neckX, Vector3f angles, Quaternionf turn) {
        float shoulderY = 1.5f;
        Vector3f neckFromPivot = new Vector3f(neckX, -shoulderY, 0);
        Vector3f turned = turn.transform(new Vector3f(neckFromPivot));
        shoulder.rotationOffset.set(angles);
        turn.transform(shoulder.positionOffset).add(neckFromPivot.sub(turned).mul(curAimAmount));
    }

    private static void swapSides(AnimFramePose pose, String rightBone, String leftBone) {
        ModelPartFrame right = pose.pose.remove(rightBone);
        ModelPartFrame left = pose.pose.remove(leftBone);
        if (right != null) {
            pose.pose.put(leftBone, flipSide(right));
        }
        if (left != null) {
            pose.pose.put(rightBone, flipSide(left));
        }
    }

    private static ModelPartFrame flipSide(ModelPartFrame frame) {
        frame.positionOffset.x = -frame.positionOffset.x;
        frame.rotationOffset.y = -frame.rotationOffset.y;
        frame.rotationOffset.z = -frame.rotationOffset.z;
        return frame;
    }
}
