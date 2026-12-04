package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.layers;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.body_parts.client.BodyPartsModelParser;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.BlademailEffect;
import com.bocrc.ripples_balls.mixin.client.accessor.AgeableListModelAccessor;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectsTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import java.util.LinkedHashSet;
// TODO abstract model part getter
public class SpikesLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation TEXTURE_ID = RipplesAddon.resLoc("textures/entity/spike.png");
    private static final ResourceLocation MODEL_ID = RipplesAddon.resLoc("spike");
    private static final Direction[] FACES = Direction.values();

    public SpikesLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T livingEntity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        BlademailEffect effect = StandEffectsTarget.getEffectsTargetedBy(livingEntity, AddonStandEffects.EFFECT_BLADEMAIL.get()).findFirst().orElse(null);
        if (effect == null) return;
        StandPower standPower = effect.getUserPower();
        if (standPower == null) return;

        StandSkin skin = StandSkinsLoader.getInstance().getSkin(standPower);
        if (skin == null) return;
        LayerDefinition layerDef = skin.getModelDef(MODEL_ID);
        if (layerDef == null) return;
        ModelPart spikeRoot = layerDef.bakeRoot();
        if (!spikeRoot.hasChild("spike")) return;
        ModelPart spike = spikeRoot.getChild("spike");

        AABB bounds = livingEntity.getBoundingBox();
        int spikesPerPart = (int) Math.ceil(bounds.getXsize() * bounds.getYsize() * bounds.getZsize()) * 3;
        if (spikesPerPart <= 0) return;
        RandomSource random = RandomSource.create(livingEntity.getId());
        VertexConsumer vertices = buffer.getBuffer(RenderType.entityTranslucent(skin.getTexture(TEXTURE_ID)));
        PartRenderer renderer = new PartRenderer(spike, vertices, packedLight, spikesPerPart, random);

        M model = getParentModel();
        switch (model) {
            case HierarchicalModel<?> hierarchical -> renderer.renderPart(poseStack, hierarchical.root());
            case AgeableListModel<?> ageable -> renderAgeableParts(poseStack, ageable, renderer);
            case ListModel<?> list -> renderer.renderParts(poseStack, list.parts());
            default -> {
                var parts = new LinkedHashSet<>(BodyPartsModelParser.collectNamedParts(model).values());
                var roots = new LinkedHashSet<>(parts);
                for (ModelPart part : parts) {
                    part.children.values().forEach(child -> child.getAllParts().forEach(roots::remove));
                }
                renderer.renderParts(poseStack, roots);
            }
        }
    }

    private static void renderAgeableParts(PoseStack poses, AgeableListModel<?> model, PartRenderer renderer) {
        AgeableListModelAccessor parts = (AgeableListModelAccessor) model;
        if (!model.young) {
            renderer.renderParts(poses, parts.ripples_balls$headParts());
            renderer.renderParts(poses, parts.ripples_balls$bodyParts());
            return;
        }
        poses.pushPose();
        if (parts.ripples_balls$scaleHead()) {
            float scale = 1.5F / parts.ripples_balls$babyHeadScale();
            poses.scale(scale, scale, scale);
        }
        poses.translate(0, parts.ripples_balls$babyYHeadOffset() / 16F, parts.ripples_balls$babyZHeadOffset() / 16F);
        renderer.renderParts(poses, parts.ripples_balls$headParts());
        poses.popPose();

        poses.pushPose();
        float scale = 1F / parts.ripples_balls$babyBodyScale();
        poses.scale(scale, scale, scale);
        poses.translate(0, parts.ripples_balls$bodyYOffset() / 16F, 0);
        renderer.renderParts(poses, parts.ripples_balls$bodyParts());
        poses.popPose();
    }

    private record PartRenderer(ModelPart spike, VertexConsumer vertices, int packedLight, int spikesPerPart, RandomSource random) {
        private void renderParts(PoseStack poses, Iterable<ModelPart> parts) {
            for (ModelPart part : parts) {
                renderPart(poses, part);
            }
        }

        private void renderPart(PoseStack poses, ModelPart part) {
            if (!part.visible) return;

            poses.pushPose();
            part.translateAndRotate(poses);
            if (!part.skipDraw && !part.isEmpty()) {
                for (int i = 0; i < spikesPerPart; i++) {
                    ModelPart.Cube cube = part.getRandomCube(random);
                    if (cube.minX < cube.maxX && cube.minY < cube.maxY && cube.minZ < cube.maxZ) {
                        renderSpike(poses, cube);
                    }
                }
            }
            renderParts(poses, part.children.values());
            poses.popPose();
        }

        private void renderSpike(PoseStack poses, ModelPart.Cube cube) {
            Direction face = FACES[random.nextInt(FACES.length)];
            float u = random.nextFloat();
            float v = random.nextFloat();
            float x;
            float y;
            float z;
            switch (face.getAxis()) {
                case X -> {
                    x = face == Direction.EAST ? cube.maxX : cube.minX;
                    y = Mth.lerp(u, cube.minY, cube.maxY);
                    z = Mth.lerp(v, cube.minZ, cube.maxZ);
                }
                case Y -> {
                    x = Mth.lerp(u, cube.minX, cube.maxX);
                    y = face == Direction.UP ? cube.maxY : cube.minY;
                    z = Mth.lerp(v, cube.minZ, cube.maxZ);
                }
                case Z -> {
                    x = Mth.lerp(u, cube.minX, cube.maxX);
                    y = Mth.lerp(v, cube.minY, cube.maxY);
                    z = face == Direction.SOUTH ? cube.maxZ : cube.minZ;
                }
                default -> throw new IllegalStateException("Unexpected axis: " + face.getAxis());
            }

            poses.pushPose();
            poses.translate(x / 16F, y / 16F, z / 16F);
            Vec3 center = new Vec3((cube.maxX - cube.minX) / 2, (cube.maxY - cube.minY) / 2,(cube.maxZ - cube.minZ) / 2);
            Vec3 vecToCenter = (new Vec3(x, y, z)).vectorTo(center).reverse().normalize();
            poses.mulPose(new Quaternionf().rotationTo(0, -1, 0, (float) vecToCenter.x(), (float) vecToCenter.y(), (float) vecToCenter.z()));
            poses.translate(-spike.x / 16F, -spike.y / 16F, -spike.z / 16F);
            spike.render(poses, vertices, packedLight, OverlayTexture.NO_OVERLAY);
            poses.popPose();
        }
    }
}
