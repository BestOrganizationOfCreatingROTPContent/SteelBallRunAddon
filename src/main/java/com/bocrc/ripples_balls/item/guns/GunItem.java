package com.bocrc.ripples_balls.item.guns;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.sidecontent.item.tommygun.BulletEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

public abstract class GunItem extends Item {
    private static final int AIM_TICKS = 4;

    public GunItem(Properties properties) {
        super(properties);
    }

    public record FireMode(float damage, float spread, int cooldownTicks, float recoil, int bullets) { }

    public record ReloadTiming(float introSeconds, float roundSeconds, float outroSeconds, int animRounds) { }

    public abstract int getMaxAmmo();

    public abstract ReloadTiming getReloadTiming();

    public int getAmmoPerShot() {
        return 1;
    }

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

    public String getPlayerAnimName() {
        return "unknown";
    }

    public Vector3f getFirstPersonView() {
        return new Vector3f(1f, -1f, -9);
    }

    public boolean canAim() {
        return true;
    }

    public Vec3 getMuzzleOffset(boolean aiming) {
        return aiming ? new Vec3(0, -0.11, 1.77) : new Vec3(0.12, -0.42, 2.05);
    }

    public float getAimFovModifier() {
        return 0.7f;
    }

    public Vector3f getFirstPersonAimView() {
        return getFirstPersonView();
    }

    public static boolean isDoubleGun(LivingEntity entity) {
        return entity.getMainHandItem().getItem() instanceof GunItem && entity.getOffhandItem().getItem() instanceof GunItem;
    }

    public static boolean isOffhandOnly(LivingEntity entity) {
        return entity.getMainHandItem().isEmpty() && entity.getOffhandItem().getItem() instanceof GunItem;
    }

    public static ItemStack getMainGun(LivingEntity entity) {
        return isOffhandOnly(entity) ? entity.getOffhandItem() : entity.getMainHandItem();
    }

    private static ItemStack otherHandItem(LivingEntity entity, ItemStack gun) {
        return entity.getOffhandItem() == gun ? entity.getMainHandItem() : entity.getOffhandItem();
    }

    public static boolean isHiddenInHand(LivingEntity entity, ItemStack stack) {
        ItemStack mainHand = entity.getMainHandItem();
        ItemStack offhand = entity.getOffhandItem();
        boolean gunInOffhand = offhand.getItem() instanceof GunItem;
        if (stack == offhand) {
            return mainHand.getItem() instanceof GunItem && (!gunInOffhand || isReloading(mainHand));
        }
        return stack == mainHand && gunInOffhand && isReloading(offhand);
    }

    public static float aimAmount(LivingEntity entity, float partialTick) {
        ItemStack stack = getMainGun(entity);
        if (!(stack.getItem() instanceof GunItem gun) || !gun.canAim() || isReloading(stack) || isDoubleGun(entity)) {
            return 0;
        }

        float leaving = leavingAimAmount(stack, entity.level(), partialTick);
        if (!entity.isUsingItem() || entity.getUseItem().getItem() != gun) {
            return leaving;
        }
        return Math.max(Math.min((entity.getTicksUsingItem() + partialTick) / AIM_TICKS, 1), leaving);
    }

    private static float leavingAimAmount(ItemStack gun, Level level, float partialTick) {
        long endTick = state(gun).aimEndTick();
        if (endTick < 0) {
            return 0;
        }
        return Mth.clamp(1 - (level.getGameTime() - endTick + partialTick) / AIM_TICKS, 0, 1);
    }

    @Override
    public void onStopUsing(ItemStack gun, LivingEntity entity, int count) {
        if (!canAim()) return;

        int ticksAimed = Math.min(getUseDuration(gun, entity) - count, AIM_TICKS);
        gun.set(AddonItemComponents.GUN_STATE, state(gun).withAimEnd(entity.level().getGameTime() - (AIM_TICKS - ticksAimed)));
    }

    @Override
    public int getUseDuration(ItemStack gun, LivingEntity entity) {
        return canAim() ? 72000 : 0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack gun = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND && !isOffhandOnly(player) || !canAim() || isReloading(gun) || isDoubleGun(player)) {
            return InteractionResultHolder.pass(gun);
        }

        player.startUsingItem(hand);
        return InteractionResultHolder.consume(gun);
    }

    protected SoundEvent getShotSound() {
        return AddonSoundEvents.GUN_SHOT.get();
    }

    protected SoundEvent getNoAmmoSound() {
        return AddonSoundEvents.GUN_NO_AMMO.get();
    }

    protected SoundEvent getReloadSound() {
        return null;
    }

    protected SoundEvent getRoundLoadSound() {
        return null;
    }

    protected SoundEvent getReloadEndSound() {
        return AddonSoundEvents.GUN_RELOAD.get();
    }

    public int getAmmo(ItemStack gun) {
        return gun.getOrDefault(ModItemDataComponents.GUN_AMMO, getMaxAmmo());
    }

    private static GunStateComponent state(ItemStack gun) {
        return gun.getOrDefault(AddonItemComponents.GUN_STATE, GunStateComponent.EMPTY);
    }

    public static boolean isReloading(ItemStack gun) {
        return state(gun).reloadTicks() > 0;
    }

    public int getReloadTicks(ItemStack gun) {
        ReloadTiming timing = getReloadTiming();
        int rounds = getMaxAmmo() - getAmmo(gun);
        return Math.round((timing.introSeconds() + rounds * timing.roundSeconds() + timing.outroSeconds()) * 20);
    }

    public float reloadAnimSeconds(ItemStack gun, Level level, float partialTick) {
        ReloadTiming timing = getReloadTiming();
        long startTick = state(gun).reloadStartTick();
        float seconds = Mth.clamp(level.getGameTime() - startTick + 1 + partialTick, 0, getReloadTicks(gun)) / 20;
        if (seconds < timing.introSeconds()) {
            return seconds;
        }

        int rounds = getMaxAmmo() - getAmmo(gun);
        float roundsPassed = (seconds - timing.introSeconds()) / timing.roundSeconds();
        if (roundsPassed < rounds) {
            int round = Mth.floor(roundsPassed);
            int animRound = Math.floorMod(timing.animRounds() - rounds + round, timing.animRounds());
            return timing.introSeconds() + (animRound + roundsPassed - round) * timing.roundSeconds();
        }
        return timing.introSeconds() + (timing.animRounds() + roundsPassed - rounds) * timing.roundSeconds();
    }

    public static float secondsSinceShot(ItemStack gun, Level level, float partialTick) {
        long shotTick = state(gun).lastShotTick();
        if (shotTick < 0) {
            return Float.MAX_VALUE;
        }
        return Math.max(level.getGameTime() - shotTick + partialTick, 0) / 20;
    }

    public boolean canFire(ItemStack gun, Player player) {
        if (player.level().isClientSide() && leavingAimAmount(gun, player.level(), 0) > 0) {
            return false;
        }
        return getAmmo(gun) >= getAmmoPerShot() && !isReloading(gun) && !isReloading(otherHandItem(player, gun)) && !isOnCooldown(gun, player.level());
    }

    public static boolean isOnCooldown(ItemStack gun, Level level) {
        return level.getGameTime() < state(gun).cooldownEndTick();
    }

    public float getAimedBulletSpeed() {
        return 4;
    }

    public boolean fire(ItemStack gun, Player player, FireMode mode) {
        Level level = player.level();
        if (!canFire(gun, player)) {
            if (getAmmo(gun) < getAmmoPerShot() && !isReloading(gun) && !isReloading(otherHandItem(player, gun)) && !isOnCooldown(gun, level)) {
                level.playSound(player, player.getX(), player.getEyeY(), player.getZ(), getNoAmmoSound(), SoundSource.PLAYERS, 1, 1);
            }
            return false;
        }

        gun.set(AddonItemComponents.GUN_STATE, state(gun).withShot(level.getGameTime(), level.getGameTime() + mode.cooldownTicks()));
        if (!player.getAbilities().instabuild) {
            gun.set(ModItemDataComponents.GUN_AMMO, getAmmo(gun) - getAmmoPerShot());
        }
        if (level.isClientSide()) {
            kickCameraWhenShooting(player, mode);
            return true;
        }

        for (int i = 0; i < mode.bullets(); i++) {
            spawnBullet(level, player, mode, player.getOffhandItem() == gun);
        }
        level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), getShotSound(), SoundSource.PLAYERS, 1, 1);
        return true;
    }

    private void spawnBullet(Level level, Player player, FireMode mode, boolean offhand) {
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
        Vec3 pos = muzzlePos(player, offhand).subtract(0, bullet.getBbHeight() / 2, 0);
        LivingEntity target = findAimTarget(player, mode);
        if (target != null) {
            Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.6, 0);
            Vec3 lead = target.getDeltaMovement().scale(pos.distanceTo(targetPos) / getAimedBulletSpeed());
            Vec3 aim = targetPos.add(lead).subtract(pos);
            bullet.shoot(aim.x, aim.y, aim.z, getAimedBulletSpeed(), mode.spread());
        } else {
            Vec3 aim = crosshairPos(player).subtract(pos);
            bullet.shoot(aim.x, aim.y, aim.z, 2f, mode.spread());
        }
        bullet.setPos(pos.x, pos.y, pos.z);
        level.addFreshEntity(bullet);
    }

    private Vec3 muzzlePos(Player player, boolean offhand) {
        Vec3 eyes = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 right = Vec3.directionFromRotation(0, player.getYRot() + 90);
        Vec3 up = right.cross(look);
        Vec3 offset = getMuzzleOffset(player.isUsingItem() && player.getUseItem().getItem() == this).scale(player.getScale());
        double side = (player.getMainArm() == HumanoidArm.LEFT) != offhand ? -offset.x : offset.x;
        Vec3 muzzle = eyes.add(right.scale(side)).add(up.scale(offset.y)).add(look.scale(offset.z));

        double muzzleDist = eyes.distanceTo(muzzle);
        return eyes.distanceTo(crosshairPos(player)) <= muzzleDist + 0.5 ? eyes : muzzle;
    }

    private static Vec3 crosshairPos(Player player) {
        double range = 64;
        Vec3 eyes = player.getEyePosition();
        Vec3 end = eyes.add(player.getLookAngle().scale(range));
        BlockHitResult blockHit = player.level().clip(new ClipContext(eyes, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 hitPos = blockHit.getLocation();
        AABB box = player.getBoundingBox().expandTowards(hitPos.subtract(eyes)).inflate(1);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(player, eyes, hitPos, box, entity -> !entity.isSpectator() && entity.isPickable() && !(entity instanceof BulletEntity), eyes.distanceToSqr(hitPos));
        return entityHit != null ? entityHit.getLocation() : hitPos;
    }

    public void kickCameraWhenShooting(Player player, FireMode mode) {
        player.setYRot(player.getYRot() + (player.getRandom().nextFloat() - 0.5f) * mode.recoil() * 0.5f);
        player.setXRot(Mth.clamp(player.getXRot() - mode.recoil(), -90, 90));
    }

    public boolean startReload(ItemStack gun, Player player) {
        if (isReloading(gun) || isReloading(otherHandItem(player, gun))) return false;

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

        GunStateComponent state = state(gun).withReloadStart(player.level().getGameTime());
        gun.set(AddonItemComponents.GUN_STATE, isServer ? state.withReloadTicks(getReloadTicks(gun)) : state);
        if (isServer) {
            playReloadSound(player, getReloadSound());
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
    }

    private void tickReloadSounds(ItemStack gun, Player player, int tick) {
        ReloadTiming timing = getReloadTiming();
        int rounds = getMaxAmmo() - getAmmo(gun);
        for (int round = 0; round < rounds; round++) {
            if (tick == Math.round((timing.introSeconds() + round * timing.roundSeconds() + 0.1f) * 20)) {
                playReloadSound(player, getRoundLoadSound());
            }
        }
        if (tick == Math.round((timing.introSeconds() + rounds * timing.roundSeconds()) * 20)) {
            playReloadSound(player, getReloadEndSound());
        }
    }

    private static void playReloadSound(Player player, SoundEvent sound) {
        if (sound == null) return;
        player.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(), sound, SoundSource.PLAYERS, 1, 1);
    }

    @Override
    public void inventoryTick(ItemStack gun, Level level, Entity entity, int slot, boolean isSelected) {
        if (level.isClientSide() || !isReloading(gun) || !(entity instanceof Player player)) return;

        if (player.getMainHandItem() != gun && player.getOffhandItem() != gun) {
            gun.set(AddonItemComponents.GUN_STATE, state(gun).withReloadTicks(0));
            return;
        }

        int ticksLeft = state(gun).reloadTicks() - 1;
        gun.set(AddonItemComponents.GUN_STATE, state(gun).withReloadTicks(ticksLeft));
        tickReloadSounds(gun, player, getReloadTicks(gun) - ticksLeft);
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
        tooltip.add(Component.translatable("item.ripples_balls.gun.reload_hint", Component.keybind("key.sneak"), Component.keybind("key.attack")).withStyle(ChatFormatting.GRAY));
    }
}
