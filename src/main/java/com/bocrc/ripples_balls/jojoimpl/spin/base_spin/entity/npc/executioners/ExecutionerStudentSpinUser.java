package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.executioners;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinRangedCombatAI;
import com.github.standobyte.jojo.adventure.npc.PowerUserMobEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.Set;

public class ExecutionerStudentSpinUser extends SpinMaster {
    public static final Set<String> teachesSkills = Set.of("body_spin_charge", "spin_push", "tighten_skin", "spin_rotate_enemy", "bleeding_removal", "unexpected_usages", "mount_dash", "spin_leap");

    public ExecutionerStudentSpinUser(EntityType<? extends PowerUserMobEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean teaches(String skill) {
        return teachesSkills.contains(skill);
    }

    @Override
    public boolean shouldTightenSkin(SpinRangedCombatAI ai, LivingEntity target) {
        return super.shouldTightenSkin(ai, target) || SpinRangedCombatAI.hasRangedWeapon(target) && ai.betweenAttacks();
    }

    @Override
    public ResourceLocation getModelLocation() {
        return RipplesAddon.resLoc("executioner_model");
    }

    @Override
    public ResourceLocation getTextureLocation() {
        return RipplesAddon.resLoc("textures/entity/executioner_student.png");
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
