package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.royal_guards;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AttackRedirectCustomEffect;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinRangedCombatAI;
import com.github.standobyte.jojo.adventure.npc.PowerUserMobEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.Set;

public class RoyalGuardStudentSpinUser extends SpinMaster {
    public static final Set<String> teachesSkills = Set.of("projectile_spin", "throw_disarming_ball", "throw_redirecting_ball", "throw_scanning_ball", "optical_illusions", "ball_creation");

    public RoyalGuardStudentSpinUser(EntityType<? extends PowerUserMobEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean teaches(String skill) {
        return teachesSkills.contains(skill);
    }

    @Override
    protected void giveStartingItems() {
        giveSwordAndBall();
    }

    @Override
    public boolean shouldTightenSkin(SpinRangedCombatAI ai, LivingEntity target) {
        return false;
    }

    private long _lastRedirectThrow = 0;
    @Override
    public String pickThrow(LivingEntity target) {
        if (SpinRangedCombatAI.hasRangedWeapon(target) && AttackRedirectCustomEffect.getActualAttackRedirectEffect(target, false) == null
                && level().getGameTime() - _lastRedirectThrow > 60) {
            _lastRedirectThrow = level().getGameTime();
            return "throw_redirecting_ball";
        }
        return "throw_ball";
    }

    @Override
    public ResourceLocation getModelLocation() {
        return RipplesAddon.resLoc("royal_guard_student");
    }

    @Override
    public ResourceLocation getTextureLocation() {
        return RipplesAddon.resLoc("textures/entity/royal_guard_student.png");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
    }
}
