package com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.config.AddonConfig;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredHookEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.entity.WiredPotHookEntity;
import com.github.standobyte.jojo.client.entityanim.IHumanoidAnimModel;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.client.sound.sounds.EntityStoppableSoundInstance;
import com.github.standobyte.jojo.client.entityanim.player.PlayerAnimRigLoad;
import com.github.standobyte.jojo.client.entityrender.ModelPartWithName;
import com.github.standobyte.jojo.client.entityrender.ModelWithExtraFeatures;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.util.objects_java.Lerp;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2DoubleMap;
import it.unimi.dsi.fastutil.ints.Int2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector3f;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class WiredMouthLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final Int2ObjectMap<MouthState> MOUTH_STATES = new Int2ObjectOpenHashMap<>();
    private static boolean renderingLevelEntities;

    public WiredMouthLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    public static Vec3 getMouthPos(LivingEntity entity, float partialTicks) {
        MouthState state = MOUTH_STATES.get(entity.getId());
        if (state != null && state.drumOffset != null && entity.tickCount - state.drumTick <= 1) {
            return entity.getPosition(partialTicks).add(state.drumOffset);
        }
        float yaw = Mth.lerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
        return entity.getEyePosition(partialTicks)
                .add(entity.getViewVector(partialTicks).scale(0.24))
                .add(Vec3.directionFromRotation(0, yaw - 90).scale(0.02))
                .add(0, -0.14, 0);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            MOUTH_STATES.clear();
            return;
        }

        Int2DoubleMap cableLengths = new Int2DoubleOpenHashMap();
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof WiredHookEntity hook && hook.getOwner() != null) {
                LivingEntity owner = hook.getOwner();
                Vec3 mouthPos = getMouthPos(owner, 1);
                double length = hook.hasPortalAnchor()
                        ? mouthPos.distanceTo(Vec3.atCenterOf(hook.getAnchor())) + Vec3.atCenterOf(hook.getAnchor()).distanceTo(hook.position())
                        : mouthPos.distanceTo(hook.position());
                cableLengths.merge(owner.getId(), length, Double::sum);
            } else if (entity instanceof WiredPotHookEntity hook && hook.getOwner() instanceof LivingEntity owner) {
                Vec3 mouthPos = getMouthPos(owner, 1);
                double length = mouthPos.distanceTo(WiredUtil.getCauldronWaterCenter(level, hook.getPotPos())) + hook.getAnchor().distanceTo(hook.position());
                cableLengths.merge(owner.getId(), length, Double::sum);
            }
        }

        for (Player player : level.players()) {
            boolean wiredSummoned = WiredUtil.isWiredSummoned(player);
            if (!wiredSummoned && !MOUTH_STATES.containsKey(player.getId())) continue;

            MouthState state = MOUTH_STATES.computeIfAbsent(player.getId(), id -> new MouthState());
            state.tick(wiredSummoned, cableLengths.containsKey(player.getId()), cableLengths.get(player.getId()));
            state.tickReelSound(player);
        }

        MOUTH_STATES.int2ObjectEntrySet().removeIf(entry ->
                level.getEntity(entry.getIntKey()) == null || entry.getValue().canRemove());
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            renderingLevelEntities = true;
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            renderingLevelEntities = false;
        }
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        MouthState state = MOUTH_STATES.get(entity.getId());
        if (state == null) return;

        float openAmount = state.open.lerp(partialTicks);
        if (openAmount <= 0.001f) return;


        boolean inMouth = true;
        if (entity instanceof Player player) {
            AddonConfig.ClientBroadcast config = RipplesAddon.config.getPlayerBroadcast(player);
            inMouth = config != null && config.wiredMouth.getAsBoolean();
        }
        ModelPart root = RotpGeckoModelLoader.getInstance().getModelContainer(RipplesAddon.resLoc(inMouth? "wired_mouth": "wired_winch")).getModelRoot();
        if (root == null) return;

        ModelPart mouth = root.getChild("mouth");
        ModelPart drum = mouth.getChild("drum");
        drum.xRot = state.drumAngle.lerp(partialTicks);

        poseStack.pushPose();
        if (((IHumanoidAnimModel) getParentModel()).jojo_rippes$isPlayingAnimation()) {
            for (ModelPartWithName part : ((ModelWithExtraFeatures) PlayerAnimRigLoad.getModel()).jojo_ripples$getPathToModelPart("head_rot")) {
                part.part().translateAndRotate(poseStack);
            }
        } else getParentModel().head.translateAndRotate(poseStack);

        if (inMouth) {
            float slideOut = Mth.clamp((openAmount - 0.35f) / 0.65f, 0, 1);
            drum.y = -1.25f + 0.5f * slideOut;
            drum.z = -3.5f - 0.6f * slideOut;
        }
        if (renderingLevelEntities) {
            poseStack.pushPose();
            mouth.translateAndRotate(poseStack);
            drum.translateAndRotate(poseStack);
            Vector3f drumPos = poseStack.last().pose().transformPosition(new Vector3f());
            poseStack.popPose();
            state.drumOffset = new Vec3(drumPos).add(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()).subtract(entity.getPosition(partialTicks));
            state.drumTick = entity.tickCount;
        }

        if (!inMouth) {
            mouth.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(RipplesAddon.resLoc("textures/entity/wired_mouth.png"))),
                    packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
            return;
        }

        ModelPart jaw = mouth.getChild("jaw");
        jaw.xRot = openAmount * 22 * Mth.DEG_TO_RAD;

        jaw.getChild("tongue_hooks").visible = !state.hasCables;
        jaw.getChild("tongue_empty").visible = state.hasCables;
        jaw.getChild("jaw_skin").visible = false;
        mouth.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(RipplesAddon.resLoc("textures/entity/wired_mouth.png"))),
                packedLight, OverlayTexture.NO_OVERLAY);

        jaw.getChild("jaw_skin").visible = true;
        jaw.getChild(state.hasCables ? "tongue_empty" : "tongue_hooks").visible = false;
        jaw.render(poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(entity))),
                packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    public static class MouthState {
        public final Lerp.FloatValue open = new Lerp.FloatValue();
        public final Lerp.FloatValue drumAngle = new Lerp.FloatValue();
        private float drumSpeed;
        private double lastCableLength;
        private boolean hasCables;
        private Vec3 drumOffset;
        private int drumTick;
        private boolean reeling;
        private int reelIdleTicks;

        public void tick(boolean wiredSummoned, boolean hasCables, double totalLength) {
            this.hasCables = hasCables;
            float targetOpen = !wiredSummoned? 0.0f: hasCables? 1.0f: 0.35f;
            this.open.set(Mth.approach(this.open.get(), targetOpen, 0.2f), true);

            if (hasCables) {
                double delta = totalLength - this.lastCableLength;
                this.drumSpeed = Mth.clamp(this.drumSpeed + (float) (delta / (0.6 * 0.9375 / 16.0)), -12.0f, 12.0f);
            }
            this.lastCableLength = totalLength;

            float step = Mth.clamp(this.drumSpeed, -1.6f, 1.6f);
            this.drumAngle.set(this.drumAngle.get() + step, true);
            this.drumSpeed -= step;
        }

        public void tickReelSound(Player player) {
            reelIdleTicks = Math.abs(this.drumAngle.get() - this.drumAngle.prevValue) > 0.3f? 0: reelIdleTicks + 1;
            if (reelIdleTicks > 4) reeling = false;
            else if (!reeling && reelIdleTicks == 0) {
                reeling = true;
                playReelSound(player, AddonSoundEvents.WIRED_REEL_START.get(), false);
                playReelSound(player, AddonSoundEvents.WIRED_REEL_LOOP.get(), true);
            }
        }

        private void playReelSound(Player player, SoundEvent sound, boolean looping) {
            ClientsideSoundsHelper.playNonVanillaClassSound(new EntityStoppableSoundInstance(sound, player.getSoundSource(),
                    0.7F, 1, looping, player, player.getRandom().nextLong(),
                    () -> !reeling || player.isRemoved() || MOUTH_STATES.get(player.getId()) != this));
        }

        public boolean canRemove() {
            return this.open.get() <= 0.001f && this.open.prevValue <= 0.001f;
        }
    }
}
