package com.bocrc.ripples_balls.jojoimpl.stands.civil_war;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.civil_war.guilt.GuiltData;
import com.github.standobyte.jojo.client.input.ClientsideAim;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojo.util.functions.JojoModUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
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
        LivingEntity target = entity instanceof LivingEntity livingEntity ? livingEntity : user;
        var guilts = GuiltData.get(target).guilts;
        for (GuiltData.Guilt guilt : guilts) {
            RipplesAddon.getLogger().info("{} - {} - {}", guilt.name.getString(), guilt.guiltType, guilt.item.toString());
        }
        String msg = target.getName().getString() + "'s GUILTS: " + guilts.size();
        if (!guilts.isEmpty()) {
            var lastGuilt = guilts.getLast();
            msg += " || LATEST: " + lastGuilt.name.getString() + " | REASON: " + lastGuilt.guiltType.name() + " | DIMENSION: " + lastGuilt.dimension.location().getPath();
        }
        JojoModUtil.sendOverlayMsg(user, Component.literal(msg));
    }
}
