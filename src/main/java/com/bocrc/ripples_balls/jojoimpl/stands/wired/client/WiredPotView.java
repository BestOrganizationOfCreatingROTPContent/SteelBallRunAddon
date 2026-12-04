package com.bocrc.ripples_balls.jojoimpl.stands.wired.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredPortalEffect;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.WiredUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer.WiredHookRenderer;
import com.bocrc.ripples_balls.network.toClient.WiredViewPacket;
import com.bocrc.ripples_balls.network.toServer.WiredReelPacket;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class WiredPotView {
    public static final HookView LEFT_HOOK = new HookView();
    public static final HookView RIGHT_HOOK = new HookView();
    private static final Int2ObjectMap<RemoteEntity> remoteEntities = new Int2ObjectOpenHashMap<>();
    public static boolean isActive;
    public static int heldReelSlot = -1;
    public static BlockPos potPos = BlockPos.ZERO;
    private static Vec3 exitPos = Vec3.ZERO;
    private static Vec3 prevExitPos = Vec3.ZERO;
    private static Vec3 targetExitPos = Vec3.ZERO;
    private static int exitLerpSteps;
    private static ViewLevel terrainView;
    private static TextureTarget viewTarget;
    private static TextureTarget reflectionTarget;

    public static boolean hasHookedEntity() {
        return isActive && (LEFT_HOOK.hooked || RIGHT_HOOK.hooked);
    }

    public static void updateFromPacket(WiredViewPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (!packet.active() || mc.level == null) {
            reset();
            return;
        }

        if (!isActive || !potPos.equals(packet.potPos())) {
            reset();
            prevExitPos = exitPos = targetExitPos = packet.exitPos();
            exitLerpSteps = 0;
        } else if (packet.exitPos().distanceToSqr(targetExitPos) > 64.0) {
            prevExitPos = exitPos = targetExitPos = packet.exitPos();
            exitLerpSteps = 0;
        } else {
            targetExitPos = packet.exitPos();
            exitLerpSteps = 3;
        }

        isActive = true;
        potPos = packet.potPos();

        if (packet.surfaceHeights() != null && packet.blockIds() != null) {
            if (terrainView != null) terrainView.close();
            terrainView = new ViewLevel(mc.level, packet.centerX(), packet.centerZ(), packet.surfaceHeights(), packet.columnDepths(), packet.blockIds());
        }

        syncEntities(mc.level, packet.entities());

        LEFT_HOOK.sync(packet.leftHook());
        RIGHT_HOOK.sync(packet.rightHook());
    }

    private static void syncEntities(ClientLevel level, List<WiredViewPacket.EntityView> synced) {
        IntSet visibleIds = new IntOpenHashSet(synced.size());
        for (WiredViewPacket.EntityView data : synced) {
            RemoteEntity entry = remoteEntities.get(data.id());
            if (entry == null) {
                Entity entity = null;
                if (data.uuid() != null) {
                    entity = new RemotePlayer(level, new GameProfile(data.uuid(), data.name()));
                } else if (data.tag() != null) {
                    entity = BuiltInRegistries.ENTITY_TYPE.byId(data.type()).create(level);
                    if (entity != null) entity.load(data.tag());
                }
                if (entity == null) continue;

                remoteEntities.put(data.id(), new RemoteEntity(entity, data));
                visibleIds.add(data.id());
                continue;
            }

            visibleIds.add(data.id());
            entry.setTarget(data);
        }
        remoteEntities.keySet().retainAll(visibleIds);
    }

    private static void reset() {
        isActive = false;
        potPos = BlockPos.ZERO;
        prevExitPos = Vec3.ZERO;
        exitPos = Vec3.ZERO;
        targetExitPos = Vec3.ZERO;
        exitLerpSteps = 0;
        if (terrainView != null) {
            terrainView.close();
            terrainView = null;
        }
        remoteEntities.clear();
        LEFT_HOOK.reset();
        RIGHT_HOOK.reset();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!isActive || mc.level == null || mc.isPaused()) return;

        prevExitPos = exitPos;
        if (exitLerpSteps > 0) {
            exitPos = exitPos.add(targetExitPos.subtract(exitPos).scale(1.0 / exitLerpSteps));
            exitLerpSteps--;
        }

        LEFT_HOOK.tick();
        RIGHT_HOOK.tick();

        for (RemoteEntity entry : remoteEntities.values()) {
            entry.tick();
        }
    }

    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        reset();
        heldReelSlot = -1;
        if (viewTarget != null) {
            viewTarget.destroyBuffers();
            viewTarget = null;
        }
        if (reflectionTarget != null) {
            reflectionTarget.destroyBuffers();
            reflectionTarget = null;
        }
    }

    @SubscribeEvent
    public static void onRenderFrame(RenderFrameEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        if (!isActive || mc.level == null || mc.player == null || dispatcher.camera == null) return;
        if (!mc.level.getBlockState(potPos).is(Blocks.WATER_CAULDRON)) return;

        if (viewTarget == null) {
            viewTarget = new TextureTarget(512, 512, true, Minecraft.ON_OSX);
            reflectionTarget = new TextureTarget(256, 256, true, Minecraft.ON_OSX);
            reflectionTarget.setClearColor(0.0f, 0f, 0f, 0f);
        }

        RenderSystem.backupProjectionMatrix();
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        dispatcher.setRenderShadow(false);

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        boolean wasPanoramic = mc.gameRenderer.isPanoramicMode();
        mc.gameRenderer.setPanoramicMode(true);
        renderRemoteView(mc, partialTick, modelView);
        renderPotReflection(mc, partialTick, modelView);
        mc.gameRenderer.setPanoramicMode(wasPanoramic);

        dispatcher.setRenderShadow(true);
        modelView.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
        mc.getMainRenderTarget().bindWrite(true);
    }

    private static void renderRemoteView(Minecraft mc, float partialTick, Matrix4fStack modelView) {
        Vec3 centerPos = prevExitPos.lerp(exitPos, partialTick);
        RenderSystem.setProjectionMatrix(new Matrix4f().setPerspective((float) (2f * Math.atan(0.5)), 1f, 0.1f, 300f), VertexSorting.DISTANCE_TO_ORIGIN);
        modelView.identity();
        modelView.lookAt(0, WiredPortalEffect.TERRAIN_RADIUS, 0, 0, 0, 0, 0, 0, -1);
        RenderSystem.applyModelViewMatrix();

        Vec3 skyColor = mc.level.getSkyColor(centerPos, partialTick);
        viewTarget.setClearColor((float) skyColor.x, (float) skyColor.y, (float) skyColor.z, 1f);
        viewTarget.clear(Minecraft.ON_OSX);
        viewTarget.bindWrite(true);
        FogRenderer.setupNoFog();
        RenderSystem.enableDepthTest();

        if (terrainView != null) terrainView.render(centerPos);
        renderRemoteEntities(mc, centerPos, partialTick);

        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        PoseStack poseStack = new PoseStack();
        renderHook(LEFT_HOOK, poseStack, buffers, centerPos, partialTick);
        renderHook(RIGHT_HOOK, poseStack, buffers, centerPos, partialTick);
        buffers.endBatch();

        RenderSystem.colorMask(false, false, false, true);
        RenderSystem.clearColor(0f, 0f, 0f, 1f);
        RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT, Minecraft.ON_OSX);
        RenderSystem.colorMask(true, true, true, true);
    }

    private static void renderHook(HookView hook, PoseStack poseStack, MultiBufferSource buffers, Vec3 centerPos, float partialTick) {
        if (hook.pos == null || hook.prevPos == null) return;
        Vec3 hookOffset = hook.prevPos.lerp(hook.pos, partialTick).subtract(centerPos);
        WiredHookRenderer.renderRope(poseStack, buffers, Vec3.ZERO, hookOffset, 0f, ClientUtil.MAX_LIGHT, 0.12f);
        WiredHookRenderer.renderRope(poseStack, buffers, hookOffset.add(-0.3, 0, 0), hookOffset.add(0.3, 0, 0), 0.0f, ClientUtil.MAX_LIGHT, 0.12f);
        WiredHookRenderer.renderRope(poseStack, buffers, hookOffset.add(0, 0, -0.3), hookOffset.add(0, 0, 0.3), 0.0f, ClientUtil.MAX_LIGHT, 0.12f);
    }

    private static void renderPotReflection(Minecraft mc, float partialTick, Matrix4fStack modelView) {
        Vec3 waterCenter = WiredUtil.getCauldronWaterCenter(mc.level, potPos);
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(-0.375f, 0.375f, -0.375f, 0.375f, 0.05f, 160f), VertexSorting.ORTHOGRAPHIC_Z);
        modelView.identity();
        modelView.lookAt(0, -80, 0, 0, 0, 0, 0, 0, -1);
        RenderSystem.applyModelViewMatrix();

        reflectionTarget.clear(Minecraft.ON_OSX);
        reflectionTarget.bindWrite(true);

        AABB box = new AABB(waterCenter.x - 1.5, waterCenter.y, waterCenter.z - 1.5, waterCenter.x + 1.5, waterCenter.y + 4, waterCenter.z + 1.5);
        List<Entity> nearby = mc.level.getEntities((Entity) null, box, e -> !e.isSpectator() && !e.isInvisible());
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        PoseStack poseStack = new PoseStack();
        Lighting.setupLevel();
        RenderSystem.enableDepthTest();

        for (Entity entity : nearby) {
            renderEntity(dispatcher, buffers, poseStack, entity, waterCenter, partialTick, false);
        }
        buffers.endBatch();
    }

    private static void renderRemoteEntities(Minecraft mc, Vec3 center, float partialTick) {
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        PoseStack poseStack = new PoseStack();
        Lighting.setupLevel();
        RenderSystem.enableDepthTest();

        if (terrainView != null) {
            for (BlockEntity blockEntity : terrainView.blockEntities) {
                poseStack.pushPose();
                poseStack.translate(blockEntity.getBlockPos().getX() - center.x, blockEntity.getBlockPos().getY() - center.y, blockEntity.getBlockPos().getZ() - center.z);
                mc.getBlockEntityRenderDispatcher().getRenderer(blockEntity).render(blockEntity, partialTick, poseStack, buffers, LightTexture.pack(0, 15), OverlayTexture.NO_OVERLAY);
                poseStack.popPose();
            }
        }

        for (RemoteEntity entry : remoteEntities.values()) {
            renderEntity(dispatcher, buffers, poseStack, entry.entity, center, partialTick, true);
        }
        buffers.endBatch();
    }

    private static void renderEntity(EntityRenderDispatcher dispatcher, MultiBufferSource.BufferSource buffers,
                                     PoseStack poseStack, Entity entity, Vec3 center, float partialTick, boolean fullbright) {
        if (dispatcher.getRenderer(entity) == null) return;
        Vec3 pos = entity.getPosition(partialTick);
        int light = fullbright? ClientUtil.MAX_LIGHT: dispatcher.getPackedLightCoords(entity, partialTick);
        dispatcher.render(
                entity,
                pos.x - center.x, pos.y - center.y, pos.z - center.z,
                Mth.lerp(partialTick, entity.yRotO, entity.getYRot()),
                partialTick, poseStack, buffers, light
        );
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (heldReelSlot < 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (InputHandler.inputsDisabled || InputHandler.getInstance().getActiveControlScheme() == null) return;
        if (mc.screen != null || mc.player == null || !WiredUtil.isWiredSummoned(mc.player)) return;

        event.setCanceled(true);
        PacketDistributor.sendToServer(new WiredReelPacket((float) event.getScrollDeltaY() * 0.75f, heldReelSlot));
    }

    @SubscribeEvent
    public static void onRenderWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || !isActive) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || viewTarget == null || reflectionTarget == null) return;
        if (!mc.level.getBlockState(potPos).is(Blocks.WATER_CAULDRON)) return;

        Vec3 camPos = event.getCamera().getPosition();
        float x0 = (float) (potPos.getX() + 0.125 - camPos.x);
        float x1 = (float) (potPos.getX() + 0.875 - camPos.x);
        float z0 = (float) (potPos.getZ() + 0.125 - camPos.z);
        float z1 = (float) (potPos.getZ() + 0.875 - camPos.z);
        float y = (float) (WiredUtil.getCauldronWaterY(mc.level, potPos) + 0.003 - camPos.y);

        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.set(event.getModelViewMatrix());
        RenderSystem.applyModelViewMatrix();

        if (Minecraft.useShaderTransparency()) mc.levelRenderer.getTranslucentTarget().bindWrite(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);

        drawPotQuad(viewTarget.getColorTextureId(), x0, x1, y, z0, z1, false, 1f, 1f, 1f, 1f);
        drawPotQuad(reflectionTarget.getColorTextureId(), x0, x1, y + 0.001f, z0, z1, true, 1.0f, 1f, 1.0f, 0.3f);

        RenderSystem.setShaderColor(1.0f, 1f, 1f, 1f);
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        if (Minecraft.useShaderTransparency()) mc.getMainRenderTarget().bindWrite(false);
        modelView.popMatrix();
        RenderSystem.applyModelViewMatrix();
    }

    private static void drawPotQuad(int textureId, float x0, float x1, float y, float z0, float z1, boolean flipU, float r, float g, float b, float a) {
        float u0 = flipU? 1f: 0.0f;
        float u1 = flipU? 0f: 1f;
        RenderSystem.setShaderTexture(0, textureId);
        RenderSystem.setShaderColor(r, g, b, a);
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.addVertex(x0, y, z0).setUv(u0, 1f);
        buffer.addVertex(x0, y, z1).setUv(u0, 0f);
        buffer.addVertex(x1, y, z1).setUv(u1, 0f);
        buffer.addVertex(x1, y, z0).setUv(u1, 1f);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    public static class HookView {
        public Vec3 pos;
        public Vec3 prevPos;
        public Vec3 targetPos;
        public int lerpSteps;
        public boolean hooked;

        private void reset() {
            pos = null;
            prevPos = null;
            targetPos = null;
            lerpSteps = 0;
            hooked = false;
        }

        private void sync(WiredViewPacket.HookSync sync) {
            if (sync.pos() == null) {
                reset();
            } else if (pos == null || sync.pos().distanceToSqr(pos) > 64.0) {
                prevPos = pos = targetPos = sync.pos();
                lerpSteps = 0;
                hooked = sync.hooked();
            } else {
                targetPos = sync.pos();
                lerpSteps = 3;
                hooked = sync.hooked();
            }
        }

        private void tick() {
            if (pos == null) return;
            prevPos = pos;
            if (lerpSteps > 0 && targetPos != null) {
                pos = pos.add(targetPos.subtract(pos).scale(1.0 / lerpSteps));
                lerpSteps--;
            }
        }
    }

    private static class RemoteEntity {
        private final Entity entity;
        private double targetX;
        private double targetY;
        private double targetZ;
        private float targetYRot;
        private float targetXRot;
        private float targetHeadRot;
        private float targetBodyRot;
        private int lerpSteps;

        private RemoteEntity(Entity entity, WiredViewPacket.EntityView data) {
            this.entity = entity;
            snap(data);
        }

        private void snap(WiredViewPacket.EntityView data) {
            entity.setPos(data.x(), data.y(), data.z());
            entity.setYRot(data.yRot());
            entity.setXRot(data.xRot());
            entity.setOldPosAndRot();
            if (entity instanceof LivingEntity living) {
                living.yHeadRotO = living.yHeadRot = data.headRot();
                living.yBodyRotO = living.yBodyRot = data.bodyRot();
            }
            this.lerpSteps = 0;
            storeTarget(data);
        }

        private void setTarget(WiredViewPacket.EntityView data) {
            if (entity.distanceToSqr(data.x(), data.y(), data.z()) > 64.0) {
                snap(data);
            } else {
                this.lerpSteps = 3;
                storeTarget(data);
            }
        }

        private void storeTarget(WiredViewPacket.EntityView data) {
            this.targetX = data.x();
            this.targetY = data.y();
            this.targetZ = data.z();
            this.targetYRot = data.yRot();
            this.targetXRot = data.xRot();
            this.targetHeadRot = data.headRot();
            this.targetBodyRot = data.bodyRot();
        }

        private void tick() {
            entity.setOldPosAndRot();
            entity.tickCount++;
            if (entity instanceof LivingEntity living) {
                living.yHeadRotO = living.yHeadRot;
                living.yBodyRotO = living.yBodyRot;
            }

            if (lerpSteps > 0) {
                double nextX = entity.getX() + (targetX - entity.getX()) / lerpSteps;
                double nextY = entity.getY() + (targetY - entity.getY()) / lerpSteps;
                double nextZ = entity.getZ() + (targetZ - entity.getZ()) / lerpSteps;
                float nextYRot = entity.getYRot() + Mth.wrapDegrees(targetYRot - entity.getYRot()) / lerpSteps;
                float nextXRot = entity.getXRot() + (targetXRot - entity.getXRot()) / lerpSteps;
                double moveDelta = Math.hypot(nextX - entity.getX(), nextZ - entity.getZ());

                entity.setPos(nextX, nextY, nextZ);
                entity.setYRot(nextYRot);
                entity.setXRot(nextXRot);
                if (entity instanceof LivingEntity living) {
                    living.setYHeadRot(living.yHeadRot + Mth.wrapDegrees(targetHeadRot - living.yHeadRot) / lerpSteps);
                    living.yBodyRot = living.yBodyRot + Mth.wrapDegrees(targetBodyRot - living.yBodyRot) / lerpSteps;
                    living.walkAnimation.update(Math.min((float) moveDelta * 4f, 1.0f), 0.4f);
                }
                lerpSteps--;
            } else if (entity instanceof LivingEntity living) {
                living.walkAnimation.update(0f, 0.4f);
            }
        }
    }

    private static class ViewLevel implements BlockAndTintGetter, AutoCloseable {
        private static final int SIZE = WiredPortalEffect.TERRAIN_RADIUS * 2 + 1;

        private final ClientLevel level;
        private final int originX;
        private final int originZ;
        private final short[] surfaceHeights;
        private final byte[] columnDepths;
        private final int[] columnStarts;
        private final int[] blockIds;
        private final List<BlockEntity> blockEntities = new ArrayList<>();
        private VertexBuffer solidBuffer;
        private VertexBuffer translucentBuffer;
        private boolean built;

        private ViewLevel(ClientLevel level, int originX, int originZ, short[] surfaceHeights, byte[] columnDepths, int[] blockIds) {
            this.level = level;
            this.originX = originX;
            this.originZ = originZ;
            this.surfaceHeights = surfaceHeights;
            this.columnDepths = columnDepths;
            this.blockIds = blockIds;
            this.columnStarts = new int[columnDepths.length];
            for (int i = 1; i < columnDepths.length; i++) {
                columnStarts[i] = columnStarts[i - 1] + columnDepths[i - 1];
            }
        }

        private static VertexBuffer uploadMesh(MeshData mesh) {
            if (mesh == null) return null;
            VertexBuffer vbo = new VertexBuffer(VertexBuffer.Usage.STATIC);
            vbo.bind();
            vbo.upload(mesh);
            VertexBuffer.unbind();
            return vbo;
        }

        private static void drawLayer(VertexBuffer buffer, RenderType renderType) {
            if (buffer == null) return;
            renderType.setupRenderState();
            buffer.bind();
            buffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
            VertexBuffer.unbind();
            renderType.clearRenderState();
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            int dx = pos.getX() - originX + WiredPortalEffect.TERRAIN_RADIUS;
            int dz = pos.getZ() - originZ + WiredPortalEffect.TERRAIN_RADIUS;
            if (dx < 0 || dz < 0 || dx >= SIZE || dz >= SIZE) return Blocks.AIR.defaultBlockState();
            int column = dz * SIZE + dx;
            int depth = surfaceHeights[column] - pos.getY();
            if (depth < 0) return Blocks.AIR.defaultBlockState();
            return depth >= columnDepths[column]? Blocks.STONE.defaultBlockState(): Block.stateById(blockIds[columnStarts[column] + depth]);
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public float getShade(Direction direction, boolean shade) {
            return level.getShade(direction, shade);
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return level.getLightEngine();
        }

        @Override
        public int getBrightness(LightLayer lightType, BlockPos pos) {
            return lightType == LightLayer.SKY? 15: 0;
        }

        @Override
        public int getRawBrightness(BlockPos pos, int amount) {
            return 15 - amount;
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver resolver) {
            return level.getBlockTint(pos, resolver);
        }

        @Override
        public int getHeight() {
            return level.getHeight();
        }

        @Override
        public int getMinBuildHeight() {
            return level.getMinBuildHeight();
        }

        public void render(Vec3 center) {
            if (!built) {
                buildMeshes(center);
                built = true;
            }

            Matrix4fStack modelView = RenderSystem.getModelViewStack();
            modelView.pushMatrix();
            modelView.translate((float) (originX - center.x), (float) -center.y, (float) (originZ - center.z));
            RenderSystem.applyModelViewMatrix();

            drawLayer(solidBuffer, RenderType.cutoutMipped());
            drawLayer(translucentBuffer, RenderType.translucent());

            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }

        private void buildMeshes(Vec3 center) {
            BlockRenderDispatcher blockRenderer = Minecraft.getInstance().getBlockRenderer();
            BlockEntityRenderDispatcher blockEntityRenderer = Minecraft.getInstance().getBlockEntityRenderDispatcher();
            RandomSource random = RandomSource.create();
            PoseStack poseStack = new PoseStack();
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

            try (ByteBufferBuilder solidAlloc = new ByteBufferBuilder(1 << 22);
                 ByteBufferBuilder translucentAlloc = new ByteBufferBuilder(1 << 20)) {
                BufferBuilder solidBuilder = new BufferBuilder(solidAlloc, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
                BufferBuilder translucentBuilder = new BufferBuilder(translucentAlloc, VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);

                for (int dz = 0; dz < SIZE; dz++) {
                    for (int dx = 0; dx < SIZE; dx++) {
                        int column = dz * SIZE + dx;
                        int x = originX - WiredPortalEffect.TERRAIN_RADIUS + dx;
                        int z = originZ - WiredPortalEffect.TERRAIN_RADIUS + dz;
                        int surfaceY = surfaceHeights[column];

                        for (int depth = 0; depth < columnDepths[column]; depth++) {
                            BlockState state = Block.stateById(blockIds[columnStarts[column] + depth]);
                            if (state.isAir()) continue;

                            pos.set(x, surfaceY - depth, z);
                            BlockEntity blockEntity = state.getBlock() instanceof EntityBlock entityBlock? entityBlock.newBlockEntity(pos.immutable(), state): null;
                            if (blockEntity != null && blockEntityRenderer.getRenderer(blockEntity) != null) {
                                blockEntity.setLevel(level);
                                blockEntities.add(blockEntity);
                            }

                            if (state.getRenderShape() == RenderShape.MODEL) {
                                poseStack.pushPose();
                                poseStack.translate(x - originX, pos.getY(), z - originZ);
                                random.setSeed(state.getSeed(pos));
                                for (RenderType renderType : blockRenderer.getBlockModel(state).getRenderTypes(state, random, ModelData.EMPTY)) {
                                    BufferBuilder target = renderType == RenderType.translucent()? translucentBuilder: solidBuilder;
                                    blockRenderer.renderBatched(state, pos, this, poseStack, target, true, random, ModelData.EMPTY, renderType);
                                }
                                poseStack.popPose();
                            }

                            if (!state.getFluidState().isEmpty()) {
                                float shiftX = (x & ~15) - originX;
                                float shiftY = pos.getY() & ~15;
                                float shiftZ = (z & ~15) - originZ;
                                blockRenderer.renderLiquid(pos, this, new ShiftedConsumer(translucentBuilder, shiftX, shiftY, shiftZ), state, state.getFluidState());
                            }
                        }
                    }
                }

                solidBuffer = uploadMesh(solidBuilder.build());
                MeshData translucentMesh = translucentBuilder.build();
                if (translucentMesh != null) translucentMesh.sortQuads(translucentAlloc, VertexSorting.byDistance((float) (center.x - originX), (float) center.y + WiredPortalEffect.TERRAIN_RADIUS, (float) (center.z - originZ)));
                translucentBuffer = uploadMesh(translucentMesh);
            }
        }

        @Override
        public void close() {
            if (solidBuffer != null) {
                solidBuffer.close();
                solidBuffer = null;
            }
            if (translucentBuffer != null) {
                translucentBuffer.close();
                translucentBuffer = null;
            }
        }
    }

    private record ShiftedConsumer(VertexConsumer delegate, float dx, float dy, float dz) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            delegate.addVertex(x + dx, y + dy, z + dz);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            delegate.setColor(r, g, b, a);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            delegate.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            delegate.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            delegate.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            delegate.setNormal(x, y, z);
            return this;
        }
    }
}
