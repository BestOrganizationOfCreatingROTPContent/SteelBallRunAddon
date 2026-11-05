package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.item.ItemStack;

public class MinionSource {
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    public float hurt(ScaryMonstersMinion minion, DamageSource source, float amount) {
        return amount;
    }

    public void hitTarget(ScaryMonstersMinion minion, LivingEntity target) {
    }

    public boolean fall(ScaryMonstersMinion minion, float distance) {
        return false;
    }

    public void tick(ScaryMonstersMinion minion) {
    }

    public void saveContents(ScaryMonstersMinion minion) {
    }

    public void dropContents(ScaryMonstersMinion minion) {
    }

    public int redstoneSignal(ScaryMonstersMinion minion) {
        return 0;
    }

    protected void openMenu(ScaryMonstersMinion minion, Player player, MenuConstructor menu) {
        player.openMenu(new SimpleMenuProvider(menu, new ItemStack(minion.sourceAsItem()).getHoverName()));
    }
}
