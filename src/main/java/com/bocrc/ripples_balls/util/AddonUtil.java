package com.bocrc.ripples_balls.util;

import com.github.standobyte.jojo.customobjects.entity_projectile.DamagingEntity;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class AddonUtil {
    public static void applyStandStatsToProjectile(@NotNull StandPower standPower, DamagingEntity projectile) {
        Level level = projectile.level();
        if (!level.isClientSide() && !projectile.isAddedToLevel()) {
            standPower.getStandInstance().ifPresent(stand -> {
                if (stand.getStandType() != null) {
                    var stats = stand.getStandType().getStandStats();
                    projectile.setDamageFactor(projectile.getDamageFactor() * (float) stats.power() / 8);
                    projectile.setSpeedFactor(projectile.getSpeedFactor() * stats.speed() / 8);
                }
            });
        }
    }
}
