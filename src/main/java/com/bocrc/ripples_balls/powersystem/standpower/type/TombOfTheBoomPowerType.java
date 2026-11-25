package com.bocrc.ripples_balls.powersystem.standpower.type;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.entity.EntityStandType;
import com.github.standobyte.jojo.powersystem.standpower.type.StandCreationSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class TombOfTheBoomPowerType extends EntityStandType {
    public TombOfTheBoomPowerType(StandStats stats, MovesetBuilder moveset, ResourceLocation id) {
        super(stats, moveset, id);
    }

    @Override
    public void unsummon(LivingEntity user, StandPower standPower) {
        super.unsummon(user, standPower);
        if (!user.level().isClientSide) {
            user.setData(AddonDataAttachmentTypes.MAGNET_BINDING_LATEST_TARGET_ID, RipplesAddon.DEFAULT_UUID);
        }
    }

    @Override
    public void addAddonCredits() {
        if (createdIn == StandCreationSource.REGISTRY){
            discExtraTooltip.add(
                    Component.translatable("item.jojo_ripples.stand_disc.addon_author", "SBR Team")
                            .withStyle(ChatFormatting.ITALIC).withColor(0x00b0b0));
            discExtraTooltip.add(
                    Component.translatable("item.jojo_ripples.stand_disc.stand_author", "dikiytechies, Tilto")
                            .withStyle(ChatFormatting.ITALIC).withColor(0x008E3C));
        }
    }
}
