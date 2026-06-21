package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class CSCoordinateAbility extends Ability {
    private final boolean isLetter;
    private final int index;

    public CSCoordinateAbility(AbilityType<?> type, AbilityId id, boolean isLetter, int index) {
        super(type, id);
        this.isLetter = isLetter;
        this.index = index;
    }

    @Override
    public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
        if (!level.isClientSide()) {
            StandPower power = StandPower.get(user);
            if (power != null) {
                power.userStandEffects.getEffectOfType(AddonStandEffects.CHOCOLATE_DISCO.get()).ifPresent(effect -> {
                    if (isLetter) {
                        effect.setSelectedLetter(index);
                    } else {
                        effect.setSelectedNumber(index);
                    }
                    level.playSound(null, user.blockPosition(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.PLAYERS, 0.8f, 1.5f);
                });
            }
        }
    }
}