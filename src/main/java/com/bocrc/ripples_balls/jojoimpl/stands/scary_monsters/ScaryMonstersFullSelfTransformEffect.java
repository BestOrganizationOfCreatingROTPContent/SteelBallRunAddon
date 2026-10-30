package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class ScaryMonstersFullSelfTransformEffect extends StandEffectInstance {
	private static final ResourceLocation SPEED_ID = RipplesAddon.resLoc("sm_full_form_speed");
//	private static final ResourceLocation JUMP_ID = RipplesAddon.resLoc("sm_full_form_jump");
//	private static final ResourceLocation SAFE_FALL_ID = RipplesAddon.resLoc("sm_full_form_safe_fall");

	public ScaryMonstersFullSelfTransformEffect(EntityCustomEffectType<?> effectType) {
		super(effectType);
		this.removeOnStandChanged = true;
		this.removeOnUserDeath = true;
		this.removeOnUserLogout = true;
	}

	@Override
	protected void start() {
	}

	@Override
	protected void tick() {
		if (level.isClientSide()) return;
		if (userPower == null || !(getEntity() instanceof LivingEntity user)) { // thanks Stando...
			remove();
			return;
		}

		if (user.isSprinting() && !user.isCrouching()) {
			applyModifier(user, Attributes.MOVEMENT_SPEED, SPEED_ID, 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
		}
		else {
			user.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(SPEED_ID);
		}
//		applyModifier(user, Attributes.JUMP_STRENGTH, JUMP_ID, 0.28, AttributeModifier.Operation.ADD_VALUE);
//		applyModifier(user, Attributes.SAFE_FALL_DISTANCE, SAFE_FALL_ID, 4, AttributeModifier.Operation.ADD_VALUE);
	}

	private static void applyModifier(LivingEntity user, Holder<Attribute> attribute, ResourceLocation id, double amount, AttributeModifier.Operation operation) {
		AttributeInstance instance = user.getAttribute(attribute);
		if (!instance.hasModifier(id)) {
			instance.addTransientModifier(new AttributeModifier(id, amount, operation));
		}
	}

	@Override
	protected void stop() {
		if (level.isClientSide() || !(getEntity() instanceof LivingEntity user)) return;
		try {
			user.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(SPEED_ID);
//			user.getAttribute(Attributes.JUMP_STRENGTH).removeModifier(JUMP_ID);
//			user.getAttribute(Attributes.SAFE_FALL_DISTANCE).removeModifier(SAFE_FALL_ID);
		}
		catch (NullPointerException exception) {
			System.out.println(exception.getClass().getName() + " dont have unknown attribute (why?)");
		}
	}

}
