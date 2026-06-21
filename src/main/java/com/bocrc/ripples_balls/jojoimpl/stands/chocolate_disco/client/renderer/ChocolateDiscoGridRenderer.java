package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ChocolateDiscoStandEffect;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Optional;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class ChocolateDiscoGridRenderer {
    private static final int GRID_SIZE = ChocolateDiscoStandEffect.maxGridSize;

    private static BlockPos cachedOrigin;
    private static Direction cachedFacing;
    private static long cachedGameTime = Long.MIN_VALUE;
    // indexed [letter][number]
    private static final double[][] heights = new double[GRID_SIZE][GRID_SIZE];

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        StandPower standPower = StandPower.get(mc.player);
        if (standPower == null || !standPower.hasPower()) return;

        Optional<ChocolateDiscoStandEffect> effectOpt = standPower.userStandEffects
                .getEffectOfType(AddonStandEffects.CHOCOLATE_DISCO.get());
        if (effectOpt.isEmpty()) return;

        ChocolateDiscoStandEffect effect = effectOpt.get();
        Optional<BlockPos> originOpt = effect.getGridOrigin();
        if (originOpt.isEmpty()) return;
        BlockPos origin = originOpt.get();
        Direction facing = effect.getGridFacing();

        BlockPos centerCell = cellPos(origin, facing, GRID_SIZE / 2, GRID_SIZE / 2);
        if (mc.player.position().distanceToSqr(Vec3.atCenterOf(centerCell)) > 128.0 * 128.0) return;

        updateHeights(mc.level, origin, facing);

        int selL = effect.getSelectedLetter();
        int selN = effect.getSelectedNumber();
        float time = event.getRenderTick() + event.getPartialTick().getGameTimeDeltaPartialTick(true);

        PoseStack poseStack = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        poseStack.pushPose();
        poseStack.mulPose(event.getModelViewMatrix());
        poseStack.translate(-cam.x, -cam.y, -cam.z);
        PoseStack.Pose pose = poseStack.last();

        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

        renderGrid(pose, buffers, origin, facing, selL, selN, time);
        renderLabels(poseStack, buffers, mc.font, origin, facing, selL, selN);
        buffers.endBatch();

        poseStack.popPose();
    }

    private static BlockPos cellPos(BlockPos origin, Direction facing, int letter, int number) {
        return origin.relative(facing.getClockWise(), letter).relative(facing, number);
    }

    private static void updateHeights(Level level, BlockPos origin, Direction facing) {
        long gameTime = level.getGameTime();
        if (origin.equals(cachedOrigin) && facing == cachedFacing && gameTime == cachedGameTime) return;
        cachedOrigin = origin.immutable();
        cachedFacing = facing;
        cachedGameTime = gameTime;

        for (int l = 0; l < GRID_SIZE; l++) {
            for (int n = 0; n < GRID_SIZE; n++) {
                BlockPos cell = cellPos(origin, facing, l, n);
                heights[l][n] = ChocolateDiscoStandEffect.getSurfaceY(level, cell.getX(), cell.getZ(), origin.getY());
            }
        }
    }

    private static void renderGrid(PoseStack.Pose pose, MultiBufferSource.BufferSource buffers, BlockPos origin,
                                   Direction facing, int selL, int selN, float time) {
        float pulse = 0.75f + 0.25f * Mth.sin(time * 0.35f);

        VertexConsumer quads = buffers.getBuffer(RenderType.debugQuads());
        for (int l = 0; l < GRID_SIZE; l++) {
            for (int n = 0; n < GRID_SIZE; n++) {
                BlockPos cell = cellPos(origin, facing, l, n);
                double h = heights[l][n] + 0.02;
                double x = cell.getX();
                double z = cell.getZ();

                float[] color;
                if (l == selL && n == selN) color = new float[]{1.0f, 0.3f, 0.55f, 0.5f * pulse};
                else if (l == selL || n == selN) color = new float[]{1.0f, 0.78f, 0.25f, 0.22f};
                else color = new float[]{0.55f, 0.35f, 0.18f, 0.13f};

                quad(pose, quads, x, h, z, x + 1, h, z, x + 1, h, z + 1, x, h, z + 1, color);

                if (l + 1 < GRID_SIZE) {
                    skirtQuad(pose, quads, cell, cellPos(origin, facing, l + 1, n), h, heights[l + 1][n] + 0.02);
                }
                if (n + 1 < GRID_SIZE) {
                    skirtQuad(pose, quads, cell, cellPos(origin, facing, l, n + 1), h, heights[l][n + 1] + 0.02);
                }
            }
        }

        BlockPos sel = cellPos(origin, facing, selL, selN);
        double bx = sel.getX();
        double bz = sel.getZ();
        double bh = heights[selL][selN] + 0.02;
        double top = bh + 2.5;
        float[] beam = new float[]{1.0f, 0.35f, 0.6f, 0.18f * pulse};
        quad(pose, quads, bx, bh, bz + 0.5, bx + 1, bh, bz + 0.5, bx + 1, top, bz + 0.5, bx, top, bz + 0.5, beam);
        buffers.endBatch(RenderType.debugQuads());

        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (int l = 0; l < GRID_SIZE; l++) {
            for (int n = 0; n < GRID_SIZE; n++) {
                BlockPos cell = cellPos(origin, facing, l, n);
                double h = heights[l][n] + 0.04;
                double x = cell.getX();
                double z = cell.getZ();
                float[] c = l == selL && n == selN ? new float[]{1.0f, 0.4f, 0.65f, 1.0f} : new float[]{1.0f, 0.84f, 0.45f, 0.85f};

                drawLine(pose, lines, x, h, z, x + 1, h, z, c);
                drawLine(pose, lines, x, h, z + 1, x + 1, h, z + 1, c);
                drawLine(pose, lines, x, h, z, x, h, z + 1, c);
                drawLine(pose, lines, x + 1, h, z, x + 1, h, z + 1, c);

                if (l + 1 < GRID_SIZE) {
                    skirtLines(pose, lines, cell, cellPos(origin, facing, l + 1, n), h, heights[l + 1][n] + 0.04);
                }
                if (n + 1 < GRID_SIZE) {
                    skirtLines(pose, lines, cell, cellPos(origin, facing, l, n + 1), h, heights[l][n + 1] + 0.04);
                }
            }
        }
        buffers.endBatch(RenderType.lines());
    }

    private static void skirtQuad(PoseStack.Pose pose, VertexConsumer quads, BlockPos a, BlockPos b, double h1, double h2) {
        if (Math.abs(h1 - h2) <= 0.005) return;
        if (a.getX() != b.getX()) {
            double x = Math.max(a.getX(), b.getX());
            quad(pose, quads, x, h1, a.getZ(), x, h1, a.getZ() + 1, x, h2, a.getZ() + 1, x, h2, a.getZ(), new float[]{0.75f, 0.5f, 0.22f, 0.18f});
        } else {
            double z = Math.max(a.getZ(), b.getZ());
            quad(pose, quads, a.getX(), h1, z, a.getX() + 1, h1, z, a.getX() + 1, h2, z, a.getX(), h2, z, new float[]{0.75f, 0.5f, 0.22f, 0.18f});
        }
    }

    private static void skirtLines(PoseStack.Pose pose, VertexConsumer lines, BlockPos a, BlockPos b, double h1, double h2) {
        if (Math.abs(h1 - h2) <= 0.005) return;
        if (a.getX() != b.getX()) {
            double x = Math.max(a.getX(), b.getX());
            drawLine(pose, lines, x, h1, a.getZ(), x, h2, a.getZ(), new float[]{1.0f, 0.84f, 0.45f, 0.85f});
            drawLine(pose, lines, x, h1, a.getZ() + 1, x, h2, a.getZ() + 1, new float[]{1.0f, 0.84f, 0.45f, 0.85f});
        } else {
            double z = Math.max(a.getZ(), b.getZ());
            drawLine(pose, lines, a.getX(), h1, z, a.getX(), h2, z, new float[]{1.0f, 0.84f, 0.45f, 0.85f});
            drawLine(pose, lines, a.getX() + 1, h1, z, a.getX() + 1, h2, z, new float[]{1.0f, 0.84f, 0.45f, 0.85f});
        }
    }

    private static void renderLabels(PoseStack poseStack, MultiBufferSource buffers, Font font,
                                     BlockPos origin, Direction facing, int selL, int selN) {
        Vec3 forward = Vec3.atLowerCornerOf(facing.getNormal());
        Vec3 right = Vec3.atLowerCornerOf(facing.getClockWise().getNormal());
        float yRot = 180 - facing.toYRot();

        for (int l = 0; l < GRID_SIZE; l++) {
            String text = String.valueOf((char) ('A' + l));
            Vec3 pos = Vec3.atBottomCenterOf(cellPos(origin, facing, l, 0)).subtract(forward.scale(0.95));
            drawFlatLabel(poseStack, buffers, font, text, pos.x, heights[l][0] + 0.04, pos.z, yRot,
                    l == selL ? 0xFFFF66A8 : 0xFFFFE6A8);
        }
        for (int n = 0; n < GRID_SIZE; n++) {
            String text = Integer.toString(n + 1);
            Vec3 pos = Vec3.atBottomCenterOf(cellPos(origin, facing, 0, n)).subtract(right.scale(0.95));
            drawFlatLabel(poseStack, buffers, font, text, pos.x, heights[0][n] + 0.04, pos.z, yRot,
                    n == selN ? 0xFFFF66A8 : 0xFFFFE6A8);
        }
    }

    private static void drawFlatLabel(PoseStack poseStack, MultiBufferSource buffers, Font font,
                                      String text, double x, double y, double z, float yRot, int color) {
        poseStack.pushPose();
        poseStack.translate(x, y + 0.02, z);
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        poseStack.mulPose(Axis.XP.rotationDegrees(90));
        poseStack.scale(0.045f, 0.045f, 0.045f);
        font.drawInBatch(text, -font.width(text) / 2.0f, -font.lineHeight / 2.0f, color, false,
                poseStack.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, 0xF000F0);
        poseStack.popPose();
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer consumer,
                             double x1, double y1, double z1,
                             double x2, double y2, double z2,
                             double x3, double y3, double z3,
                             double x4, double y4, double z4,
                             float[] color) {
        Matrix4f matrix = pose.pose();
        consumer.addVertex(matrix, (float) x1, (float) y1, (float) z1).setColor(color[0], color[1], color[2], color[3]);
        consumer.addVertex(matrix, (float) x2, (float) y2, (float) z2).setColor(color[0], color[1], color[2], color[3]);
        consumer.addVertex(matrix, (float) x3, (float) y3, (float) z3).setColor(color[0], color[1], color[2], color[3]);
        consumer.addVertex(matrix, (float) x4, (float) y4, (float) z4).setColor(color[0], color[1], color[2], color[3]);
    }

    private static void drawLine(PoseStack.Pose pose, VertexConsumer consumer,
                                 double x1, double y1, double z1,
                                 double x2, double y2, double z2,
                                 float[] color) {
        Matrix4f matrix = pose.pose();
        Vector3f normal = new Vector3f((float) (x2 - x1), (float) (y2 - y1), (float) (z2 - z1));
        if (normal.lengthSquared() > 0f) normal.normalize();
        pose.normal().transform(normal);

        consumer.addVertex(matrix, (float) x1, (float) y1, (float) z1)
                .setColor(color[0], color[1], color[2], color[3])
                .setNormal(normal.x, normal.y, normal.z);
        consumer.addVertex(matrix, (float) x2, (float) y2, (float) z2)
                .setColor(color[0], color[1], color[2], color[3])
                .setNormal(normal.x, normal.y, normal.z);
    }
}