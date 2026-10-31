package com.bocrc.ripples_balls.jojoimpl.horse_clothes;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.network.toClient.HorseClothesSyncPacket;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSlotType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class HorseClothesInventory extends ItemStackHandler {
    public static final List<ClothesSlotType> SLOTS = List.of(ClothesSlotType.HEAD, ClothesSlotType.CHEST, ClothesSlotType.LEGS);
    private final Horse horse;

    public HorseClothesInventory(Horse horse) {
        super(SLOTS.size());
        this.horse = horse;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return AddonItems.isHorseClothes(stack) && stack.get(ModItemDataComponents.CLOTHES_PIECE).getSlot().ordinal() == slot;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (horse.level().isClientSide()) return;
        PacketDistributor.sendToPlayersTrackingEntity(horse, new HorseClothesSyncPacket(horse.getId(), copyItems()));
    }

    private List<ItemStack> copyItems() {
        List<ItemStack> items = new ArrayList<>(getSlots());
        for (int i = 0; i < getSlots(); i++) {
            items.add(getStackInSlot(i).copy());
        }
        return items;
    }

    @SubscribeEvent
    public static void syncToTracking(PlayerEvent.StartTracking event) {
        if (!(event.getTarget() instanceof Horse horse) || !horse.hasData(AddonDataAttachmentTypes.HORSE_CLOTHES)) {
            return;
        }
        HorseClothesInventory clothes = horse.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
        PacketDistributor.sendToPlayer((ServerPlayer) event.getEntity(), new HorseClothesSyncPacket(horse.getId(), clothes.copyItems()));
    }

    @SubscribeEvent
    public static void dropClothes(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Horse horse) || !horse.hasData(AddonDataAttachmentTypes.HORSE_CLOTHES)) {
            return;
        }
        HorseClothesInventory clothes = horse.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
        for (int i = 0; i < clothes.getSlots(); i++) {
            ItemStack item = clothes.extractItem(i, 1, false);
            if (item.isEmpty()) continue;
            event.getDrops().add(new ItemEntity(horse.level(), horse.getX(), horse.getY(), horse.getZ(), item));
        }
    }
}