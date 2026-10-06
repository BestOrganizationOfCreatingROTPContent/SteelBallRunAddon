package com.bocrc.ripples_balls.jojoimpl.spin.base_spin;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Optional;

@EventBusSubscriber
public class SpinGameplayEventHandler {

    public static boolean knowsSteelBallCreationTechnique(Optional<PlayerPower> power) {
        return power.isPresent()
                && power.get().getPowerType() == AddonPlayerPowers.SPIN.get()
                && (power.get().getCurTypeData() != null
                && power.get().getCurTypeData().isSkillUnlocked("ball_creation"));
    }

    public static boolean itemsCanBeCraftedToSteelBall(ItemStack mainHandStack, ItemStack offHandStack) {
        if ((Block.byItem(mainHandStack.getItem()) == Blocks.IRON_BLOCK && offHandStack.getItem() instanceof DyeItem)
                || (mainHandStack.getItem() instanceof DyeItem && Block.byItem(offHandStack.getItem()) == Blocks.IRON_BLOCK)) {
            ItemSpinCharge ironBlockSpinCharge = Block.byItem(mainHandStack.getItem()) == Blocks.IRON_BLOCK ? mainHandStack.get(AddonItemComponents.SPIN_CHARGE) : offHandStack.get(AddonItemComponents.SPIN_CHARGE);
            if (ironBlockSpinCharge != null) {
                return ironBlockSpinCharge.getSpinCharge() == ironBlockSpinCharge.getMaxSpinCharge();
            }
        }
        return false;
    }

    public static void steelBallCreation(PlayerInteractEvent event) {
        Player player = event.getEntity();
        Optional<PlayerPower> power = PlayerPower.getOptional(player);
        if (knowsSteelBallCreationTechnique(power) && event instanceof ICancellableEvent cancellableEvent) {
            ItemStack mainHandStack = player.getItemInHand(InteractionHand.MAIN_HAND);
            ItemStack offHandStack = player.getItemInHand(InteractionHand.OFF_HAND);
            if (itemsCanBeCraftedToSteelBall(mainHandStack, offHandStack)) {
                cancellableEvent.setCanceled(true);
                int color = mainHandStack.getItem() instanceof DyeItem dye ? dye.getDyeColor().getTextureDiffuseColor()
                        : offHandStack.getItem() instanceof DyeItem dyeItem ? dyeItem.getDyeColor().getTextureDiffuseColor()
                        : 0xFFFFFF;
                mainHandStack.shrink(1);
                offHandStack.shrink(1);
                ItemStack createdSteelBall = SteelBallItem.withSpinChargeAndColor(0, color);
                player.addItem(createdSteelBall);
            }
        }
    }

    @SubscribeEvent
    public static void createSteelBallOnRClick(PlayerInteractEvent.RightClickItem event){
        steelBallCreation(event);
    }

}
