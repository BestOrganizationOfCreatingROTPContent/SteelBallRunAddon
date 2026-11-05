package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity;

import net.minecraft.world.phys.Vec3;

import java.util.List;

public interface ProjectileWithTracer {
    List<Vec3> getTrailPoints();
    float trailLength();
}
