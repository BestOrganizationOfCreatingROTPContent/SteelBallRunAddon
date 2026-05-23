package com.bocrc.ripples_balls.client;

import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client.BNRWKBombMarker;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import net.minecraft.client.Minecraft;

public class AddonMarkers {
    public static void registerMarkers(Minecraft mc) {
        MarkerRenderer.registerMarkerRenderer(new BNRWKBombMarker(mc));
    }
}
