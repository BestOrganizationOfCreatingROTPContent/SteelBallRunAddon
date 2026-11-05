package com.bocrc.ripples_balls.jojoimpl.stands.civil_war;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.civil_war.guilt.GuiltData;
import com.github.standobyte.jojo.client.input.ClientsideAim;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class CivilWarGetGuiltAbility extends Ability {
    public CivilWarGetGuiltAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
    }

    @Override
    public void writeExtraInput(FriendlyByteBuf serverboundBuf, LivingEntity user, boolean isClientPlayer) {
        if (!isClientPlayer) return;
        ActionTarget target = ClientsideAim.playerAim.getTarget();
        if (target.getEntity() != null) {
            serverboundBuf.writeInt(target.getEntity().getId());
        }
    }

    @Override
    public void onClick(Level level, LivingEntity user, FriendlyByteBuf extraClientInput) {
        if (level.isClientSide()) return;
        var entity = extraClientInput != null && extraClientInput.isReadable() ? level.getEntity(extraClientInput.readInt()) : null;
        if (entity instanceof LivingEntity livingEntity) {
            var guiltData = GuiltData.get(livingEntity);
            var guilts = guiltData.guilts;
            for (GuiltData.Guilt guilt : guilts) {
                RipplesAddon.getLogger().info("{} - {} - {}", guilt.name.getString(), guilt.guiltType, guilt.item.toString());
            }
            System.out.println(GuiltData.get(livingEntity).guilts.toString());
        } else {
            var guiltData = GuiltData.get(user);
            var guilts = guiltData.guilts;
            for (GuiltData.Guilt guilt : guilts) {
                RipplesAddon.getLogger().info("{} - {} - {}", guilt.name.getString(), guilt.guiltType, guilt.item.toString());
            }
            System.out.println(GuiltData.get(user).guilts.toString());
        }
    }
}
