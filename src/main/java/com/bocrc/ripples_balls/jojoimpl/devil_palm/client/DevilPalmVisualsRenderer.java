package com.bocrc.ripples_balls.jojoimpl.devil_palm.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.entity.structure.StructureEntity;
import com.bocrc.ripples_balls.jojoimpl.devil_palm.DevilPalmEntity;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.commands.Commands;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import javax.annotation.Nullable;
import java.io.IOException;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class DevilPalmVisualsRenderer {
    private static final ResourceLocation SKULL_SUN_LOCATION = RipplesAddon.resLoc("textures/sky/skullhead.png");
    private static final float SUN_TIME_OF_DAY = 0.08F;
    private static final float SUN_SIZE = 8;

    @Nullable
    private static ShaderInstance skyShader;
    @Nullable
    private static ShaderInstance heatShader;

    private static boolean forced;
    private static float intensity;
    private static float prevIntensity;

    @Nullable
    private static TextureTarget sceneCopy;

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), RipplesAddon.resLoc("devil_palm_sky"), DefaultVertexFormat.POSITION),
                shader -> skyShader = shader);

        event.registerShader(new ShaderInstance(event.getResourceProvider(), RipplesAddon.resLoc("devil_palm_heat"), DefaultVertexFormat.POSITION),
                shader -> heatShader = shader);
    }

    @SubscribeEvent
    public static void registerClientCommands(RegisterClientCommandsEvent event) {
        if (FMLEnvironment.production) return;
        event.getDispatcher().register(Commands.literal("devil_sky").executes(ctx -> {
            forced = !forced;
            return 1;
        }));
    }

    private static boolean isNearPalm(Minecraft mc) {
        if (mc.player == null || mc.level == null) return false;
        for (StructureEntity structure : StructureEntity.getAll(mc.level)) {
            if (structure instanceof DevilPalmEntity palm && palm.isInside(mc.player)) return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        prevIntensity = intensity;
        intensity = Mth.approach(intensity, forced || isNearPalm(Minecraft.getInstance()) ? 1 : 0, 0.025f);
    }

    public static float getIntensity(float partialTick) {
        return Mth.lerp(partialTick, prevIntensity, intensity);
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY || skyShader == null) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float alpha = getIntensity(partialTick);
        if (alpha <= 0) return;
        if (level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) return;
        if (event.getCamera().getFluidInCamera() != FogType.NONE) return;
        if (event.getCamera().getEntity() instanceof LivingEntity entity
                && (entity.hasEffect(MobEffects.BLINDNESS) || entity.hasEffect(MobEffects.DARKNESS))) return;

        Matrix4f invViewProj = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix()).invert();
        float sunAngle = SUN_TIME_OF_DAY * Mth.TWO_PI;
        skyShader.safeGetUniform("InvViewProj").set(invViewProj);
        skyShader.safeGetUniform("SunDir").set(-Mth.sin(sunAngle), Mth.cos(sunAngle), 0);
        skyShader.safeGetUniform("Time").set((level.getGameTime() % 72000 + partialTick) / 20f);
        skyShader.safeGetUniform("Intensity").set(alpha);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(() -> skyShader);
        drawScreenQuad();
        RenderSystem.enableCull();

        renderSun(event.getModelViewMatrix(), alpha);

        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    private static void drawScreenQuad() {
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        buffer.addVertex(-1, -1, 0);
        buffer.addVertex(1, -1, 0);
        buffer.addVertex(1, 1, 0);
        buffer.addVertex(-1, 1, 0);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    private static void renderSun(Matrix4f modelView, float alpha) {
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(modelView);
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, alpha);
        poseStack.mulPose(Axis.YP.rotationDegrees(-90));
        poseStack.mulPose(Axis.XP.rotationDegrees(SUN_TIME_OF_DAY * 360));
        if (Mth.sin(SUN_TIME_OF_DAY * Mth.TWO_PI) < 0) poseStack.mulPose(Axis.YP.rotationDegrees(180));
        Matrix4f matrix = poseStack.last().pose();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, SKULL_SUN_LOCATION);
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.addVertex(matrix, -SUN_SIZE, 100, -SUN_SIZE).setUv(1, 0);
        buffer.addVertex(matrix, SUN_SIZE, 100, -SUN_SIZE).setUv(0, 0);
        buffer.addVertex(matrix, SUN_SIZE, 100, SUN_SIZE).setUv(0, 1);
        buffer.addVertex(matrix, -SUN_SIZE, 100, SUN_SIZE).setUv(1, 1);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        float alpha = getIntensity((float) event.getPartialTick());
        if (alpha <= 0 || event.getCamera().getFluidInCamera() != FogType.NONE) return;
        event.setRed(Mth.lerp(alpha, event.getRed(), 0.97f));
        event.setGreen(Mth.lerp(alpha, event.getGreen(), 0.74f));
        event.setBlue(Mth.lerp(alpha, event.getBlue(), 0.50f));
    }

    @SubscribeEvent
    public static void onRenderLevelStageHeat(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || heatShader == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float alpha = DevilPalmVisualsRenderer.getIntensity(partialTick);
        if (alpha <= 0 || event.getCamera().getFluidInCamera() != FogType.NONE) return;

        RenderTarget main = mc.getMainRenderTarget();
        if (sceneCopy == null) {
            sceneCopy = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
            sceneCopy.setFilterMode(GL11.GL_LINEAR);
        } else if (sceneCopy.width != main.width || sceneCopy.height != main.height) {
            sceneCopy.resize(main.width, main.height, Minecraft.ON_OSX);
            sceneCopy.setFilterMode(GL11.GL_LINEAR);
        }

        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, sceneCopy.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, sceneCopy.width, sceneCopy.height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        main.bindWrite(false);

        heatShader.safeGetUniform("Time").set((mc.level.getGameTime() % 72000 + partialTick) / 20f);
        heatShader.safeGetUniform("Intensity").set(alpha);

        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(() -> heatShader);
        RenderSystem.setShaderTexture(0, sceneCopy.getColorTextureId());
        DevilPalmVisualsRenderer.drawScreenQuad();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }
}
