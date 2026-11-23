package com.bocrc.ripples_balls.powersystem.standpower.type;

import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandEntity;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.type.StandCreationSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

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
