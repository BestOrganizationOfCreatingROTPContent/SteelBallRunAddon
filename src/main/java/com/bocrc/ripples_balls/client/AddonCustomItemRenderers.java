package com.bocrc.ripples_balls.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.renderitem.AchievementIconRenderer;
import com.bocrc.ripples_balls.client.renderitem.RevolverRenderer;
import com.bocrc.ripples_balls.client.renderitem.ShotgunRenderer;
import com.bocrc.ripples_balls.client.renderitem.WinchesterRenderer;
import com.bocrc.ripples_balls.client.renderitem.RingoClockRenderer;
import com.bocrc.ripples_balls.client.renderitem.SteelBallRenderer;
import com.bocrc.ripples_balls.client.renderitem.WreckingBallRenderer;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.client.NumberPlateItemRenderer;
import com.bocrc.ripples_balls.item.DetonatorItem;
import com.github.standobyte.jojo.client.itemrender.custommodel.BakedCustomModel;
import com.github.standobyte.jojo.client.itemrender.custommodel.CustomItemRenderer;
import com.github.standobyte.jojo.client.itemrender.custommodel.ItemRendererProvider;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Map;
import java.util.function.UnaryOperator;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class AddonCustomItemRenderers {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void registerItemRenderers(RegisterClientExtensionsEvent event) {
        Minecraft mc = Minecraft.getInstance();
        event.registerItem(new ItemRendererProvider(() -> new SteelBallRenderer(mc)), AddonItems.STEEL_BALL);
        event.registerItem(new ItemRendererProvider(() -> new WreckingBallRenderer(mc)), AddonItems.WRECKING_BALL);

        ItemProperties.register(AddonItems.SAINTS_EYE.get(), RipplesAddon.resLoc("count"), (itemStack, clientWorld, livingEntity, seed) ->
                livingEntity != null? itemStack.getCount(): 1);
        ItemProperties.register(AddonItems.EXPLOSIVE.get(), RipplesAddon.resLoc("count"), ((itemStack, clientWorld, livingEntity, seed) ->
                livingEntity != null? itemStack.getCount(): 1));
        ItemProperties.register(AddonItems.DETONATOR.get(), RipplesAddon.resLoc("countdown"), ((itemStack, clientLevel, livingEntity, seed) ->
                livingEntity != null? ((DetonatorItem)itemStack.getItem()).getCountDown(itemStack): 0));

        event.registerItem(new ItemRendererProvider(() -> new RingoClockRenderer(mc)), AddonItems.RINGOS_WATCH);
        event.registerItem(new IClientItemExtensions() {
            private final AchievementIconRenderer renderer = new AchievementIconRenderer();

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return renderer;
            }
        }, AddonItems.ACHIEVEMENT_ICON);
        event.registerItem(new IClientItemExtensions() {
            private final NumberPlateItemRenderer renderer = new NumberPlateItemRenderer();

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return renderer;
            }
        }, AddonItems.NUMBER_PLATE);

        ItemProperties.register(AddonItems.CIGARETTE_PACK.get(), RipplesAddon.resLoc("count"), (itemStack, clientLevel, livingEntity, seed) ->
                itemStack.getOrDefault(AddonItemComponents.CIGARETTE_COUNT.get(), 0));
        event.registerItem(new CigaretteArmPose(), AddonItems.CIGARETTE);
        ItemProperties.register(AddonItems.CIGARETTE.get(), RipplesAddon.resLoc("count"), (itemStack, clientLevel, livingEntity, seed) -> itemStack.getCount());

        event.registerItem(new ItemRendererProvider<>(() -> new RevolverRenderer(mc)) {
            @Override
            public HumanoidModel.@Nullable ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
                return !entityLiving.swinging ? HumanoidModel.ArmPose.SPYGLASS : super.getArmPose(entityLiving, hand, itemStack);
            }
        }, AddonItems.REVOLVER);

        event.registerItem(new ItemRendererProvider<>(() -> new ShotgunRenderer(mc)) {
            @Override
            public HumanoidModel.@Nullable ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
                return !entityLiving.swinging ? HumanoidModel.ArmPose.SPYGLASS : super.getArmPose(entityLiving, hand, itemStack);
            }
        }, AddonItems.SHOTGUN);

        event.registerItem(new ItemRendererProvider<>(() -> new WinchesterRenderer(mc)) {
            @Override
            public HumanoidModel.@Nullable ArmPose getArmPose(LivingEntity entityLiving, InteractionHand hand, ItemStack itemStack) {
                return !entityLiving.swinging ? HumanoidModel.ArmPose.SPYGLASS : super.getArmPose(entityLiving, hand, itemStack);
            }
        }, AddonItems.WINCHESTER_RIFLE);

        event.registerItem(new ItemRendererProvider<>(() -> new CustomItemRenderer(mc, RipplesAddon.resLoc("kuma_chan"), RipplesAddon.resLoc("textures/item/kuma_chan.png"))), AddonItems.KUMA_CHAN);
    }

    @SubscribeEvent
    public static void setItemModelsAsCustom(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> registry = event.getModels();
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.STEEL_BALL.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.WRECKING_BALL.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.RINGOS_WATCH.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.REVOLVER.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.SHOTGUN.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.WINCHESTER_RIFLE.getId(), registry, BakedCustomModel::new);
    }

    public static void registerCustomBakedModel(ResourceLocation itemResLoc,
                                                Map<ModelResourceLocation, BakedModel> modelRegistry, UnaryOperator<BakedModel> newModel) {
        ModelResourceLocation modelResLoc = ModelResourceLocation.inventory(itemResLoc);
        BakedModel existingModel = modelRegistry.get(modelResLoc);
        if (existingModel == null) {
            LOGGER.error("Did not find original {} model in registry", modelResLoc);
        }
        else if (existingModel.isCustomRenderer()) {
            LOGGER.error("Tried to replace {} model twice", modelResLoc);
        }
        else {
            modelRegistry.put(modelResLoc, newModel.apply(existingModel));
        }
    }
}
