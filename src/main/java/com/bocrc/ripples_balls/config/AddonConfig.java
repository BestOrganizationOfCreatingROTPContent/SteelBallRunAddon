package com.bocrc.ripples_balls.config;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.config.stand_toggles.AddonStandToggles;
import com.github.standobyte.jojo.config.core.types.ClientConfigKeyBinding;
import com.github.standobyte.jojo.config.core.types.ConfigBool;

public class AddonConfig {
    public static final String ID = RipplesAddon.MOD_ID;

    public final static class Client {
        public final ConfigBool toggleVisible_totbMagnifyProjectiles = new ConfigBool(false);
        public final ClientConfigKeyBinding toggleKeybind_totbMagnifyProjectiles = new ClientConfigKeyBinding(() -> AddonStandToggles.standToggle_totbMagnifyProjectiles);
    }

    public final static class ClientBroadcast {
        public final ConfigBool totbMagnifyProjectiles = new ConfigBool(true);
        public final ConfigBool wiredMouth = new ConfigBool(true);
    }

    public final static class Common {
        // TODO: Add Anti Spoiler system
//        public final ConfigBool antiSpoiler = new ConfigBool(false);
    }
}
