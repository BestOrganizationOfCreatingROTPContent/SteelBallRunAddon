package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.entityrender;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.github.standobyte.jojo.client.entityrender.parsemodel.loader.RotpGeckoModelLoader;
import com.github.standobyte.jojo.event.client.ReplacePlayerModelEvent;
import net.minecraft.client.model.PlayerModel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class SpinMasterModel {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void replaceSpinMasterModel(ReplacePlayerModelEvent event) {
        if (!(event.entity instanceof SpinMaster spinMaster) || event.replacingModel != null) return;
        PlayerModel<?> model = RotpGeckoModelLoader.getInstance().getModelContainer(spinMaster.getModelLocation())
                .getModel(definition -> new PlayerModel<>(definition.bakeRoot(), false));
        if (model == null) return;
        event.setModel(model);
        event.setTexture(spinMaster.getTextureLocation());
    }
}
