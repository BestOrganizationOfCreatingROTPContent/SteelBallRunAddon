package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.Level;

public class ScaryMonstersWalkableMinion extends ScaryMonstersMinion {
    public ScaryMonstersWalkableMinion(EntityType<? extends ScaryMonstersWalkableMinion> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    }
}
