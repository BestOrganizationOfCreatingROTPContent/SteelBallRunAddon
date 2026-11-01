package com.bocrc.ripples_balls.item.guns;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.init.ModSoundEvents;
import com.github.standobyte.jojo.sidecontent.item.tommygun.BulletEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

public abstract class GunItem extends Item {
    public GunItem(Properties properties) {
        super(properties);
    }

    public record FireMode(float damage, float spread, int cooldownTicks, float recoil, int bullets) {
    }

    public abstract int getMaxAmmo();

    public abstract int getReloadTicks();

    public abstract List<ItemStack> getFullReloadCost();

    protected abstract FireMode getFireMode();

    public FireMode getCtrlFireMode(ItemStack gun, Level level) {
        return null;
    }

    public FireMode pickFireMode(ItemStack gun, Level level, boolean ctrl) {
        FireMode ctrlMode = ctrl ? getCtrlFireMode(gun, level) : null;
        return ctrlMode != null ? ctrlMode : getFireMode();
    }

    /**
     * if you need to get your *own* target - you can use this instead of basic logic
     * I did it for {@link com.bocrc.ripples_balls.item.guns.RevolverGunItem}
     */
    protected LivingEntity findAimTarget(Player player, FireMode mode) {
        return null;
    }

    protected boolean reloadNeedsHolding() {
        return false;
    }

    public String getPlayerAnimName() {
        return "unknown";
    }

    public Vector3f getFirstPersonView() {
        return new Vector3f(1f, -1f, -9);
    }

    protected SoundEvent getShotSound() {
        return ModSoundEvents.BEARING_SHOT.get();
    }

    protected SoundEvent getNoAmmoSound() {
        return ModSoundEvents.TOMMY_GUN_NO_AMMO.get();
    }

    protected SoundEvent getReloadSound() {
        return SoundEvents.CROSSBOW_LOADING_END.value();
    }

    public int getAmmo(ItemStack gun) {
        return gun.getOrDefault(ModItemDataComponents.GUN_AMMO, getMaxAmmo());
    }

    public static boolean isReloading(ItemStack gun) {
        return gun.getOrDefault(AddonItemComponents.GUN_RELOAD_TICKS, 0) > 0;
    }

    public static float secondsSinceShot(ItemStack gun, Level level, float partialTick) {
        Long shotTick = gun.get(AddonItemComponents.GUN_LAST_SHOT_TICK);
        if (shotTick == null) {
            return Float.MAX_VALUE;
        }
        return Math.max(level.getGameTime() - shotTick + partialTick, 0) / 20;
    }

    public boolean canFire(ItemStack gun, Player player) {
        return getAmmo(gun) > 0 && !isReloading(gun) && !player.getCooldowns().isOnCooldown(this);
    }

    public float getAimedBulletSpeed() {
        return 4;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(gun);
        }

        return startReload(gun, player) ? InteractionResultHolder.consume(gun) : InteractionResultHolder.fail(gun);
    }

    public boolean fire(ItemStack gun, Player player, FireMode mode) {
        Level level = player.level();
        if (!canFire(gun, player)) {
            if (getAmmo(gun) <= 0 && !isReloading(gun) && !player.getCooldowns().isOnCooldown(this)) {
                level.playSound(player, player.getX(), player.getEyeY(), player.getZ(), getNoAmmoSound(), SoundSource.PLAYERS, 1, 1);
            }
            return false;
        }

        player.getCooldowns().addCooldown(this, mode.cooldownTicks());
        gun.set(AddonItemComponents.GUN_LAST_SHOT_TICK, level.getGameTime());
        if (level.isClientSide()) {
            kickCameraWhenShooting(player, mode);
            return true;
        }

        for (int i = 0; i < mode.bullets(); i++) {
            spawnBullet(level, player, mode);
        }
        level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), getShotSound(), SoundSource.PLAYERS, 1, 1);
        gun.set(ModItemDataComponents.GUN_AMMO, getAmmo(gun) - 1);
        return true;
    }

    private void spawnBullet(Level level, Player player, FireMode mode) {
        BulletEntity bullet = new BulletEntity(player, level) {
            @Override
            public float getBaseDamage() {
                return mode.damage();
            }

            @Override
            protected boolean hurtTarget(Entity target, DamageSource dmgSource, float dmgAmount) {
                if (mode.bullets() > 1) {
                    target.invulnerableTime = 0;
                }
                return super.hurtTarget(target, dmgSource, dmgAmount);
            }
        };
        Vec3 pos = player.getEyePosition(1).subtract(0, bullet.getBbHeight() / 2, 0).add(player.getLookAngle());
        LivingEntity target = findAimTarget(player, mode);
        if (target != null) {
            Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.6, 0);
            Vec3 lead = target.getDeltaMovement().scale(pos.distanceTo(targetPos) / getAimedBulletSpeed());
            Vec3 aim = targetPos.add(lead).subtract(pos);
            bullet.shoot(aim.x, aim.y, aim.z, getAimedBulletSpeed(), mode.spread());
        } else {
            bullet.shootFromRotation(player, 2f, mode.spread());
        }
        bullet.setPos(pos.x, pos.y, pos.z);
        level.addFreshEntity(bullet);
    }

    public void kickCameraWhenShooting(Player player, FireMode mode) {
        player.setYRot(player.getYRot() + (player.getRandom().nextFloat() - 0.5f) * mode.recoil() * 0.5f);
        player.setXRot(Mth.clamp(player.getXRot() - mode.recoil(), -90, 90));
    }

    private boolean startReload(ItemStack gun, Player player) {
        if (isReloading(gun)) return false;

        boolean isServer = !player.level().isClientSide();
        if (getAmmo(gun) >= getMaxAmmo()) {
            if (isServer) {
                player.displayClientMessage(Component.translatable("item.ripples_balls.gun.reload_full"), true);
            }
            return false;
        }
        if (!hasReloadCost(gun, player)) {
            if (isServer) {
                player.displayClientMessage(Component.translatable("item.ripples_balls.gun.reload_missing", reloadCostText(gun)), true);
            }
            return false;
        }

        if (isServer) {
            gun.set(AddonItemComponents.GUN_RELOAD_TICKS, getReloadTicks());
        }
        return true;
    }

    private Component reloadCostText(ItemStack gun) {
        MutableComponent text = Component.empty();
        for (ItemStack cost : getFullReloadCost()) {
            if (!text.getSiblings().isEmpty()) {
                text.append(", ");
            }
            text.append(costFor(gun, cost) + " ").append(cost.getHoverName());
        }
        return text;
    }

    private int costFor(ItemStack gun, ItemStack fullCost) {
        return Mth.ceil((float) fullCost.getCount() * (getMaxAmmo() - getAmmo(gun)) / getMaxAmmo());
    }

    private boolean hasReloadCost(ItemStack gun, Player player) {
        if (player.getAbilities().instabuild) return true;

        for (ItemStack cost : getFullReloadCost()) {
            int have = player.getInventory().clearOrCountMatchingItems(stack -> stack.is(cost.getItem()), 0, player.inventoryMenu.getCraftSlots());
            if (have < costFor(gun, cost)) {
                return false;
            }
        }
        return true;
    }

    private void finishReload(ItemStack gun, Player player) {
        if (!hasReloadCost(gun, player)) return;

        if (!player.getAbilities().instabuild) {
            for (ItemStack cost : getFullReloadCost()) {
                player.getInventory().clearOrCountMatchingItems(stack -> stack.is(cost.getItem()), costFor(gun, cost), player.inventoryMenu.getCraftSlots());
            }
        }
        gun.set(ModItemDataComponents.GUN_AMMO, getMaxAmmo());
        player.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(), getReloadSound(), SoundSource.PLAYERS, 1, 1);
    }

    @Override
    public void inventoryTick(ItemStack gun, Level level, Entity entity, int slot, boolean isSelected) {
        if (level.isClientSide() || !isReloading(gun) || !(entity instanceof Player player)) return;

        if (reloadNeedsHolding() && player.getMainHandItem() != gun && player.getOffhandItem() != gun) {
            gun.set(AddonItemComponents.GUN_RELOAD_TICKS, 0);
            return;
        }

        int ticksLeft = gun.get(AddonItemComponents.GUN_RELOAD_TICKS) - 1;
        gun.set(AddonItemComponents.GUN_RELOAD_TICKS, ticksLeft);
        if (ticksLeft <= 0) {
            finishReload(gun, player);
        }
    }

    @Override
    public boolean isBarVisible(ItemStack gun) {
        return getAmmo(gun) < getMaxAmmo();
    }

    @Override
    public int getBarWidth(ItemStack gun) {
        return Math.round((float) getAmmo(gun) * MAX_BAR_WIDTH / getMaxAmmo());
    }

    @Override
    public int getBarColor(ItemStack gun) {
        return Mth.hsvToRgb((float) getAmmo(gun) / getMaxAmmo() / 3, 1, 1);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack gun, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.ripples_balls.gun.ammo", getAmmo(gun), getMaxAmmo()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.ripples_balls.gun.reload_hint", Component.keybind("key.sneak"), Component.keybind("key.use")).withStyle(ChatFormatting.GRAY));
    }
}
