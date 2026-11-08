package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.entityrender;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.GyroHolsterBalls;
import com.github.standobyte.jojo.client.entityanim.IHumanoidAnimModel;
import com.github.standobyte.jojo.client.entityanim.player.PlayerAnimRigLoad;
import com.github.standobyte.jojo.client.entityrender.ModelPartWithName;
import com.github.standobyte.jojo.client.entityrender.ModelWithExtraFeatures;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.ResourceModelEntry;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.mechanics.clothes.client.layer.ClothesModelEntry;
import com.github.standobyte.jojo.mechanics.clothes.client.layer.ClothesModelLoader;
import com.github.standobyte.jojo.mechanics.clothes.client.layer.HumanoidClothesModel;
import com.github.standobyte.v1_21_4_stuff.missingmethods.Model_1_21_2plus;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class GyroHolsterBallsLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public static final Map<Entity, List<ItemStack>> REMOTE_BALLS = new WeakHashMap<>();
    private static final ResourceLocation TEXTURE = RipplesAddon.resLoc("textures/item/steel_ball_uncolored.png");
    private final ResourceModelEntry ballModel;
    private static final String[] HOLSTER_BONES = { "holster_ball_right", "holster_ball_left" };

    public GyroHolsterBallsLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
        this.ballModel = RotpGeckoModelLoader.getInstance().getModelContainer(RipplesAddon.resLoc("steel_ball_no_visuals"));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!entity.isInvisible() && entity instanceof Player player && GyroHolsterBalls.hasHolsters(player)) {
            List<ItemStack> balls = player == Minecraft.getInstance().player ? GyroHolsterBalls.getHolsterBalls(player) : REMOTE_BALLS.get(player);
            ModelPart ballRoot = ballModel.getModelRoot();
            ClothesModelLoader clothesModels = ClothesModelLoader.getInstance();
            if (balls != null && ballRoot != null && clothesModels != null) {
                ClothesModelEntry clothesEntry = clothesModels.getClothesModelEntry(RipplesAddon.resLoc("gyro_zeppeli"));
                if (clothesEntry != null) {
                    HumanoidClothesModel clothesModel = clothesEntry.getModel();
                    Model_1_21_2plus clothesParts = (Model_1_21_2plus) clothesModel;
                    ModelPart chestPart = clothesParts.jojo_ripples$getAnyDescendantWithName("slot1_body").orElse(null);
                    if (chestPart != null) {
                        clothesModel.poseClothes(getParentModel());
                        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0);
                        VertexConsumer vertexBuilder = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
                        for (int i = 0; i < balls.size() && i < HOLSTER_BONES.length; i++) {
                            ModelPart holster = clothesParts.jojo_ripples$getAnyDescendantWithName(HOLSTER_BONES[i]).orElse(null);
                            if (holster != null) {
                                int color = FastColor.ARGB32.opaque(balls.get(i).getOrDefault(DataComponents.DYED_COLOR, new DyedItemColor(0xFFFFFF, true)).rgb());
                                poseStack.pushPose();
                                if (((IHumanoidAnimModel) getParentModel()).jojo_rippes$isPlayingAnimation()) {
                                    for (ModelPartWithName part : ((ModelWithExtraFeatures) PlayerAnimRigLoad.getModel()).jojo_ripples$getPathToModelPart("torso_lower")) {
                                        part.part().translateAndRotate(poseStack);
                                    }
                                    poseStack.translate(0, -0.375F, 0);
                                } else {
                                    clothesModel.body.translateAndRotate(poseStack);
                                }
                                chestPart.translateAndRotate(poseStack);
                                holster.translateAndRotate(poseStack);
                                poseStack.scale(0.5F, 0.5F, 0.5F);
                                poseStack.translate(0, -21.5F / 16, 0);
                                ballRoot.render(poseStack, vertexBuilder, packedLight, overlay, 0xFF000000 | color);
                                poseStack.popPose();
                            }
                        }
                    }
                }
            }
        }
    }
}
