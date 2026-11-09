package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.entityrender;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.event.client.ReplacePlayerModelEvent;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class SpinMasterModel {
    private static final ResourceLocation MODEL = RipplesAddon.resLoc("spin_master");
    private static final ResourceLocation TEXTURE = RipplesAddon.resLoc("textures/entity/spin_master.png");

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void replaceSpinMasterModel(ReplacePlayerModelEvent event) {
        if (!(event.entity instanceof SpinMaster) || event.replacingModel != null) return;
        PlayerModel<?> model = getModel();
        if (model == null) return;
        event.setModel(model);
        event.setTexture(TEXTURE);
    }

    private static PlayerModel<?> getModel() {
        LayerDefinition definition = RotpGeckoModelLoader.getInstance().getModelDefinition(MODEL);
        if (definition == null) return null;
        if (definition != __modelDefinition) {
            __modelDefinition = definition;
            __model = new PlayerModel<>(definition.bakeRoot(), false);
        }
        return __model;
    }
    private static LayerDefinition __modelDefinition;
    private static PlayerModel<?> __model;
}
