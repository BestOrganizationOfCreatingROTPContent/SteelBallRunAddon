package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.client.renderer;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ChocolateDiscoStandEffect;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;


@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class ChocolateDiscoGridRenderer {
    private static final int GRID_SIZE = ChocolateDiscoStandEffect.maxGridSize;

    // indexed [letter][number]
    private static double[][] heights = new double[GRID_SIZE][GRID_SIZE];

    private static final RenderType GRID_QUADS = RenderType.create(RipplesAddon.MOD_ID + ":chocolate_disco_grid", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, true,
            RenderType.CompositeState.builder()
                    .setShaderState(RenderStateShard.POSITION_COLOR_SHADER)
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                    .createCompositeState(false));

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        boolean beforeWater = event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES;
        if (!beforeWater && event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        StandPower viewerPower = StandPower.get(mc.player);
        if(viewerPower == null || !viewerPower.hasPower()) return;

        float time = event.getRenderTick() + event.getPartialTick().getGameTimeDeltaPartialTick(true);
        PoseStack poseStack = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        var buffers = mc.renderBuffers().bufferSource();

        for (Player user : mc.level.players()) {
            StandPower standPower = StandPower.get(user);
            ChocolateDiscoStandEffect effect = standPower != null && standPower.hasPower()? standPower.userStandEffects.getEffectOfType(AddonStandEffects.CHOCOLATE_DISCO.get()).orElse(null): null;
            if (effect == null || effect.getGridOrigin().isEmpty()) continue;
            BlockPos origin = effect.getGridOrigin().get();
            Direction facing = effect.getGridFacing();
            if (mc.player.position().distanceToSqr(Vec3.atCenterOf(cellPos(origin, facing, GRID_SIZE / 2, GRID_SIZE / 2))) > 128.0 * 128.0) continue;

            var cached = effect.clientHeights;
            if (cached == null
                    || !origin.equals(cached.origin())
                    || facing != cached.facing()
                    || mc.level.getGameTime() != cached.gameTime()) {
                cached = new ChocolateDiscoStandEffect.GridHeights(origin.immutable(), facing, mc.level.getGameTime(), ChocolateDiscoStandEffect.scanGridHeights(mc.level, origin, facing));
                effect.clientHeights = cached;
            }
            heights = cached.values();

            poseStack.pushPose();
            poseStack.translate(-cam.x, -cam.y, -cam.z);
            if (!beforeWater && Minecraft.useShaderTransparency()) mc.levelRenderer.getTranslucentTarget().bindWrite(false);
            renderGrid(poseStack.last(), buffers, mc.level, cam, origin, facing, effect.getSelectedLetter(), effect.getSelectedNumber(), time, beforeWater);
            if (beforeWater) renderLabels(poseStack, buffers, mc.font, origin, facing, effect.getSelectedLetter(), effect.getSelectedNumber());
            buffers.endBatch();
            if (!beforeWater && Minecraft.useShaderTransparency()) mc.getMainRenderTarget().bindWrite(false);
            poseStack.popPose();
        }
    }

    private static BlockPos cellPos(BlockPos origin, Direction facing, int letter, int number) { return ChocolateDiscoStandEffect.cellPos(origin, facing, letter, number); }

    private static void renderGrid(PoseStack.Pose pose, MultiBufferSource.BufferSource buffers, Level level, Vec3 cam, BlockPos origin,
                                   Direction facing, int selL, int selN, float time, boolean beforeWater) {
        float pulse = 0.75f + 0.25f * Mth.sin(time * 0.35f);

        VertexConsumer quads = buffers.getBuffer(GRID_QUADS);
        for (int l = 0; l < GRID_SIZE; l++) {
            for (int n = 0; n < GRID_SIZE; n++) {
                BlockPos cell = cellPos(origin, facing, l, n);
                if (level.getFluidState(new BlockPos(cell.getX(), (int) Math.ceil(heights[l][n]), cell.getZ())).isEmpty() == beforeWater) continue;
                double h = heights[l][n] + 0.02;
                double x = cell.getX();
                double z = cell.getZ();

                float[] color;
                if (l == selL && n == selN)      color = new float[]{1.0f, 0.3f, 0.55f, 0.5f * pulse};
                else if (l == selL || n == selN) color = new float[]{1.0f, 0.78f, 0.25f, 0.22f};
                else                             color = new float[]{0.55f, 0.35f, 0.18f, 0.13f};

                BlockPos floor = new BlockPos(cell.getX(), (int) Math.ceil(heights[l][n]) - 1, cell.getZ());
                VoxelShape shape = level.getBlockState(floor).getShape(level, floor);
                if (shape.isEmpty())
                    quad(pose, quads, x, h, z, x + 1, h, z, x + 1, h, z + 1, x, h, z + 1, color);
                else for (AABB box : shape.toAabbs()) {
                    double y = floor.getY() + box.maxY + 0.02;
                    quad(pose, quads, x + box.minX, y, z + box.minZ, x + box.maxX, y, z + box.minZ,
                            x + box.maxX, y, z + box.maxZ, x + box.minX, y, z + box.maxZ, color);
                }
            }
        }

        buffers.endBatch(GRID_QUADS);

        if (!beforeWater) {
            VertexConsumer beamQuads = buffers.getBuffer(GRID_QUADS);
            BlockPos sel = cellPos(origin, facing, selL, selN);
            double selX = sel.getX();
            double selZ = sel.getZ();
            double baseY = heights[selL][selN] + 0.02;
            double topY = baseY + 1.5;
            double centerX = selX + 0.5;
            double centerZ = selZ + 0.5;
            double dx = cam.x - centerX;
            double dz = cam.z - centerZ;
            double len = Math.max(Math.sqrt(dx * dx + dz * dz), 0.0001);
            double rx = -dz / len * 0.3;
            double rz = dx / len * 0.3;
            quad(pose, beamQuads, centerX - rx, baseY, centerZ - rz, centerX + rx, baseY, centerZ + rz, centerX + rx, topY, centerZ + rz, centerX - rx, topY, centerZ - rz, new float[]{1.0f, 0.35f, 0.6f, 0.18f * pulse});
            buffers.endBatch(GRID_QUADS);
            return;
        }

        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (int l = 0; l < GRID_SIZE; l++) {
            for (int n = 0; n < GRID_SIZE; n++) {
                BlockPos cell = cellPos(origin, facing, l, n);
                double h = heights[l][n] + 0.04;
                double x = cell.getX();
                double z = cell.getZ();
                float[] c = l == selL && n == selN ? new float[]{1.0f, 0.4f, 0.65f, 1.0f} : new float[]{1.0f, 0.84f, 0.45f, 1.0f};

                BlockPos floor = new BlockPos(cell.getX(), (int) Math.ceil(heights[l][n]) - 1, cell.getZ());
                VoxelShape shape = level.getBlockState(floor).getShape(level, floor);
                if (shape.isEmpty()) {
                    drawLine(pose, lines, x, h, z, x + 1, h, z, c);
                    drawLine(pose, lines, x, h, z + 1, x + 1, h, z + 1, c);
                    drawLine(pose, lines, x, h, z, x, h, z + 1, c);
                    drawLine(pose, lines, x + 1, h, z, x + 1, h, z + 1, c);
                }
                else {
                    Vec3 mid = shape.bounds().getCenter();
                    shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> drawLine(pose, lines,
                            x + x1 + Math.signum(x1 - mid.x) * 0.01, floor.getY() + y1 + Math.signum(y1 - mid.y) * 0.03, z + z1 + Math.signum(z1 - mid.z) * 0.01,
                            x + x2 + Math.signum(x2 - mid.x) * 0.01, floor.getY() + y2 + Math.signum(y2 - mid.y) * 0.03, z + z2 + Math.signum(z2 - mid.z) * 0.01, c));
                }
            }
        }

        buffers.endBatch(RenderType.lines());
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