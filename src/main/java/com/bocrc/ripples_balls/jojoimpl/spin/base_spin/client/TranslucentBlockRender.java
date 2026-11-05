package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.attachments.BlockTransparencyTracker;
import com.github.standobyte.jojo.client.rendertype.CustomMultiBufferSource;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.lwjgl.opengl.GL14;

import java.util.Map;

@EventBusSubscriber(value = Dist.CLIENT, modid = RipplesAddon.MOD_ID)
public class TranslucentBlockRender {

    private static MultiBufferSource.BufferSource buffers = null;

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void renderBlocksOverlay(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            Minecraft mc = Minecraft.getInstance();
            Level level = mc.level;
            BlockTransparencyTracker transparencyTracker = level.getData(AddonDataAttachmentTypes.SCAN);
            if (!transparencyTracker.transparentBlocks.isEmpty()) {
                PoseStack poseStack = event.getPoseStack();
                renderTranslucentBlocks(poseStack, mc,
                        transparencyTracker.transparentBlocks);
            }
        }
    }

    public static void renderTranslucentBlocks(PoseStack poseStack, Minecraft mc,
                                               Map<BlockPos, BlockTransparencyTracker.BlockTransparency> blocks) {
        if (buffers == null) {
            RenderStateShard.OutputStateShard targetShard = new RenderStateShard.OutputStateShard(
                    "spin_scanned_blocks",
                    () -> {
                        Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
                        RenderSystem.disableDepthTest();
                        RenderSystem.enableBlend();
                        RenderSystem.blendFunc(GlStateManager.SourceFactor.CONSTANT_ALPHA, GlStateManager.DestFactor.ONE_MINUS_CONSTANT_ALPHA);
                        GL14.glBlendColor(1, 1, 1, 0.3f);
                    },
                    () -> {
                        GL14.glBlendColor(1, 1, 1, 1);
                        RenderSystem.defaultBlendFunc();
                        RenderSystem.disableBlend();
                        RenderSystem.enableDepthTest();
                    });


            buffers = CustomMultiBufferSource.create(mc, targetShard);
        }

        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 projectedView = camera.getPosition();
        poseStack.pushPose();

        poseStack.mulPose(Axis.ZP.rotationDegrees(camera.getRoll()));
        poseStack.mulPose(Axis.XP.rotationDegrees(camera.getXRot()));
        poseStack.mulPose(Axis.YP.rotationDegrees(camera.getYRot() - 180));

        poseStack.translate(
                -projectedView.x(),
                -projectedView.y(),
                -projectedView.z());

        BlockRenderDispatcher renderer = mc.getBlockRenderer();
        BlockEntityRenderDispatcher blockEntityRenderers = mc.getBlockEntityRenderDispatcher();
        int overlayFade = Math.abs((int) (Util.getMillis() % 2000) / 100 - 10);
        int overlayTexture = OverlayTexture.pack(overlayFade, 10);
        blocks.forEach((targetPos, transparency) -> {
            BlockState blockState = transparency.getPrevState();
            BakedModel bakedModel = renderer.getBlockModel(blockState);
            ModelData model = bakedModel.getModelData(mc.level, targetPos, blockState, mc.level.getModelData(targetPos));
            poseStack.pushPose();
            poseStack.translate(
                    targetPos.getX(),
                    targetPos.getY(),
                    targetPos.getZ());
            RenderShape renderShape = blockState.getRenderShape();
            if (renderShape == RenderShape.MODEL) {
                int color = mc.getBlockColors().getColor(blockState, mc.level, targetPos, 0);
                for (RenderType renderType : bakedModel.getRenderTypes(blockState, RandomSource.create(42), model)) {
//                    renderer.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(renderType),
//                            blockState, bakedModel,
//                            RGBUtil.red(color), RGBUtil.green(color), RGBUtil.blue(color),
//                            ClientUtil.MAX_LIGHT, overlayTexture, model, null);

//                    renderer.renderBatched(blockState, targetPos, mc.level, poseStack, buffers.getBuffer(renderType), false, mc.level.getRandom());

                    SimilarBlockBatchRendererUtil.tesselateWithBlockTypeO(
                            renderer.getModelRenderer(),
                            mc.level,
                            bakedModel,
                            blockState,
                            targetPos,
                            poseStack,
                            buffers.getBuffer(renderType),
                            true,
                            mc.level.getRandom(),
                            1010,
                            color,
                            model,
                            renderType
                    );
                }
            }
            BlockEntity blockEntity = mc.level.getBlockEntity(targetPos);
            if (blockEntity != null) {
                BlockEntityRenderer<BlockEntity> blockEntityRenderer = blockEntityRenderers.getRenderer(blockEntity);
                if (blockEntityRenderer != null) {
                    blockEntityRenderer.render(blockEntity, 0, poseStack, buffers, ClientUtil.MAX_LIGHT, OverlayTexture.NO_OVERLAY);
                }
            }

            poseStack.popPose();
        });


        buffers.endBatch();
        poseStack.popPose();
    }
}
