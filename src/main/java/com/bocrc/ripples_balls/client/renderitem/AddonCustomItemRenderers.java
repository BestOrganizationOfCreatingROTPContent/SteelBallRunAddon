package com.bocrc.ripples_balls.client.renderitem;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.github.standobyte.jojo.client.itemrender.custommodel.BakedCustomModel;
import com.github.standobyte.jojo.client.itemrender.custommodel.ItemRendererProvider;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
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
        event.registerItem(new ItemRendererProvider(() -> new CorpsePartRenderer(mc)), AddonItems.SAINTS_EYE);
        event.registerItem(new ItemRendererProvider(() -> new CorpsePartRenderer(mc)), AddonItems.SAINTS_SKULL);
        event.registerItem(new ItemRendererProvider(() -> new CorpsePartRenderer(mc)), AddonItems.SAINTS_BODY);
        event.registerItem(new ItemRendererProvider(() -> new CorpsePartRenderer(mc)), AddonItems.SAINTS_HEART);
        event.registerItem(new ItemRendererProvider(() -> new CorpsePartRenderer(mc)), AddonItems.SAINTS_SPINE);
        event.registerItem(new ItemRendererProvider(() -> new CorpsePartRenderer(mc)), AddonItems.SAINTS_RIGHT_ARM);
        event.registerItem(new ItemRendererProvider(() -> new CorpsePartRenderer(mc)), AddonItems.SAINTS_LEFT_ARM);
        event.registerItem(new ItemRendererProvider(() -> new CorpsePartRenderer(mc)), AddonItems.SAINTS_RIGHT_LEG);
        event.registerItem(new ItemRendererProvider(() -> new CorpsePartRenderer(mc)), AddonItems.SAINTS_LEFT_LEG);
    }

    @SubscribeEvent
    public static void setItemModelsAsCustom(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> registry = event.getModels();
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.STEEL_BALL.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.SAINTS_EYE.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.SAINTS_SKULL.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.SAINTS_BODY.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.SAINTS_HEART.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.SAINTS_SPINE.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.SAINTS_RIGHT_ARM.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.SAINTS_LEFT_ARM.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.SAINTS_RIGHT_LEG.getId(), registry, BakedCustomModel::new);
        AddonCustomItemRenderers.registerCustomBakedModel(AddonItems.SAINTS_LEFT_LEG.getId(), registry, BakedCustomModel::new);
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
