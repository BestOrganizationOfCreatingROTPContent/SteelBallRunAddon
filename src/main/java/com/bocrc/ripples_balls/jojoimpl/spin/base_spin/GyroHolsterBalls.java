package com.bocrc.ripples_balls.jojoimpl.spin.base_spin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.network.toClient.HolsterBallsSyncPacket;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.mechanics.clothes.EntityClothesInventory;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSlotType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber
public class GyroHolsterBalls {
    private static final Map<Player, List<ItemStack>> _sent = new WeakHashMap<>();

    public static boolean hasHolsters(LivingEntity entity) {
        EntityClothesInventory clothes = EntityClothesInventory.getExisting(entity);
        if (clothes != null) {
            var component = clothes.getClothingPiece(ClothesSlotType.CHEST).get(ModItemDataComponents.CLOTHES_PIECE.get());
            if (component != null) {
                var piece = component.getPiece();
                return piece != null && piece.modelId.location().equals(RipplesAddon.resLoc("gyro_zeppeli"));
            }
        }
        return false;
    }

    public static List<ItemStack> getHolsterBalls(Player player) {
        List<ItemStack> balls = new ArrayList<>();
        if (!hasHolsters(player)) return balls;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < Inventory.getSelectionSize() && balls.size() < 2; i++) {
            if (i == inventory.selected) continue;
            ItemStack stack = inventory.getItem(i);
            if (!stack.is(AddonItems.STEEL_BALL.get())) continue;
            for (int j = 0; j < stack.getCount() && balls.size() < 2; j++) {
                balls.add(stack.copyWithCount(1));
            }
        }
        return balls;
    }

    @SubscribeEvent
    public static void syncHolsterBalls(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        List<ItemStack> balls = getHolsterBalls(player);
        List<ItemStack> sent = _sent.get(player);
        if (sent != null && ItemStack.listMatches(sent, balls)) return;
        _sent.put(player, balls);
        PacketDistributor.sendToPlayersTrackingEntity(player, new HolsterBallsSyncPacket(player.getId(), balls));
    }

    @SubscribeEvent
    public static void sendOnStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getTarget() instanceof ServerPlayer target) || !(event.getEntity() instanceof ServerPlayer tracker)) return;
        PacketDistributor.sendToPlayer(tracker, new HolsterBallsSyncPacket(target.getId(), getHolsterBalls(target)));
    }
}