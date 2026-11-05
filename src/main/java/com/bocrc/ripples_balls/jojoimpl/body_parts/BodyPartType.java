package com.bocrc.ripples_balls.jojoimpl.body_parts;

import java.util.EnumSet;
import java.util.Set;

import net.minecraft.world.entity.HumanoidArm;

public enum BodyPartType {
	HEAD,
	LEFT_ARM,
	RIGHT_ARM,
	LEFT_LEG,
	RIGHT_LEG;

	public static BodyPartType fromArm(HumanoidArm arm) {
		return arm == HumanoidArm.LEFT ? LEFT_ARM : RIGHT_ARM;
	}

	public static int toMask(Set<BodyPartType> parts) {
		int mask = 0;
		for (BodyPartType type : parts) {
			mask |= 1 << type.ordinal();
		}
		return mask;
	}

	public static Set<BodyPartType> fromMask(int mask) {
		Set<BodyPartType> parts = EnumSet.noneOf(BodyPartType.class);
		for (BodyPartType type : values()) {
			if ((mask & (1 << type.ordinal())) != 0) {
				parts.add(type);
			}
		}
		return parts;
	}
}
