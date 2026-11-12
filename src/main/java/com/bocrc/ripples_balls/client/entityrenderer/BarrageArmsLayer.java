package com.bocrc.ripples_balls.client.entityrenderer;

import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.github.standobyte.jojo.client.firstperson.FirstPersonModelLayer;
import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import com.github.standobyte.jojo.config.RotpConfig.ClothesArmorPriority;
import com.github.standobyte.jojo.core.JojoMod;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.mechanics.clothes.client.layer.ClothesModelEntry;
import com.github.standobyte.jojo.mechanics.clothes.client.layer.ClothesModelLoader;
import com.github.standobyte.jojo.mechanics.clothes.client.layer.HumanoidClothesModel;
import com.github.standobyte.jojo.mechanics.clothes.client.layer.HumanoidClothesRSExtension;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSlotType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.joml.Vector3f;

import java.util.*;

public abstract class BarrageArmsLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> implements FirstPersonModelLayer {
    private static final Random RANDOM = new Random();
    private final Map<LivingEntity, BarrageArms> _barrageArms = new WeakHashMap<>();
    private final HumanoidModel<T> _armorModel;

    protected BarrageArmsLayer(RenderLayerParent<T, M> renderer, HumanoidModel<T> armorModel) {
        super(renderer);
        this._armorModel = armorModel;
    }

    protected abstract boolean isBarraging(T entity);


    protected static class Swing {
        public HumanoidArm side;
        public float startTick;
        public float up = (RANDOM.nextFloat() - 0.5f) * 6;
        public float out = RANDOM.nextFloat() * 3;
        public float front = RANDOM.nextFloat() * 3;
        public float zRot = (RANDOM.nextFloat() - 0.5F) * .6f;

        Swing(HumanoidArm side, float startTick) {
            this.side = side;
            this.startTick = startTick;
        }
    }

    private static class BarrageArms {
        List<Swing> swings = new ArrayList<>();
        float lastSpawnTick = -1;
        HumanoidArm nextSide = HumanoidArm.RIGHT;
    }


    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        float now = entity.tickCount + partialTick;
        boolean barraging = isBarraging(entity);
        if (barraging) {
            if (!_barrageArms.containsKey(entity)) {
                _barrageArms.put(entity, new BarrageArms());
            }
            BarrageArms arms = _barrageArms.get(entity);
            if (arms.lastSpawnTick < 0 || now < arms.lastSpawnTick || now - arms.lastSpawnTick > 3) {
                arms.lastSpawnTick = now;
            }
            while (now - arms.lastSpawnTick >= 0.5f) {
                arms.lastSpawnTick += 0.5f;
                arms.swings.add(new Swing(arms.nextSide, arms.lastSpawnTick));
                arms.nextSide = arms.nextSide.getOpposite();
            }
        }
        if (!_barrageArms.containsKey(entity)) return;

        _barrageArms.get(entity).swings.removeIf(swing -> now < swing.startTick || now - swing.startTick >= 3);
        if (_barrageArms.get(entity).swings.isEmpty()) {
            if (!barraging) {
                _barrageArms.remove(entity);
            }
            return;
        }

        Vector3f look = new Vector3f(0, 0, -1).rotateX(headPitch * Mth.DEG_TO_RAD).rotateY(netHeadYaw * Mth.DEG_TO_RAD);
        for (Swing swing : _barrageArms.get(entity).swings) {
            if (!LivingBodyPartsData.hasPart(entity, BodyPartType.fromArm(swing.side))) continue;
            float amount = Mth.sin((now - swing.startTick) / 3 * Mth.PI);
            ModelPart arm = swing.side == HumanoidArm.RIGHT ? getParentModel().rightArm : getParentModel().leftArm;

            PartPose armPose = arm.storePose();
            boolean armVisible = arm.visible;
            poseArm(arm, swing, amount, look, netHeadYaw, headPitch);
            arm.visible = true;
            renderArm(arm, swing.side, poseStack, bufferSource, packedLight, entity, (int) (150 * amount));
            arm.loadPose(armPose);
            arm.visible = armVisible;
        }
    }

    protected void poseArm(ModelPart arm, Swing swing, float amount, Vector3f look, float netHeadYaw, float headPitch) {
        float sign = swing.side == HumanoidArm.RIGHT ? -1 : 1;
        arm.x = sign * (5 + swing.out) + look.x * (swing.front + 5 * amount);
        arm.y = 2 + swing.up + look.y * (swing.front + 5 * amount);
        arm.z = look.z * (swing.front + 5 * amount);
        arm.xRot = headPitch * Mth.DEG_TO_RAD - Mth.HALF_PI;
        arm.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        arm.zRot = sign * swing.zRot * amount;
    }

    protected void renderArm(ModelPart arm, HumanoidArm side, PoseStack poseStack, MultiBufferSource bufferSource, int light, T entity, int alpha) {
        int color = FastColor.ARGB32.color(alpha, 0xFFFFFF);
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityTranslucent(getTextureLocation(entity)));
        arm.render(poseStack, buffer, light, OverlayTexture.NO_OVERLAY, color);

        if (getParentModel() instanceof PlayerModel<?> playerModel) {
            ModelPart sleeve = side == HumanoidArm.RIGHT ? playerModel.rightSleeve : playerModel.leftSleeve;
            if (sleeve.visible) {
                PartPose sleevePose = sleeve.storePose();
                sleeve.copyFrom(arm);
                sleeve.render(poseStack, buffer, light, OverlayTexture.NO_OVERLAY, color);
                sleeve.loadPose(sleevePose);
            }
        }

        renderClothesArm(side, poseStack, bufferSource, light, entity, color);
        renderArmorArm(arm, side, poseStack, bufferSource, light, entity, alpha);
    }

    private void renderClothesArm(HumanoidArm side, PoseStack poseStack, MultiBufferSource bufferSource, int light, T entity, int color) {
        HumanoidClothesRSExtension clothes = HumanoidClothesRSExtension.getCurRenderData();
        ClothesModelLoader clothesModels = ClothesModelLoader.getInstance();
        if (clothes == null || clothesModels == null) return;

        boolean armorFirst = JojoMod.config.getCommon().clothesArmorPriority.get() == ClothesArmorPriority.ARMOR;
        for (ClothesSlotType piece : ClothesSlotType.values()) {
            EquipmentSlot armorSlot = switch (piece) {
                case HEAD -> EquipmentSlot.HEAD;
                case CHEST -> EquipmentSlot.CHEST;
                case LEGS -> EquipmentSlot.LEGS;
                case FEET -> EquipmentSlot.FEET;
            };
            if (armorFirst && !entity.getItemBySlot(armorSlot).isEmpty()) continue;

            ItemStack clothesItem = clothes.items.get(piece);
            if (clothesItem.isEmpty()) continue;
            var clothesComponent = clothesItem.get(ModItemDataComponents.CLOTHES_PIECE.get());
            if (clothesComponent == null) continue;
            var clothesPiece = clothesComponent.getPiece();
            if (clothesPiece == null) continue;
            ClothesModelEntry modelEntry = clothesModels.getClothesModelEntry(clothesPiece.modelId.location());
            if (modelEntry == null) continue;

            HumanoidClothesModel clothesModel = modelEntry.getModel();
            clothesModel.setClothesPartsVisibility(clothes.slimModel, piece);
            clothesModel.poseClothes(getParentModel());
            VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityTranslucent(clothesPiece.textureActualPath));
            if (side == HumanoidArm.RIGHT) {
                clothesModel.rightArm.render(poseStack, buffer, light, OverlayTexture.NO_OVERLAY, color);
                clothesModel.rightArmSlim.render(poseStack, buffer, light, OverlayTexture.NO_OVERLAY, color);
            } else {
                clothesModel.leftArm.render(poseStack, buffer, light, OverlayTexture.NO_OVERLAY, color);
                clothesModel.leftArmSlim.render(poseStack, buffer, light, OverlayTexture.NO_OVERLAY, color);
            }
        }
    }

    private void renderArmorArm(ModelPart arm, HumanoidArm side, PoseStack poseStack, MultiBufferSource bufferSource, int light, T entity, int alpha) {
        if (FirstPersonRender.isRenderingFirstPersonAnim) return;
        ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!(stack.getItem() instanceof ArmorItem armorItem) || armorItem.getEquipmentSlot() != EquipmentSlot.CHEST)
            return;

        getParentModel().copyPropertiesTo(_armorModel);
        if (!(ClientHooks.getArmorModel(entity, stack, EquipmentSlot.CHEST, _armorModel) instanceof HumanoidModel<?> model))
            return;
        ModelPart armorArm = side == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        PartPose armorArmPose = armorArm.storePose();
        boolean armorArmVisible = armorArm.visible;
        armorArm.copyFrom(arm);
        armorArm.visible = true;

        IClientItemExtensions extensions = IClientItemExtensions.of(stack);
        int fallbackColor = extensions.getDefaultDyeColor(stack);
        List<ArmorMaterial.Layer> layers = armorItem.getMaterial().value().layers();
        for (int i = 0; i < layers.size(); i++) {
            int tint = extensions.getArmorLayerTintColor(stack, entity, layers.get(i), i, fallbackColor);
            if (tint == 0) continue;
            ResourceLocation texture = ClientHooks.getArmorTexture(entity, stack, layers.get(i), false, EquipmentSlot.CHEST);
            armorArm.render(poseStack, bufferSource.getBuffer(RenderType.entityTranslucent(texture)), light, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.color(alpha, tint));
        }

        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim != null) {
            TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager().getAtlas(Sheets.ARMOR_TRIMS_SHEET).getSprite(trim.outerTexture(armorItem.getMaterial()));
            VertexConsumer buffer = sprite.wrap(bufferSource.getBuffer(RenderType.entityTranslucent(Sheets.ARMOR_TRIMS_SHEET)));
            armorArm.render(poseStack, buffer, light, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.color(alpha, 0xFFFFFF));
        }

        armorArm.loadPose(armorArmPose);
        armorArm.visible = armorArmVisible;
    }

    @Override
    public void renderHandFirstPerson(HumanoidArm side, PoseStack poseStack, MultiBufferSource buffer, int light, LivingEntity entity, LivingEntityRenderer<?, ?> entityRenderer, float partialTick) {

    }

}
