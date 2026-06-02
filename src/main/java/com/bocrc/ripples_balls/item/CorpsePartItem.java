package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseInventory;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CorpsePartItem extends Item {
    protected final CorpseInventory.CorpseParts partType;

    public CorpsePartItem(Item.Properties properties, CorpseInventory.CorpseParts partType) {
        super(properties);
        this.partType = partType;
    }

    public CorpseInventory.CorpseParts getType() {
        return this.partType;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);

        CorpseData corpseData = CorpseData.get(player);

        corpseData.setHadCorpse(true);

        ItemStack newStack = this.partType.equals(CorpseInventory.CorpseParts.ANY) && !corpseData.getInventory().isFull()?
        corpseData.getInventory().getStackInSlot(corpseData.getInventory().getFreeSlot()): corpseData.getInventory().getPart(partType);
        // for 's bone if slots are full
        if (this.partType == CorpseInventory.CorpseParts.ANY &&
                corpseData.getInventory().isFull()) {
            return InteractionResultHolder.fail(stack);

        } else {
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(usedHand, newStack);
                corpseData.getInventory().putPart(stack); // idk if this would kill any form of exploiting
            } else corpseData.getInventory().putPart(stack.copy());
        }

        return InteractionResultHolder.success(stack);
    }
}
