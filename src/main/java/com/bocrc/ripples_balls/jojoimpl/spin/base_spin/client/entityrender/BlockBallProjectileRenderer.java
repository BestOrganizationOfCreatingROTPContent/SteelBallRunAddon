package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.entityrender;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.BlockBallProjectile;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;

import com.github.standobyte.jojo.util.OOPMoment;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.List;

public class BlockBallProjectileRenderer extends SimpleEntityRenderer<BlockBallProjectile, SimpleEntityModel<BlockBallProjectile>> {

    public BlockBallProjectileRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }

    @Override
    public ResourceLocation getTextureLocation(BlockBallProjectile entity) {
        ResourceLocation texture = entity.getBlockTex();
        if (texture == null) {
            texture = getBlockTexture(entity);
            entity.setBlockTex(texture);
        }
        return texture;
    }

    private static final ResourceLocation GLASS_TEXTURE = ResourceLocation.withDefaultNamespace("textures/block/glass.png");
    public ResourceLocation getBlockTexture(BlockBallProjectile entity) {
        if (entity.getBlock() != null) {
            ResourceLocation texture = getBlockTexture(entity.getBlock().defaultBlockState());
            return texture != null ? texture : GLASS_TEXTURE;
        }
        return GLASS_TEXTURE;
    }

    @Nullable
    public static ResourceLocation getBlockTexture(BlockState blockState) {
        BakedModel blockModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(blockState);
        List<BakedQuad> quads = blockModel.getQuads(blockState, Direction.NORTH, OOPMoment.RANDOM, ModelData.EMPTY, null);
        if (!quads.isEmpty()) {
            TextureAtlasSprite sprite = quads.get(0).getSprite();
            return getSpriteTexture(sprite);
        }
        return null;
    }

    @Nullable
    public static ResourceLocation getSpriteTexture(TextureAtlasSprite sprite) {
        if (sprite != null) {
            ResourceLocation name = sprite.contents().name();
            if (name != null) {
                return name.withPath(path -> "textures/" + path + ".png");
            }
        }
        return null;
    }

    public void render(BlockBallProjectile entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (entity.tickCount >= 2 || !(this.entityRenderDispatcher.camera.getEntity().distanceToSqr(entity) < 12.25)) {
            poseStack.pushPose();
            Vec3 motion = entity.getDeltaMovement();
            if (motion.horizontalDistanceSqr() > 0.000001f) {
                float angle = Mth.lerp(partialTicks, entity.rotationDegreesO, entity.rotationDegrees) * Mth.DEG_TO_RAD;
                Vector3f axis = new Vector3f((float) motion.z, 0, (float) -motion.x).normalize();
                poseStack.rotateAround(new Quaternionf().rotateAxis(angle, axis), 0, entity.getBbHeight() / 2, 0);
            }
            super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
            poseStack.popPose();
        }
    }
}
