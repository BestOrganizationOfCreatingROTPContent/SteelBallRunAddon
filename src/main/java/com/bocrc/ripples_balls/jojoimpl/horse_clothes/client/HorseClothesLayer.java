package com.bocrc.ripples_balls.jojoimpl.horse_clothes.client;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesInventory;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlate;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.StoryCharacterJpName;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesDataComponent;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesPiece;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSet;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.StoryCharacter;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class HorseClothesLayer<T extends AbstractHorse, M extends HorseModel<T>> extends RenderLayer<T, M> {
    public HorseClothesLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T horse, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (horse.isInvisible() || horse.isBaby() || !horse.hasData(AddonDataAttachmentTypes.HORSE_CLOTHES)) return;
        HorseClothesInventory clothes = horse.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
        M parent = getParentModel();
        int overlay = LivingEntityRenderer.getOverlayCoords(horse, 0);

        for (int slot = 0; slot < clothes.getSlots(); slot++) {
            ClothesModel model = getModel(clothes.getStackInSlot(slot), horse);
            if (model == null) continue;
            ModelPart root = model.root();

            VertexConsumer vertices = buffer.getBuffer(RenderType.entityCutoutNoCull(model.texture()));
            switch (HorseClothesInventory.bodyPartOf(slot)) {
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

    public static void renderPart(ModelPart root, String name, ModelPart vanillaPart, PoseStack poseStack, VertexConsumer vertices, int packedLight, int overlay) {
        if (!root.hasChild(name)) return;
        ModelPart part = root.getChild(name);
        part.copyFrom(vanillaPart);
        part.render(poseStack, vertices, packedLight, overlay);
    }

    public record ClothesModel(ModelPart root, ResourceLocation texture) {}

    @Nullable
    public static ClothesModel getModel(ItemStack item, Mob mount) {
        if (item.isEmpty()) return null;
        NumberPlate plate = item.get(AddonItemComponents.NUMBER_PLATE);
        if (plate != null) {
            ModelPart root = RotpGeckoModelLoader.getInstance().getModelContainer(NumberPlateTexture.getModelId(mount)).getModelRoot();
            return root != null ? new ClothesModel(root, NumberPlateTexture.getTexture(mount, plate)) : null;
        }
        ClothesPiece piece = getPiece(item);
        if (piece == null) return null;
        ModelPart root = RotpGeckoModelLoader.getInstance().getModelContainer(piece.modelId.location()).getModelRoot();
        return root != null ? new ClothesModel(root, piece.textureActualPath) : null;
    }

    public static ClothesPiece getPiece(ItemStack item) {
        ClothesDataComponent clothes = item.get(ModItemDataComponents.CLOTHES_PIECE);
        if (clothes == null) return null;
        ClothesPiece piece = clothes.getPiece();
        return piece == null || piece.modelId.equals(ClothesPiece.DEFAULT_SKIN_MODEL) ? null : piece;
    }

    public static ResourceLocation getHorseTexture(Mob mount) {
        Holder<ClothesSet> clothesSet = getClothesSetByName(mount);
        return clothesSet != null ? getCoat(mount, clothesSet) : null;
    }

    public static Holder<ClothesSet> getClothesSetByName(Mob mount) {
        TagKey<ClothesSet> clothesTag = HorseClothesInventory.getClothesTag(mount);
        if (clothesTag == null || !mount.hasCustomName()) return null;
        String name = mount.getCustomName().getString();

        for (Holder<ClothesSet> clothesSet : mount.level().registryAccess().registryOrThrow(JojoRegistries.CLOTHES_SETS_REG_KEY).getTagOrEmpty(clothesTag)) {
            StoryCharacter character = clothesSet.value().getCharacter().value();
            if (name.equalsIgnoreCase(character.getName(false).getString()) || name.equals(((StoryCharacterJpName) character).ripples_balls$getNameJp())) {
                if (getCoat(mount, clothesSet) != null) {
                    return clothesSet;
                }
            }
        }
        return null;
    }

    public static ResourceLocation getCoat(Mob mount, Holder<ClothesSet> clothesSet) {
        TagKey<ClothesSet> clothesTag = HorseClothesInventory.getClothesTag(mount);
        ResourceLocation coat = clothesSet.value().getCharacter().unwrapKey().orElseThrow().location().withPath(p -> "textures/clothes/" + clothesTag.location().getPath() + "/" + p + "_coat.png");
        TextureManager textures = Minecraft.getInstance().getTextureManager();
        textures.getTexture(coat);
        return textures.getTexture(coat, MissingTextureAtlasSprite.getTexture()) != MissingTextureAtlasSprite.getTexture() ? coat : null;
    }
}