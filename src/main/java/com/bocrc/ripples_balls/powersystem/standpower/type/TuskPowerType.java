package com.bocrc.ripples_balls.powersystem.standpower.type;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.type.StandCreationSource;
import com.github.standobyte.jojo.powersystem.standpower.type.StandTypePersistentData;
import com.github.standobyte.jojo.powersystem.unlockableskill.UnlockableSkill;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

public class TuskPowerType extends ActedStandType {
    public TuskPowerType(StandStats[] stats, MovesetBuilder moveset, EntityType<? extends ActedStandEntity> standEntityType, ResourceLocation id) {
        super(stats, moveset, standEntityType, id);
    }

    @Override
    public boolean canChangeAct(LivingEntity user) {
        return hasSpin(user);
    }

    public static boolean hasSpin(LivingEntity user) {
        return PlayerPower.getPowerData(user, AddonPlayerPowers.SPIN).isPresent();
    }

    @Override
    public StandTypePersistentData newDataInstance() {
        return new StandTypePersistentData(this) {
            @Override
            public boolean _setSkillUnlocked(UnlockableSkill skill, boolean unlocked) {
                if (skill.skillName.equals("act_4")) {
                    _setSkillUnlocked("punch", unlocked);
                    _setSkillUnlocked("heavy_punch", unlocked);
                    _setSkillUnlocked("barrage", unlocked);
                    _setSkillUnlocked("grab", unlocked);
                    _setSkillUnlocked("guard", unlocked);
                }
                return super._setSkillUnlocked(skill, unlocked);
            }

            @Override
            public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
                super.deserializeNBT(provider, nbt);
                boolean act4 = isSkillUnlocked("act_4");
                _setSkillUnlocked("punch", act4);
                _setSkillUnlocked("heavy_punch", act4);
                _setSkillUnlocked("barrage", act4);
                _setSkillUnlocked("grab", act4);
                _setSkillUnlocked("guard", act4);
            }
        };
    }

    @Override
    public void addAddonCredits() {
        if (createdIn == StandCreationSource.REGISTRY){
            discExtraTooltip.add(
                    Component.translatable("item.jojo_ripples.stand_disc.addon_author", "SBR Team")
                            .withStyle(ChatFormatting.ITALIC).withColor(0x00b0b0));
            discExtraTooltip.add(
                    Component.translatable("item.jojo_ripples.stand_disc.stand_author", "Weever, Tilto")
                            .withStyle(ChatFormatting.ITALIC).withColor(0x008E3C));
        }
    }
}
