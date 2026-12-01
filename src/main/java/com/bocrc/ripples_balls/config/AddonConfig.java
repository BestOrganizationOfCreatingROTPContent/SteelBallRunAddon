package com.bocrc.ripples_balls.config;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.config.stand_toggles.AddonStandToggles;
import com.bocrc.ripples_balls.network.toClient.RefreshAddonTabPacket;
import com.bocrc.ripples_balls.util.AddonUtil;
import com.github.standobyte.jojo.config.core.types.ClientConfigKeyBinding;
import com.github.standobyte.jojo.config.core.types.ConfigBool;
import com.github.standobyte.jojo.core.JojoRegistries;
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
                    if (ServerLifecycleHooks.getCurrentServer() != null)
                        PacketDistributor.sendToAllPlayers(new RefreshAddonTabPacket());
                }, true);
    }
}
