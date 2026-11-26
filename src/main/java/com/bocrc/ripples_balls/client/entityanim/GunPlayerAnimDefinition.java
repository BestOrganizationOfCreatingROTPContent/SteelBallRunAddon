package com.bocrc.ripples_balls.client.entityanim;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entityanim._animbase.PlayerAnimDefinition;
import com.bocrc.ripples_balls.item.guns.GunItem;
import com.bocrc.ripples_balls.mixin.client.accessor.CameraAccessor;
import com.github.standobyte.jojo.client.entityanim.AnimationLoader;
import com.github.standobyte.jojo.client.entityanim.AnimationSet;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose.ModelPartFrame;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.event.client.ReplacePlayerModelEvent;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.List;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class GunPlayerAnimDefinition extends PlayerAnimDefinition {
    public static final GunPlayerAnimDefinition ANIM = new GunPlayerAnimDefinition();
    private static final ResourceLocation ANIMS = RipplesAddon.resLoc("gun_player");
    private static final List<String> ARM_PARTS = List.of("_arm", "_arm_bend", "_item", "_shoulder"); // maybe Stando have utility for thi?
    private Player _player; // cached player if you can't understand
    private float _partialTick; // cached partia ltick

    private static boolean isGun(ItemStack stack) {
        return stack.getItem() instanceof GunItem;
    }

    private static boolean isMirrored(Player player) {
        return isGun(player.getOffhandItem()) && (!isGun(player.getMainHandItem()) || GunItem.isReloading(player.getOffhandItem()));
    }

    @Nullable
    private static GunAnim pickGunAnim(AnimationSet anims, Player player, ItemStack stack, float partialTick, float sinceEquip) {
        GunItem gun = (GunItem) stack.getItem();
        RotpAnimDefinition reload = anims.getNamedAnim(ActionAnimIdentifier.getOrCreate(gun.getPlayerAnimName() + "_reload"));
        RotpAnimDefinition shot = anims.getNamedAnim(ActionAnimIdentifier.getOrCreate(gun.getPlayerAnimName() + "_shot"));
        RotpAnimDefinition equip = anims.getNamedAnim(ActionAnimIdentifier.getOrCreate(gun.getPlayerAnimName() + "_equip"));
        float sinceShot = GunItem.secondsSinceShot(stack, player.level(), partialTick);

        if (GunItem.isReloading(stack) && reload != null) {
            return new GunAnim(reload, gun.reloadAnimSeconds(stack, player.level(), partialTick));
        } else if (shot != null && sinceShot < shot.lengthInSeconds) {
            return new GunAnim(shot, sinceShot);
        } else if (equip != null && sinceEquip < equip.lengthInSeconds) {
            return new GunAnim(equip, sinceEquip);
        }
        RotpAnimDefinition hold = anims.getNamedAnim(ActionAnimIdentifier.getOrCreate(gun.getPlayerAnimName() + "_hold"));
        return hold != null ? new GunAnim(hold, 0) : null;
    }

    private static float secondsSinceEquip(Player player, float partialTick) {
        return (player.attackStrengthTicker + partialTick) / 20F;
    }

    public static float equipSeconds(ItemStack stack) {
        return ANIM._player != null && stack == ANIM._player.getMainHandItem() ? secondsSinceEquip(ANIM._player, ANIM._partialTick) : Float.MAX_VALUE;
    }

    @SubscribeEvent
    public static void zoomWhenAiming(ComputeFovModifierEvent event) {
        float amount = GunItem.aimAmount(event.getPlayer(), ClientUtil.partialTick(event.getPlayer()));
        if (amount > 0 && event.getPlayer().getMainHandItem().getItem() instanceof GunItem gun) {
            event.setNewFovModifier(event.getNewFovModifier() * Mth.lerp(amount, 1, gun.getAimFovModifier()));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hideOffhandInVanillaFirstPerson(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (event.getHand() == InteractionHand.OFF_HAND && player != null && isGun(player.getMainHandItem())) {
            event.setCanceled(true);
        }
    }

    private static ModelPartFrame mirrorPartFrame(ModelPartFrame frame) {
        frame.positionOffset.x = -frame.positionOffset.x;
        frame.rotationOffset.y = -frame.rotationOffset.y;
        frame.rotationOffset.z = -frame.rotationOffset.z;
        return frame;
    }

    @Override
    protected boolean pickAnimation(ReplacePlayerModelEvent event) {
        if (event.animVariables.animId != null || !(event.entity instanceof Player player) || isUnavailableToAnimPlayer(player)) {
            return false;
        }
        if (!isGun(player.getMainHandItem()) && !isGun(player.getOffhandItem())) {
            return false;
        }

        AnimationSet anims = AnimationLoader.getInstance().getAnimSet(ANIMS);
        if (anims == null) return false;

        GunAnim main = isMirrored(player) ? pickGunAnim(anims, player, player.getOffhandItem(), event.partialTick, Float.MAX_VALUE) : pickGunAnim(anims, player, player.getMainHandItem(), event.partialTick, secondsSinceEquip(player, event.partialTick));
        if (main == null) return false;

        animationDefinition = main.anim;
        secondsOfAnimation = main.seconds;
        _player = player;
        _partialTick = event.partialTick;
        return true;
    }

    @Override
    public void calcAnimPose(AnimFramePose dest, float seconds, float animSpeed, AnimMolangVariables animVariables, AnimFramePose prevPunchPose) {
        Player player = _player;
        ItemStack mainStack = player.getMainHandItem();
        ItemStack offStack = player.getOffhandItem();
        boolean mirrored = isMirrored(player);
        GunItem gun = (GunItem) (mirrored ? offStack : mainStack).getItem();
        AnimationSet anims = AnimationLoader.getInstance().getAnimSet(ANIMS);
        float aimAmount = GunItem.aimAmount(player, _partialTick);

        animationDefinition.calcAnimPose(dest, seconds, animSpeed, animVariables, null);

        RotpAnimDefinition aimAnim = anims.getNamedAnim(ActionAnimIdentifier.getOrCreate(gun.getPlayerAnimName() + "_aim"));
        RotpAnimDefinition holdAnim = anims.getNamedAnim(ActionAnimIdentifier.getOrCreate(gun.getPlayerAnimName() + "_hold"));
        if (aimAmount > 0 && aimAnim != null && holdAnim != null) {
            AnimFramePose aimPose = new AnimFramePose();
            AnimFramePose holdPose = new AnimFramePose();
            aimAnim.calcAnimPose(aimPose, 0, 1, animVariables, null);
            holdAnim.calcAnimPose(holdPose, 0, 1, animVariables, null);
            for (var entry : aimPose.pose.entrySet()) {
                ModelPartFrame frame = dest.getForModelPart(entry.getKey());
                frame.positionOffset.add(new Vector3f(entry.getValue().positionOffset).sub(holdPose.getForModelPart(entry.getKey()).positionOffset).mul(aimAmount));
                frame.rotationOffset.add(new Vector3f(entry.getValue().rotationOffset).sub(holdPose.getForModelPart(entry.getKey()).rotationOffset).mul(aimAmount));
            }
        }

        GunItem offGun = null;
        if (isGun(mainStack) && isGun(offStack) && !mirrored && !GunItem.isReloading(mainStack)) {
            GunAnim off = pickGunAnim(anims, player, offStack, _partialTick, Float.MAX_VALUE);
            if (off != null) {
                offGun = (GunItem) offStack.getItem();
                AnimFramePose offPose = new AnimFramePose();
                off.anim.calcAnimPose(offPose, off.seconds, animSpeed, animVariables, null);
                for (String part : ARM_PARTS) {
                    ModelPartFrame left = dest.getForModelPart("left" + part);
                    left.clear();
                    ModelPartFrame right = offPose.getIfPresent("right" + part);
                    if (right != null) {
                        right.copyTo(left);
                        mirrorPartFrame(left);
                    }
                }
            }
        }

        if (!isGun(mainStack) && !GunItem.isReloading(offStack)) {
            for (String part : ARM_PARTS) {
                ModelPartFrame left = dest.pose.remove("left" + part);
                if (left != null) left.clear();
            }
        }

        boolean leftHanded = (player.getMainArm() == HumanoidArm.LEFT) != mirrored;
        if (leftHanded) {
            for (String part : ARM_PARTS) {
                ModelPartFrame right = dest.pose.remove("right" + part);
                ModelPartFrame left = dest.pose.remove("left" + part);
                if (right != null) dest.pose.put("left" + part, mirrorPartFrame(right));
                if (left != null) dest.pose.put("right" + part, mirrorPartFrame(left));
            }
            if (dest.getIfPresent("head") != null) {
                mirrorPartFrame(dest.getIfPresent("head"));
            }
        }

        float pitch = animVariables.xRot * Mth.DEG_TO_RAD;
        float yaw = animVariables.yRot * Mth.DEG_TO_RAD;
        if (player == Minecraft.getInstance().getCameraEntity() && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            yaw += Mth.wrapDegrees(Mth.lerp(_partialTick, player.yRotO, player.getYRot()) - Mth.rotLerp(_partialTick, player.yHeadRotO, player.yHeadRot)) * Mth.DEG_TO_RAD;
            Quaternionf look = new Quaternionf().rotationZYX(0, yaw, pitch);
            dest.getForModelPart("head_rot").rotationOffset.set(pitch, yaw, 0);

            CameraAccessor camera = (CameraAccessor) Minecraft.getInstance().gameRenderer.getMainCamera();
            float eyeY = (1.501f - (Mth.lerp(ClientUtil.partialTick(player), camera.ripples_balls$eyeHeightOld(), camera.ripples_balls$eyeHeight()) + (player.isCrouching() ? player.getScale() * 2 / 16 : 0)) / (player.getScale() * 0.9375f)) * 16;

            Vector3f mainShift = gun.getFirstPersonView().lerp(gun.getFirstPersonAimView(), aimAmount);
            if (leftHanded) {
                mainShift.x = -mainShift.x;
            }
            mainShift.y += eyeY + 3.63F;
            look.transform(mainShift);
            Vector3f offShift = mainShift;
            if (offGun != null) {
                offShift = offGun.getFirstPersonView().lerp(offGun.getFirstPersonAimView(), aimAmount);
                if (!leftHanded) {
                    offShift.x = -offShift.x;
                }
                offShift.y += eyeY + 3.63F;
                look.transform(offShift);
            }

            dest.getForModelPart("right_shoulder").rotationOffset.set(pitch, yaw, 0);
            look.transform(dest.getForModelPart("right_shoulder").positionOffset).add(new Vector3f(1, eyeY - 1.5f, 0).sub(look.transform(new Vector3f(1, eyeY - 1.5f, 0)))).add(leftHanded ? offShift : mainShift);
            dest.getForModelPart("left_shoulder").rotationOffset.set(pitch, yaw, 0);
            look.transform(dest.getForModelPart("left_shoulder").positionOffset).add(new Vector3f(-1, eyeY - 1.5f, 0).sub(look.transform(new Vector3f(-1, eyeY - 1.5f, 0)))).add(leftHanded ? mainShift : offShift);
        } else {
            float lean = player.isCrouching() ? 0.5f : 0;
            dest.getForModelPart("torso").rotationOffset.set(lean, yaw * 0.6f, 0);
            if (player.isCrouching()) {
                dest.getForModelPart("body").positionOffset.add(0, 0, 4);
            }

            Vector3f angles = new Quaternionf().rotationZYX(0, yaw * 0.6f, lean).conjugate().mul(new Quaternionf().rotationZYX(0, yaw, pitch)).get(new Matrix3f()).getEulerAnglesZYX(new Vector3f());
            dest.getForModelPart("head_rot").rotationOffset.set(angles);

            Quaternionf turn = new Quaternionf().rotationZYX(angles.z, angles.y, angles.x);
            if (dest.getIfPresent("right_arm") != null) {
                dest.getForModelPart("right_shoulder").rotationOffset.set(angles);
                turn.transform(dest.getForModelPart("right_shoulder").positionOffset).add(new Vector3f(1, -1.5f, 0).sub(turn.transform(new Vector3f(1, -1.5f, 0))).mul(aimAmount));
            }
            if (dest.getIfPresent("left_arm") != null) {
                dest.getForModelPart("left_shoulder").rotationOffset.set(angles);
                turn.transform(dest.getForModelPart("left_shoulder").positionOffset).add(new Vector3f(-1, -1.5f, 0).sub(turn.transform(new Vector3f(-1, -1.5f, 0))).mul(aimAmount));
            }
        }
    }

    private record GunAnim(RotpAnimDefinition anim, float seconds) { }
}
