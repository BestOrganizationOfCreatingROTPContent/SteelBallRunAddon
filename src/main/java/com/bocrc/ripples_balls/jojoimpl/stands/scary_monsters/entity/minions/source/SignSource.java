package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.SignText;

public class SignSource extends MinionSource {
    @Override
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        if (minion.level().isClientSide()) return InteractionResult.SUCCESS;
        if (minion.sourceBlockEntity == null || !minion.sourceBlockEntity.contains("front_text")) return InteractionResult.PASS;

        SignText text = SignText.DIRECT_CODEC.parse(minion.registryAccess().createSerializationContext(NbtOps.INSTANCE), minion.sourceBlockEntity.get("front_text")).result().orElse(null);
        if (text == null) return InteractionResult.PASS;
        MutableComponent message = Component.empty();
        for (Component line : text.getMessages(false)) {
            if (line.getString().isBlank()) continue;
            if (!message.getSiblings().isEmpty()) {
                message.append(" ");
            }
            message.append(line);
        }
        if (message.getSiblings().isEmpty()) return InteractionResult.PASS;

        player.displayClientMessage(message, true);
        return InteractionResult.CONSUME;
    }

}
