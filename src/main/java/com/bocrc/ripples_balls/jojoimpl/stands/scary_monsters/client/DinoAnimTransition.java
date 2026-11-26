package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import com.bocrc.ripples_balls.client.entityanim._animbase.SmoothAnimTransition;
import com.github.standobyte.jojo.client.entityrender.replace_player_model.ReplacePlayerModel;

import net.minecraft.world.entity.LivingEntity;

public class DinoAnimTransition extends SmoothAnimTransition {
	public boolean wasInAir;
    public boolean jumpFlip;
	public boolean longFall;
    public boolean landHard;
	public float airStart;
    public float minVy;
    public float landStart = -1000;
	public boolean wasShooting;
	public float shootStart;
	public boolean overlayAims;
	public Object punchAction;
	public int punchCombo;
	public float punchLastTime = -1000;

	public static DinoAnimTransition fromLastFrame(LivingEntity entity) {
		ReplacePlayerModel lastFrame = ReplacePlayerModel.get(entity);
		return lastFrame != null && lastFrame.animation instanceof DinoAnimTransition __ ? __ : new DinoAnimTransition();
	}
}
