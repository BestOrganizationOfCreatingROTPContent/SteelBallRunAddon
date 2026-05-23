package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.ability;

import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class CSSelectGrid extends Ability {
    public CSSelectGrid(AbilityType<?> type, AbilityId id) {
        super(type, id);
    }

    @Override
    public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
        if (level.isClientSide()) return;

        // todo: maybe use writeExtraInput?
    }
}