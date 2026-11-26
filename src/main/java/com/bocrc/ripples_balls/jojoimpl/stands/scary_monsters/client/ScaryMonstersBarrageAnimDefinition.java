package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import javax.annotation.Nullable;

import com.bocrc.ripples_balls.client.entityanim._animbase.PlayerAnimDefinition;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersBarrageAbility;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.event.client.ReplacePlayerModelEvent;

public class ScaryMonstersBarrageAnimDefinition extends PlayerAnimDefinition {
	public static final ScaryMonstersBarrageAnimDefinition ANIM = new ScaryMonstersBarrageAnimDefinition();
	private float barrageTime;

	@Override
	protected boolean pickAnimation(ReplacePlayerModelEvent event) {
		if (!ScaryMonstersStandSummon.isInHybridForm(event.getEntity())) return false;
		barrageTime = ScaryMonstersBarrageAbility.barrageTime(event.getEntity(), event.getPartialTick());
		return barrageTime >= 0;
	}

	@Override
	public void calcAnimPose(AnimFramePose dest, float seconds, float animSpeed, @Nullable AnimMolangVariables animVariables, @Nullable AnimFramePose prevPunchPose) {
		ReplacePlayerModelWithDino.applyBarrage(dest, barrageTime);
	}
}
