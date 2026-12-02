package com.bocrc.ripples_balls.util;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.datagen.AddonStandTypeTagsProvider;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.customobjects.entity_projectile.DamagingEntity;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class AddonUtil {
    /**
    * @return list of block positions in a square area
     */
    public static List<BlockPos> getBlockInSqArea(Level level, BlockPos center, int range, Predicate<BlockState> predicate) {
        List<BlockPos> positions = new ArrayList<>();

        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos targetedPos = new BlockPos(center.getX() + x, center.getY() + y, center.getZ() + z);
                    if (predicate.test(level.getBlockState(targetedPos))) {
                        positions.add(targetedPos);
                    }
                }
            }
        }

        return positions;
    }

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

    public static GameProfile fetchGameProfile(String nick, ServerLevel serverLevel) {
        try {
            GameProfile[] found = new GameProfile[1];
            serverLevel.getServer().getProfileRepository().findProfilesByNames(new String[]{nick}, new ProfileLookupCallback() {
                @Override
                public void onProfileLookupSucceeded(GameProfile profile) {
                    found[0] = profile;
                }

                @Override
                public void onProfileLookupFailed(String profileName, Exception exception) {

                }
            });
            return found[0];
        } catch (RuntimeException e) {
            return null;
        }
    }

    public static ConditionCheck createNegative(String message) {
        return ConditionCheck.createNegative(Component.translatable(String.format("%s.message.%s", RipplesAddon.MOD_ID, message)));
    }

    public static boolean isSpoilerStand(StandType standType) {
        return JojoRegistries.DEFAULT_STANDS_REG.wrapAsHolder(standType).is(AddonStandTypeTagsProvider.SPOILER_STANDS);
    }

    public static boolean isSpoilerStandEnabled(StandType standType) {
        return !isSpoilerStand(standType) || (isSpoilerStand(standType) && RipplesAddon.config.getCommon().enableSpoilerStands.getAsBoolean());
    }

    @Nullable
    public static <T extends Entity> T getNearestEntity(List<T> list, Entity pivot) {
        float distance = Float.MAX_VALUE;
        T current = null;
        for (T t: list) {
            if (pivot.distanceTo(t) < distance) {
                distance = pivot.distanceTo(t);
                current = t;
            }
        }
        return current;
    }
}
