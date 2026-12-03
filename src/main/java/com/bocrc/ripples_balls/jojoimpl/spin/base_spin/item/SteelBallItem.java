package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.common.ItemAbilities;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class SteelBallItem extends Item implements ProjectileItem {

    public SteelBallItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack ball = SteelBallItem.withSpinCharge(0);
        ItemSpinCharge noId = ball.get(AddonItemComponents.SPIN_CHARGE).copy();
        noId.setId(RipplesAddon.DEFAULT_UUID);
        ball.set(AddonItemComponents.SPIN_CHARGE, noId);
        return ball;
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        return new SteelBallProjectile(null, level, stack.copyWithCount(1), SteelBallProjectile.BallThrow.BASE_THROW);

    }

    public static ItemStack withSpinCharge(float spinCharge) {
        return SteelBallItem.withSpinChargeAndColor(spinCharge, 0x74E400);
    }

    public static ItemStack withDefaultUUID(float spinCharge, int color) {
        ItemStack ball = new ItemStack(AddonItems.STEEL_BALL.get());
        ball.set(AddonItemComponents.SPIN_CHARGE, new ItemSpinCharge(
                RipplesAddon.DEFAULT_UUID,
                50,
                spinCharge,
                false,
                false,
                100));
        ball.set(DataComponents.DYED_COLOR, new DyedItemColor(color, true));
        return ball;
    }

    public static ItemStack withSpinChargeAndColor(float spinCharge, int color) {
        ItemStack ball = new ItemStack(AddonItems.STEEL_BALL.get());
        ball.set(AddonItemComponents.SPIN_CHARGE, new ItemSpinCharge(
                UUID.randomUUID(),
                50,
                spinCharge,
                false,
                false,
                100));
        ball.set(DataComponents.DYED_COLOR, new DyedItemColor(color, true));
        return ball;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        Optional<PlayerPower> power = PlayerPower.getOptional(player);
        if (knowsUnexpectedSteelBallUsages(power)) {
            return InteractionResultHolder.pass(itemstack);
        }
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                AddonSoundEvents.STEEL_BALL_FLYING.get(),
                SoundSource.PLAYERS,
                1,
                0.9F + level.getRandom().nextFloat() * 0.2F
        );
        if (!level.isClientSide) {
            SteelBallProjectile steelBall = new SteelBallProjectile(player, level, itemstack.copyWithCount(1), SteelBallProjectile.BallThrow.BASE_THROW);
            steelBall.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.0F, 2.0F);
            level.addFreshEntity(steelBall);
        }
        itemstack.consume(1, player);

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }

    private boolean knowsUnexpectedSteelBallUsages(Optional<PlayerPower> power) {
        return power.isPresent()
                && power.get().getPowerType() == AddonPlayerPowers.SPIN.get()
                && (power.get().getCurTypeData() != null
                && power.get().getCurTypeData().isSkillUnlocked("unexpected_usages"));
    }

    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
        Optional<PlayerPower> power = PlayerPower.getOptional(player);
        if (!knowsUnexpectedSteelBallUsages(power)) {
            return InteractionResult.FAIL;
        }
        if (entity instanceof IShearable target) {
            BlockPos pos = entity.blockPosition();
            boolean isClient = entity.level().isClientSide();
            if (target.isShearable(player, stack, entity.level(), pos)) {
                List<ItemStack> drops = target.onSheared(player, stack, entity.level(), pos);
                if (!isClient) {
                    for(ItemStack drop : drops) {
                        target.spawnShearedDrop(entity.level(), pos, drop);
                    }
                }

                entity.gameEvent(GameEvent.SHEAR, player);
                if (!isClient) {
                    if (!consumeSpinOnUsage(stack)) return InteractionResult.PASS;
                }

                return InteractionResult.sidedSuccess(isClient);
            }
        }

        return InteractionResult.PASS;
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockpos = context.getClickedPos();
        Player player = context.getPlayer();
        Optional<PlayerPower> power = PlayerPower.getOptional(player);
        if (!knowsUnexpectedSteelBallUsages(power)) {
            return InteractionResult.FAIL;
        }
        if (playerHasShieldUseIntent(context)) {
            return InteractionResult.PASS;
        } else {
            Optional<BlockState> optional = this.evaluateNewBlockState(level, blockpos, player, level.getBlockState(blockpos), context);
            if (optional.isEmpty()) {
                return InteractionResult.PASS;
            } else {
                ItemStack itemstack = context.getItemInHand();
                if (player instanceof ServerPlayer) {
                    CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger((ServerPlayer)player, blockpos, itemstack);
                }

                level.setBlock(blockpos, (BlockState)optional.get(), 11);
                level.gameEvent(GameEvent.BLOCK_CHANGE, blockpos, GameEvent.Context.of(player, (BlockState)optional.get()));
                if (player != null) {
                    if (!consumeSpinOnUsage(itemstack)) return InteractionResult.PASS;
                }

                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
    }

    private static boolean playerHasShieldUseIntent(UseOnContext context) {
        Player player = context.getPlayer();
        return context.getHand().equals(InteractionHand.MAIN_HAND) && player.getOffhandItem().is(Items.SHIELD) && !player.isSecondaryUseActive();
    }

    private Optional<BlockState> evaluateNewBlockState(Level level, BlockPos pos, @Nullable Player player, BlockState state, UseOnContext p_40529_) {
        Optional<BlockState> optional = Optional.ofNullable(state.getToolModifiedState(p_40529_, ItemAbilities.AXE_STRIP, false));
        if (optional.isPresent()) {
            level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
            return optional;
        } else {
            Optional<BlockState> optional1 = Optional.ofNullable(state.getToolModifiedState(p_40529_, ItemAbilities.AXE_SCRAPE, false));
            if (optional1.isPresent()) {
                level.playSound(player, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.levelEvent(player, 3005, pos, 0);
                return optional1;
            } else {
                Optional<BlockState> optional2 = Optional.ofNullable(state.getToolModifiedState(p_40529_, ItemAbilities.AXE_WAX_OFF, false));
                if (optional2.isPresent()) {
                    level.playSound(player, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
                    level.levelEvent(player, 3004, pos, 0);
                    return optional2;
                } else {
                    return Optional.empty();
                }
            }
        }
    }

    @Override
    public boolean canPerformAction(ItemStack stack, net.neoforged.neoforge.common.ItemAbility itemAbility) {
        ItemSpinCharge stackSpinCharge = stack.getOrDefault(
                AddonItemComponents.SPIN_CHARGE.get(),
                new ItemSpinCharge(
                        UUID.randomUUID(),
                        50,
                        0,
                        false,
                        false,
                        100));
        return stackSpinCharge.getSpinCharge() > 1f && net.neoforged.neoforge.common.ItemAbilities.DEFAULT_AXE_ACTIONS.contains(itemAbility);
    }

    private boolean consumeSpinOnUsage(ItemStack stack) {
        ItemSpinCharge stackSpinCharge = stack.getOrDefault(
                AddonItemComponents.SPIN_CHARGE.get(),
                new ItemSpinCharge(
                UUID.randomUUID(),
                50,
                0,
                false,
                false,
                100));
        if (stackSpinCharge.getSpinCharge() > 1f) {
            stackSpinCharge = stackSpinCharge.copy();
            stackSpinCharge.consumeSpinCharge(1f);
            stack.set(AddonItemComponents.SPIN_CHARGE.get(), stackSpinCharge);
            return true;
        }
        return false;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x28D658;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        ItemSpinCharge spinCharge = stack.get(AddonItemComponents.SPIN_CHARGE.get());
        if (spinCharge == null) return 0;
        return Math.round((float)spinCharge.getSpinCharge() * 12 / (float)spinCharge.getMaxSpinCharge());
    }

}
