package com.bocrc.ripples_balls.config;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.config.stand_toggles.AddonStandToggles;
import com.bocrc.ripples_balls.network.toClient.RefreshAddonTabPacket;
import com.bocrc.ripples_balls.util.AddonUtil;
import com.github.standobyte.jojo.config.core.types.ClientConfigKeyBinding;
import com.github.standobyte.jojo.config.core.types.ConfigBool;
import com.github.standobyte.jojo.config.core.types.ConfigFloat;
import com.github.standobyte.jojo.config.internal.ConfigEventHandler;
import com.github.standobyte.jojo.config.internal.ConfigNetworkFunctions;
import com.github.standobyte.jojo.core.JojoRegistries;
import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class AddonConfig {
    public static final String ID = RipplesAddon.MOD_ID;

    public final static class Client {
        public final ConfigBool toggleVisible_totbMagnifyProjectiles = new ConfigBool(false);
        public final ClientConfigKeyBinding toggleKeybind_totbMagnifyProjectiles = new ClientConfigKeyBinding(() -> AddonStandToggles.standToggle_totbMagnifyProjectiles);
        public final ConfigBool spoilerWarningShown = new ConfigBool(false);
    }

    public final static class ClientBroadcast {
        public final ConfigBool totbMagnifyProjectiles = new ConfigBool(true);
        public final ConfigBool wiredMouth = new ConfigBool(true);
    }

    public final static class Common {
        public final ConfigBool enableSpoilerStands = new ConfigBool(false)
                .withOnChangeCallback(value -> {
                    JojoRegistries.DEFAULT_STANDS_REG.stream()
                            .filter(AddonUtil::isSpoilerStand)
                            .forEach(s -> s.setEnabled(value));
                    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                    if (server != null) {
                        ConfigNetworkFunctions.srvSendCommonConfigStateToAllPlayers(server, RipplesAddon.config.configId(), ConfigEventHandler.ALL_CONFIGS.get(RipplesAddon.config.configId()).commonConfig);
                        PacketDistributor.sendToAllPlayers(new RefreshAddonTabPacket());
                    }
                    else if (FMLEnvironment.dist.isClient()) {
                        RefreshAddonTabPacket.refreshTab();
                    }
                }, true);

        public final ConfigFloat spinExpMultiplier = new ConfigFloat(1.0f);
    }
}
