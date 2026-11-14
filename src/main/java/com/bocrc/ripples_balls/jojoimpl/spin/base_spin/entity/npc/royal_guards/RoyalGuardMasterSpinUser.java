package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.royal_guards;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.WreckingBallItem;
import com.github.standobyte.jojo.adventure.npc.PowerUserMobEntity;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;

public class RoyalGuardMasterSpinUser extends RoyalGuardStudentSpinUser {
    public static final Set<String> teachesSkills = Util.make(new HashSet<>(RoyalGuardStudentSpinUser.teachesSkills),
            skills -> skills.addAll(Set.of("" /* ветка ???*/)));

    public RoyalGuardMasterSpinUser(EntityType<? extends PowerUserMobEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public boolean teaches(String skill) {
        return teachesSkills.contains(skill);
    }

    @Override
    protected void giveStartingItems() {
        this.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD)); // todo our sword
        this.setItemInHand(InteractionHand.OFF_HAND, WreckingBallItem.withSpinCharge(50));
    }

    @Override
    public ResourceLocation getModelLocation() {
        return RipplesAddon.resLoc("royal_guard_master");
    }

    @Override
    public ResourceLocation getTextureLocation() {
        return RipplesAddon.resLoc("textures/entity/royal_guard_master.png");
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
