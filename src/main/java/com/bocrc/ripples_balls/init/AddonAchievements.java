package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class AddonAchievements {
    public static void grant(Entity entity, String id) {
        if (!(entity instanceof ServerPlayer player)) return;
        AdvancementHolder advancement = player.server.getAdvancements().get(RipplesAddon.resLoc(id));
        if (advancement == null) return;
        player.getAdvancements().award(advancement, "done");
    }
}
