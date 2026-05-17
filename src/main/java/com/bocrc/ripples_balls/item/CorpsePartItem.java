package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseHolder;
import net.minecraft.world.item.Item;

public class CorpsePartItem extends Item {
    protected final CorpseHolder.CorpseParts partType;

    public CorpsePartItem(Item.Properties properties, CorpseHolder.CorpseParts partType) {
        super(properties);
        this.partType = partType;
    }

    public CorpseHolder.CorpseParts getType() {
        return this.partType;
    }
}
