package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;

public class AnvilSource extends WorkstationSource {
    public AnvilSource() {
        super((id, inventory, access, valid) -> new AnvilMenu(id, inventory, access) {
            @Override
            public boolean stillValid(Player player) {
                return valid.test(player);
            }
        });
    }

    @Override
    public float hurt(ScaryMonstersMinion minion, DamageSource source, float amount) {
        minion.playSound(SoundEvents.ANVIL_LAND, 2, 1);
        return amount;
    }
}
