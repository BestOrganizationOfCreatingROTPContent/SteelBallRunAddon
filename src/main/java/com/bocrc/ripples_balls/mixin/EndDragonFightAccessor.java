package com.bocrc.ripples_balls.mixin;

import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(EndDragonFight.class)
public interface EndDragonFightAccessor {
    @Accessor("respawnCrystals")
    List<EndCrystal> ripples_balls$getRespawnCrystals();
}
