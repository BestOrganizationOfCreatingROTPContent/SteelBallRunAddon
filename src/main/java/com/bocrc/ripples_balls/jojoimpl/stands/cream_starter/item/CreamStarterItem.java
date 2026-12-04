package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonSoundEvents;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.CreamStarterUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.CreamStarterData;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHarmEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.projectile.MeatHealEntity;
import com.github.standobyte.jojo.client.sound.ClientsideSoundsHelper;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.atomic.AtomicInteger;

public class CreamStarterItem extends Item {
    public static final int MAX_AMMO = 600;
    private Vec3 prevPos;
    public CreamStarterItem(Properties properties) {
        super(properties);
    }


    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        CreamStarterData data = stack.get(AddonItemComponents.CREAM_STARTER);
        if(data == null || remainingUseDuration <= 1 || data.getMeat() == 0){
            if(!level.isClientSide){
                livingEntity.releaseUsingItem();
                if(livingEntity instanceof Player){
                    ((Player) livingEntity).getCooldowns().addCooldown(this,20);
                }
            }
        }else {

            if(!data.isHealing()){
                if(!level.isClientSide){
                    MeatHarmEntity meatHarm = new MeatHarmEntity(livingEntity,level);
                    double speed = livingEntity.position().multiply(1,0,1).distanceTo(prevPos)*1.2;
                    CreamStarterUtil.shootFromCan(livingEntity, meatHarm, Math.round(speed)+.4F,.5F);
                    level.addFreshEntity(meatHarm);
                    if(!data.getEffect().isEmpty()){
                        meatHarm.setItem(data.getEffect());
                    }
                }
            }else {
                if(!level.isClientSide) {
                    double speed = livingEntity.position().multiply(1,0,1).distanceTo(prevPos)*1.2;
                    MeatHealEntity healEntity = new MeatHealEntity(livingEntity, level);
                    CreamStarterUtil.shootFromCan(livingEntity, healEntity, Math.round(speed)+.4F,.5F);
                    level.addFreshEntity(healEntity);
                }
            }
            data.setMeat(Math.max(0,data.getMeat()-1));
            if(!level.isClientSide){
                if(data.getUser().isPresent()){
                    Entity owner = ((ServerLevel) level).getEntity(data.getUser().get());
                    if(owner instanceof LivingEntity user){
                        user.setData(AddonDataAttachmentTypes.MEAT,data.getMeat());
                        if(StandPower.get(user) != null && StandPower.get(user).hasPower()){
                            StandPower.get(user).consumeStamina(5,false);
                        }
                    }
                }
            }else {
                level.playLocalSound(livingEntity, ClientsideSoundsHelper.withStandSkin(AddonSoundEvents.SPRAY.get(), StandPower.get(livingEntity)),livingEntity.getSoundSource(),1,1);
            }
            prevPos = livingEntity.position().multiply(1,0,1);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        prevPos = player.position().multiply(1,0,1);
        player.startUsingItem(usedHand);
        ItemStack itemstack = player.getItemInHand(usedHand);
        return InteractionResultHolder.consume(itemstack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 40;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (livingEntity instanceof Player player){
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        super.releaseUsing(stack, level, livingEntity, timeCharged);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if(!level.isClientSide){
            CreamStarterData data = stack.get(AddonItemComponents.CREAM_STARTER);
            if(data!= null){
                if(data.getMeatEffect() <=0 ){
                    data.setEffect(new ItemStack(Items.STRUCTURE_VOID));
                }
                if(data.getUser().isPresent()){
                    Entity owner = ((ServerLevel) level).getEntity(data.getUser().get());
                    if(owner instanceof LivingEntity user && StandPower.get(user) != null && StandPower.get(user).hasPower()){
                        StandPower power = StandPower.get(user);
                        if(!power.isSummoned() || !user.isAlive() || !ItemTracking.hasTrackerId(stack, user.getData(AddonDataAttachmentTypes.CREAM_STARTER_TRACKER)) || duplicate(user)){
                            stack.setCount(0);
                        }
                    }
                }
            }
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }


    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        CreamStarterData data = stack.get(AddonItemComponents.CREAM_STARTER);
        if(target.getType().is(AddonTags.EntityTypes.NO_MEAT) && data !=null && data.getMeat()<MAX_AMMO ){
            data.setMeat(data.getMeat()+2*Math.round(target.getHealth()*2));
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        CreamStarterData data = stack.get(AddonItemComponents.CREAM_STARTER);
        if(data != null){
            return data.getMeat()<MAX_AMMO;
        }
        return super.isBarVisible(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        CreamStarterData data = stack.get(AddonItemComponents.CREAM_STARTER);
        if(data != null){
            float f = Math.max(0.0F, ((float)data.getMeat()) / MAX_AMMO);
            return Mth.hsvToRgb(f / 3.0F, 1.0F, 1.0F);
        }
        return super.getBarColor(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        CreamStarterData data = stack.get(AddonItemComponents.CREAM_STARTER);
        if(data != null){
            return Math.round((float) 13*data.getMeat() /MAX_AMMO);
        }
        return super.getBarWidth(stack);
    }


    private boolean duplicate(LivingEntity user){
        if(user instanceof Player){
            AtomicInteger count = new AtomicInteger(0);
            ((Player) user).getInventory().items.forEach(itemStack -> {
                CreamStarterData data = itemStack.get(AddonItemComponents.CREAM_STARTER);
                if(data != null){
                    if(data.getUser().isPresent() && data.getUser().get() == user.getUUID()){
                        count.set(count.get()+1);
                    }
                }
            });
            return count.get()>1;
        }else {
            return false;
        }
    }


    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }
}
