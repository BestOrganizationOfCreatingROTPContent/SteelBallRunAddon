package com.bocrc.ripples_balls.jojoimpl.horse_clothes;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.network.toClient.HorseClothesSyncPacket;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesDataComponent;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSet;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSlotType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class HorseClothesInventory extends ItemStackHandler {
    public static final List<ClothesSlotType> SLOTS = List.of(ClothesSlotType.HEAD, ClothesSlotType.CHEST, ClothesSlotType.LEGS);
    public static final int PLATE_SLOT = SLOTS.size();
    public static final int SIZE = PLATE_SLOT + 1;
    private final Mob mount;

    public static TagKey<ClothesSet> getClothesTag(Mob mount) {
        if (mount instanceof Horse) return AddonTags.Clothes.HORSE;
        if (mount instanceof Mule) return AddonTags.Clothes.MULE;
        if (mount instanceof Camel) return AddonTags.Clothes.CAMEL;
        if (mount instanceof Pig) return AddonTags.Clothes.PIG;
        return null;
    }

    public HorseClothesInventory(Mob mount) {
        super(SIZE);
        this.mount = mount;
    }

    public static ClothesSlotType bodyPartOf(int slot) {
        return slot == PLATE_SLOT ? ClothesSlotType.CHEST : SLOTS.get(slot);
    }

    @Override
    public void setSize(int size) {
        super.setSize(Math.max(size, SIZE));
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        if (slot == PLATE_SLOT) {
            return stack.is(AddonItems.NUMBER_PLATE) && getClothesTag(mount) != null;
        }
        if (!AddonItems.isHorseClothes(stack)) return false;
        ClothesDataComponent piece = stack.get(ModItemDataComponents.CLOTHES_PIECE);
        return piece.getClothesSet().is(getClothesTag(mount)) && piece.getSlot().ordinal() == slot;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (mount.level().isClientSide()) return;
        PacketDistributor.sendToPlayersTrackingEntity(mount, new HorseClothesSyncPacket(mount.getId(), copyItems()));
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
        if (!(event.getTarget() instanceof Mob mount) || !mount.hasData(AddonDataAttachmentTypes.HORSE_CLOTHES)) {
            return;
        }
        HorseClothesInventory clothes = mount.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
        PacketDistributor.sendToPlayer((ServerPlayer) event.getEntity(), new HorseClothesSyncPacket(mount.getId(), clothes.copyItems()));
    }

    @SubscribeEvent
    public static void openPigClothes(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (!(event.getTarget() instanceof Pig pig) || pig.isBaby() || event.getHand() != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || !player.getMainHandItem().isEmpty())
            return;
        if (!player.level().isClientSide()) {
            player.openMenu(new SimpleMenuProvider((id, inventory, __) -> new PigClothesMenu(id, inventory, pig), pig.getDisplayName()), buf -> buf.writeVarInt(pig.getId()));
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide()));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void dropClothes(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Mob mount) || !mount.hasData(AddonDataAttachmentTypes.HORSE_CLOTHES)) {
            return;
        }
        HorseClothesInventory clothes = mount.getData(AddonDataAttachmentTypes.HORSE_CLOTHES);
        for (int i = 0; i < clothes.getSlots(); i++) {
            ItemStack item = clothes.extractItem(i, 1, false);
            if (item.isEmpty()) continue;
            event.getDrops().add(new ItemEntity(mount.level(), mount.getX(), mount.getY(), mount.getZ(), item));
        }
    }
}