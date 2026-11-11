package com.bocrc.ripples_balls.powersystem.standpower.type;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.OwnSoundEffect;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.entity.EntityStandType;
import com.github.standobyte.jojo.powersystem.standpower.type.StandCreationSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class DaWaeEntityStandType extends EntityStandType {

    public DaWaeEntityStandType(StandStats stats, MovesetBuilder moveset, ResourceLocation id) {
        super(stats, moveset, id);
    }

    @Override
    public boolean summon(LivingEntity user, StandPower standPower) {
        if(!standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).isPresent()){
            OwnSoundEffect effect = AddonStandEffects.OWN_SOUND.get().create(user.level());
            effect.setInnerSound(DaSilentUtil.DaSoundsWae.NONE);
            standPower.userStandEffects.addEffect(effect);
        }

        return super.summon(user, standPower);
    }

    @Override
    public void addAddonCredits() {
        if (createdIn == StandCreationSource.REGISTRY){
            discExtraTooltip.add(
                    Component.translatable("item.jojo_ripples.stand_disc.addon_author", "SBR Team")
                            .withStyle(ChatFormatting.ITALIC).withColor(0x00b0b0));
            discExtraTooltip.add(
                    Component.translatable("item.jojo_ripples.stand_disc.stand_author", "Makuta Zeml")
                            .withStyle(ChatFormatting.ITALIC).withColor(0x008E3C));
        }
    }
}