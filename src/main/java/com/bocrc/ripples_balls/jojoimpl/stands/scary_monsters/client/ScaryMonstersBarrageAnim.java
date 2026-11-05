package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import java.util.Map;

import javax.annotation.Nullable;

import com.github.standobyte.jojo.client.entityanim.LivingAnimState;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.action.AnimInstructionTimelines;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.util.objects_java.OptionalFloat;

public class ScaryMonstersBarrageAnim extends RotpAnimDefinition {
	public float barrageTime;

	public ScaryMonstersBarrageAnim(float barrageTime) {
		super(0, OptionalFloat.empty(), Map.of(), new AnimInstructionTimelines(), null);
		this.barrageTime = barrageTime;
	}

	@Override
	public float getAnimTime(LivingAnimState entityAction) {
		return 0;
	}

	@Override
	public void calcAnimPose(AnimFramePose dest, float seconds, float animSpeed, @Nullable AnimMolangVariables animVariables, @Nullable AnimFramePose prevPunchPose) {
		ReplacePlayerModelWithDino.applyBarrage(dest, barrageTime);
	}
}
