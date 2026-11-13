package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.executioners;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.github.standobyte.jojo.adventure.npc.PowerUserMobEntity;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;

public class ExecutionerMasterSpinUser extends SpinMaster {
    public static final Set<String> teachesSkills = Util.make(new HashSet<>(ExecutionerStudentSpinUser.teachesSkills),
            skills -> skills.addAll(Set.of("" /* ветка ???*/)));

    public ExecutionerMasterSpinUser(EntityType<? extends PowerUserMobEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean teaches(String skill) {
        return teachesSkills.contains(skill);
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
