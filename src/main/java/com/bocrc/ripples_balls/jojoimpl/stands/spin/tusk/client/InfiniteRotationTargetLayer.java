package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.body_parts.client.BodyPartsModelParser;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.effect.InfiniteRotationEffect;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectsTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.LinkedHashSet;

// TODO use abstract model part getter
public class InfiniteRotationTargetLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    public InfiniteRotationTargetLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, T entity, float v, float v1, float v2, float v3, float v4, float v5) {
        if (entity.isInvisible()) return;
        InfiniteRotationEffect effect = StandEffectsTarget.getEffectsTargetedBy(entity, AddonStandEffects.INFINITE_ROTATION.get()).findFirst().orElse(null);
        if (effect == null) return;
        M model = getParentModel();
        RandomSource random = RandomSource.create(entity.getId());
        switch (model) {
//            case HierarchicalModel<?> hierarchical -> renderer.renderPart(poseStack, hierarchical.root());
//            case AgeableListModel<?> ageable -> renderAgeableParts(poseStack, ageable, renderer);
            case ListModel<?> list -> rotateParts(Direction.Axis.getRandom(random), list.parts());
            default -> {
                var parts = new LinkedHashSet<>(BodyPartsModelParser.collectNamedParts(model).values());
                var roots = new LinkedHashSet<>(parts);
                for (ModelPart part : parts) {
                    part.children.values().forEach(child -> child.getAllParts().forEach(roots::remove));
                }
                rotateParts(Direction.Axis.getRandom(random), parts);
            }
        }
    }

    private void rotateParts(Direction.Axis axis, Iterable<ModelPart> parts) {
        for (ModelPart part : parts) {
            switch (axis) {
                case X:
                    part.xRot++;
                    return;
                case Y:
                    part.yRot++;
                    return;
                case Z:
                    part.zRot++;
                    return;
                default:
                    throw new RuntimeException("Unknown axis");
            }
        }

    }
}
