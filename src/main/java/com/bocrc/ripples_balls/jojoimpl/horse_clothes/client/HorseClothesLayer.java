package com.bocrc.ripples_balls.jojoimpl.horse_clothes.client;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesInventory;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.StoryCharacterJpName;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesPiece;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSet;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSlotType;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.StoryCharacter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.item.ItemStack;

public class HorseClothesLayer extends RenderLayer<Horse, HorseModel<Horse>> {
    public HorseClothesLayer(RenderLayerParent<Horse, HorseModel<Horse>> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Horse horse, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (horse.isInvisible() || horse.isBaby() || !horse.hasData(AddonDataAttachmentTypes.HORSE_CLOTHES)) return;
        HorseClothesInventory clothes = horse.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
        HorseModel<Horse> parent = getParentModel();
        int overlay = LivingEntityRenderer.getOverlayCoords(horse, 0);

        for (int slot = 0; slot < clothes.getSlots(); slot++) {
            ClothesPiece piece = getPiece(clothes.getStackInSlot(slot));
            if (piece == null) continue;
            ModelPart root = RotpGeckoModelLoader.getInstance().getModelContainer(piece.modelId.location()).getModelRoot();
            if (root == null) continue;

            VertexConsumer vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(piece.textureActualPath));
            switch (HorseClothesInventory.SLOTS.get(slot)) {
                case HEAD -> {
                    renderPart(root, "head_parts", parent.headParts, poseStack, vertices, packedLight, overlay);
                }
                case CHEST -> {
                    if (root.hasChild("body") && root.getChild("body").hasChild("saddle")) {
                        root.getChild("body").getChild("saddle").visible = horse.isSaddled();
                    }
                    renderPart(root, "body", parent.body, poseStack, vertices, packedLight, overlay);
                }
                case LEGS -> {
                    renderPart(root, "left_front_leg", parent.leftFrontLeg, poseStack, vertices, packedLight, overlay);
                    renderPart(root, "right_front_leg", parent.rightFrontLeg, poseStack, vertices, packedLight, overlay);
                    renderPart(root, "left_hind_leg", parent.leftHindLeg, poseStack, vertices, packedLight, overlay);
                    renderPart(root, "right_hind_leg", parent.rightHindLeg, poseStack, vertices, packedLight, overlay);
                }
                default -> {}
            }
        }
    }

    private static void renderPart(ModelPart root, String name, ModelPart vanillaPart, PoseStack poseStack, VertexConsumer vertices, int packedLight, int overlay) {
        if (!root.hasChild(name)) return;
        ModelPart part = root.getChild(name);
        part.copyFrom(vanillaPart);
        part.render(poseStack, vertices, packedLight, overlay);
    }

    private static ClothesPiece getPiece(ItemStack item) {
        if (item.isEmpty()) return null;
        ClothesPiece piece = item.get(ModItemDataComponents.CLOTHES_PIECE).getPiece();
        return piece == null || piece.modelId.equals(ClothesPiece.DEFAULT_SKIN_MODEL) ? null : piece;
    }

    public static ResourceLocation getHorseTexture(Horse horse) {
        Holder<ClothesSet> clothesSet = getClothesSetByName(horse);
        if (clothesSet == null) return null;
        return clothesSet.value().getCharacter().unwrapKey().orElseThrow().location().withPath(p -> "textures/clothes/horse/" + p + "_coat.png");
    }

    public static Holder<ClothesSet> getClothesSetByName(Horse horse) {
        if (!horse.hasCustomName()) return null;
        String name = horse.getCustomName().getString();

        for (Holder<ClothesSet> clothesSet : horse.level().registryAccess().registryOrThrow(JojoRegistries.CLOTHES_SETS_REG_KEY).getTagOrEmpty(AddonTags.Clothes.HORSE)) {
            ClothesPiece piece = clothesSet.value().getPiece(ClothesSlotType.CHEST);
            if (piece == null || piece.modelId.equals(ClothesPiece.DEFAULT_SKIN_MODEL)) continue;

            Holder<StoryCharacter> character = clothesSet.value().getCharacter();
            if (name.equalsIgnoreCase(character.value().getName(false).getString()) || name.equals(((StoryCharacterJpName) character.value()).ripples_balls$getNameJp())) {
                return clothesSet;
            }
        }
        return null;
    }
}