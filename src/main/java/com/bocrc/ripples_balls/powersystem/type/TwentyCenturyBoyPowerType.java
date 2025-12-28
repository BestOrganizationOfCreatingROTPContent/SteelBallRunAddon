package com.bocrc.ripples_balls.powersystem.type;

import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.entity.EntityStandType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

public class TwentyCenturyBoyPowerType extends EntityStandType {
    public TwentyCenturyBoyPowerType(StandStats stats, MovesetBuilder moveset, EntityType<? extends StandEntity> standEntityType, ResourceLocation id) {
        super(stats, moveset, standEntityType, id);
    }
}