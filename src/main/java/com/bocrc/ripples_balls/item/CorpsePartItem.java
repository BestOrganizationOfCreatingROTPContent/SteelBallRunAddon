package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CorpsePartItem extends Item {
    protected final CorpseHolder.CorpseParts partType;

    public CorpsePartItem(Item.Properties properties, CorpseHolder.CorpseParts partType) {
        super(properties);
        this.partType = partType;
    }

    public CorpseHolder.CorpseParts getType() {
        return this.partType;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);

        CorpseHolder corpseInventory = CorpseHolder.get(player);
        ItemStack newStack = corpseInventory.getPartOrEmpty(partType);

        // for 's bone if slots are full
        if (this.partType == CorpseHolder.CorpseParts.ANY &&
                corpseInventory.getInventory().size() >= CorpseHolder.CorpseParts.values().length - 1) {
            return InteractionResultHolder.fail(stack);

        } else {
            corpseInventory.putPart(stack);
            if (!(player.getAbilities().instabuild && ItemStack.EMPTY.equals(newStack))) {
                player.setItemInHand(usedHand, newStack);
            }
        }

        return InteractionResultHolder.success(stack);
    }
}
