package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.executioners;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.adventure.npc.PowerUserMobEntity;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;

public class ExecutionerMasterSpinUser extends ExecutionerStudentSpinUser {
    public static final Set<String> teachesSkills = Util.make(new HashSet<>(ExecutionerStudentSpinUser.teachesSkills),
            skills -> skills.addAll(Set.of("" /* ветка ???*/)));

    public ExecutionerMasterSpinUser(EntityType<? extends PowerUserMobEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean teaches(String skill) {
        return teachesSkills.contains(skill);
    }

    // he knows...
    @Override
    protected boolean knows(String skill) {
        return super.knows(skill) || skill.equals("throw_disarming_ball");
    }

    @Override
    protected void giveStartingItems() {
        giveSwordAndBall();
    }

    @Override
    public String pickThrow(LivingEntity target) {
        if (!target.getMainHandItem().isEmpty() || !target.getOffhandItem().isEmpty()) return "throw_disarming_ball";
        return super.pickThrow(target);
    }

    @Override
    public ResourceLocation getModelLocation() {
        return RipplesAddon.resLoc("executioner_model");
    }

    @Override
    public ResourceLocation getTextureLocation() {
        return RipplesAddon.resLoc("textures/entity/executioner_master.png");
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
