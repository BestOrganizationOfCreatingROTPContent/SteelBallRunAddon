package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;

public class EnderStorageSource extends MinionSource {
    @Override
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        if (minion.level().isClientSide()) return InteractionResult.SUCCESS;

        player.getEnderChestInventory().setActiveChest(null);
        minion.playSound(SoundEvents.ENDER_CHEST_OPEN, 1, 1);
        openMenu(minion, player, (id, inventory, p) -> ChestMenu.threeRows(id, inventory, p.getEnderChestInventory()));
        return InteractionResult.CONSUME;
    }
}