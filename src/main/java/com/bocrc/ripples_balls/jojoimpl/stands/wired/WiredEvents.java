package com.bocrc.ripples_balls.jojoimpl.stands.wired;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.util.functions.JojoModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class WiredEvents {
    @SubscribeEvent
    public static void onItemTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof ItemEntity itemEntity)) return;
        if (itemEntity.level().isClientSide() || itemEntity.tickCount % 4 != 0 || !itemEntity.isAlive()) return;
        if (!(itemEntity.getOwner() instanceof LivingEntity user) || !WiredUtil.isWiredSummoned(user) || !WiredUtil.hasSkill(user, "wired_pot")) return;

        BlockPos cauldronPos = itemEntity.blockPosition();
        if (!itemEntity.level().getBlockState(cauldronPos).is(Blocks.WATER_CAULDRON)) return;
        if (user.distanceToSqr(Vec3.atCenterOf(cauldronPos)) > 16 * 16) return;

        StandPower power = StandPower.get(user);
        if (power == null) return;

        WiredPortalEffect existing = WiredUtil.getPortal(user);
        if (existing != null && existing.pos.equals(cauldronPos)) return;

        WiredPortalEffect portal = new WiredPortalEffect(AddonStandEffects.WIRED_PORTAL.get(), cauldronPos, itemEntity.getItem().copyWithCount(1));
        portal.withStand(power);
        if (!portal.findAndPickExit(false)) {
            JojoModUtil.sendOverlayMsg(user, Component.translatable("ripples_balls.message.no_bait_spot"));
            return;
        }

        if (existing != null && !existing.isStopped()) {
            power.userStandEffects.removeEffect(existing);
        }
        power.userStandEffects.addEffect(portal);

        WiredPortalEffect.splash((ServerLevel) user.level(), WiredUtil.getCauldronWaterCenter(user.level(), cauldronPos), user.getSoundSource(), 1.1F);

        ItemStack stack = itemEntity.getItem();
        stack.shrink(1);
        if (stack.isEmpty()) {
            itemEntity.discard();
        } else itemEntity.setItem(stack);
    }
}
