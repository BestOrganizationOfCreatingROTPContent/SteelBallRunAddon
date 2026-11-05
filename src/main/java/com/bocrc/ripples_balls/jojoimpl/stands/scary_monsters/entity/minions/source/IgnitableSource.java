package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gameevent.GameEvent;

public class IgnitableSource extends MinionSource {
    private final int _fuse;
    private final float _power;
    private final SoundEvent _primeSound;

    public IgnitableSource(int fuse, float power, SoundEvent primeSound) {
        _fuse = fuse;
        _power = power;
        _primeSound = primeSound;
    }

    @Override
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(ItemTags.CREEPER_IGNITERS) || minion.getFuse() >= 0) return InteractionResult.PASS;

        SoundEvent sound = stack.is(Items.FIRE_CHARGE) ? SoundEvents.FIRECHARGE_USE : SoundEvents.FLINTANDSTEEL_USE;
        minion.level().playSound(player, minion.getX(), minion.getY(), minion.getZ(), sound, minion.getSoundSource(), 1, minion.getRandom().nextFloat() * 0.4F + 0.8F);
        if (minion.level().isClientSide()) return InteractionResult.SUCCESS;

        ignite(minion, _fuse);
        if (stack.isDamageableItem()) {
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        } else {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public float hurt(ScaryMonstersMinion minion, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FIRE)) return 0;
        if (!source.is(DamageTypeTags.IS_EXPLOSION)) return amount;

        if (minion.getFuse() < 0) ignite(minion, 10 + minion.getRandom().nextInt(20));
        return 0;
    }

    @Override
    public void tick(ScaryMonstersMinion minion) {
        int fuse = minion.getFuse();
        if (fuse < 0) {
            if (minion.isOnFire()) ignite(minion, _fuse);
            return;
        }
        if (fuse == 0) {
            minion.explode(_power);
            return;
        }
        minion.setFuse(fuse - 1);
    }

    private void ignite(ScaryMonstersMinion minion, int ticks) {
        minion.setFuse(ticks);
        minion.level().playSound(null, minion.getX(), minion.getY(), minion.getZ(), _primeSound, minion.getSoundSource(), 1, 1);
        minion.gameEvent(GameEvent.PRIME_FUSE);
    }
}
