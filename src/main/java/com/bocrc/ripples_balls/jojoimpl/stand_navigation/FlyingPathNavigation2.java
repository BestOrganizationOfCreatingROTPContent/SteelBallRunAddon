package com.bocrc.ripples_balls.jojoimpl.stand_navigation;

import com.github.standobyte.jojo.adventure.npc.ai.player_crutch.PathFinder2;
import com.github.standobyte.jojo.adventure.npc.ai.player_crutch.WalkNodeEvaluator2;
import com.github.standobyte.jojo.adventure.npc.ai.player_crutch._MobAIVanillaClassesHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.level.pathfinder.Path;

import javax.annotation.Nullable;
import java.util.Set;

public class FlyingPathNavigation2 extends FlyingPathNavigation {
    protected _MobAIVanillaClassesHelper playerAi;
    protected LivingEntity entity;
    protected PathFinder2 pathFinder;
    public FlyingPathNavigation2(_MobAIVanillaClassesHelper playerAi, LivingEntity entity) {
        super(entity instanceof Mob mob ? mob : null, entity.level());
        this.playerAi = playerAi;
        this.entity = entity;

        FlyNodeEvaluator2 nodeEvaluator = new FlyNodeEvaluator2();
        this.nodeEvaluator = nodeEvaluator;
        this.nodeEvaluator.setCanPassDoors(true);
        int maxVisitedNodes = Mth.floor(2 * 16.0);
        this.pathFinder = new PathFinder2(nodeEvaluator, maxVisitedNodes);
    }

    @Nullable
    @Override
    protected Path createPath(Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int accuracy) {
        return this.createPath(targets, regionOffset, offsetUpward, accuracy, (float)entity.getAttributeValue(Attributes.FOLLOW_RANGE));
    }
}
