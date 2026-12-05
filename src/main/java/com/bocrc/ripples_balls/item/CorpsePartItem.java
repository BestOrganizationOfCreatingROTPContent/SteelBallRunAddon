package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.AddonItemsCreativeTab;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseInventory;
import com.bocrc.ripples_balls.util.AddonUtil;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.event.SusBlockLootEvent;
import com.github.standobyte.jojo.init.ModParticles;
import com.github.standobyte.jojo.powersystem.standpower.StandInstance;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import com.github.standobyte.jojo.util.OOPMoment;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class CorpsePartItem extends Item {
    protected final CorpseInventory.CorpseParts partType;

    public CorpsePartItem(Item.Properties properties, CorpseInventory.CorpseParts partType) {
        super(properties);
        this.partType = partType;
    }

    public CorpseInventory.CorpseParts getType() {
        return this.partType;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        CorpseData.get(player).setHadCorpse(true);
        if (partType == CorpseInventory.CorpseParts.ANY && CorpseData.get(player).getInventory().isFull()) return InteractionResultHolder.fail(stack);

        ItemStack oldPart = partType == CorpseInventory.CorpseParts.ANY? CorpseData.get(player).getInventory().getStackInSlot(CorpseData.get(player).getInventory().getFreeSlot())
                : CorpseData.get(player).getInventory().getPart(partType);
        if (!player.getAbilities().instabuild) {
            player.setItemInHand(usedHand, oldPart);
            CorpseData.get(player).getInventory().putPart(stack);
        } else CorpseData.get(player).getInventory().putPart(stack.copy());

        grantStand(player, partType);

        return InteractionResultHolder.success(stack);
    }

    public static void grantStand(Player player, CorpseInventory.CorpseParts partType) {
        StandPower standPower = StandPower.get(player);
        if (standPower == null || standPower.hasPower()) return;

        StandType pickedStand = null;
        String rolledId = CorpseData.get(player).rolledStands.get(partType);
        for (AddonStands.CorpseStand corpseStand : getEnabledStands()) {
            if (rolledId != null && corpseStand.stand.get().getId().toString().equals(rolledId) && canGiveStand(player, partType, corpseStand.stand.get())) {
                pickedStand = corpseStand.stand.get();
            }
        }
        if (pickedStand == null) {
            pickedStand = pickStandToGive(player, partType);
            if (pickedStand != null) CorpseData.get(player).rolledStands.put(partType, pickedStand.getId().toString());
        }

        if (pickedStand != null) {
            standPower.setStand(pickedStand);
            CorpseData.get(player).tempStand = pickedStand.getId().toString();
            if (player instanceof ServerPlayer serverPlayer) {
                CorpseData.get(player).syncToPlayer(serverPlayer);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        Player player = ClientProxy.getClientPlayer();
        if (player != null) {
            boolean sure = false;
            for (AddonStands.CorpseStand corpseStand : getEnabledStands()) {
                if (sure || !corpseStand.guaranteed.test(player, partType)) continue;
                MutableComponent name = standName(corpseStand.stand.get(), context);
                if (corpseStand.chance.apply(player) < 1) {
                    name.append(Component.literal(" (" + Math.round(corpseStand.chance.apply(player) * 100) + "%)").withStyle(ChatFormatting.DARK_GRAY));
                } else sure = true;
                tooltipComponents.add(name);
            }

            if (!sure) {
                for (AddonStands.CorpseStand corpseStand : getEnabledStands()) {
                    if (corpseStand.condition.test(player, partType)) {
                        tooltipComponents.add(standName(corpseStand.stand.get(), context));
                    }
                }
            }
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    private static MutableComponent standName(StandType stand, TooltipContext context) {
        StandSkin defaultSkin = StandSkinsLoader.getInstance().getSkin(new StandInstance(stand));
        MutableComponent standName = new StandInstance(stand).getStandName().plainCopy().withStyle(ChatFormatting.GRAY);
        return defaultSkin != null && defaultSkin.getStoryPart(context.registries()) != null? defaultSkin.getStoryPart(context.registries()).value().getPartIconAsText().copy().append(standName)
                : standName;
    }

    private static List<AddonStands.CorpseStand> getEnabledStands() {
        return AddonStands.STANDS_FROM_CORPSE.stream()
                .filter(corpseStand -> corpseStand.stand.get().isEnabled()
                        && !AddonItemsCreativeTab.isExperimental(corpseStand.stand.get())
                        && corpseStand.stand.get() != AddonStands.SCARY_MONSTERS.get()
                        && corpseStand.stand.get() != AddonStands.CIVIL_WAR.get()
                ).toList();
    }

    public static boolean canGiveStand(LivingEntity entity, CorpseInventory.CorpseParts part, StandType stand) {
        return getEnabledStands().stream().anyMatch(corpseStand -> corpseStand.stand.get() == stand
                && (corpseStand.guaranteed.test(entity, part) || corpseStand.condition.test(entity, part)));
    }

    @Nullable
    public static StandType pickStandToGive(LivingEntity entity, @Nullable CorpseInventory.CorpseParts part) {
        for (AddonStands.CorpseStand corpseStand : getEnabledStands()) {
            if (corpseStand.guaranteed.test(entity, part) && entity.getRandom().nextFloat() < corpseStand.chance.apply(entity)) {
                return corpseStand.stand.get();
            }
        }

        List<StandType> stands = getEnabledStands().stream()
                .filter(corpseStand -> corpseStand.condition.test(entity, part))
                .<StandType>map(corpseStand -> corpseStand.stand.get()).toList();
        return stands.isEmpty()? null: stands.get(entity.getRandom().nextInt(stands.size()));
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void replaceStandArrowsWithCorpse(SusBlockLootEvent event) {
        if (event.replacementItem != null) return;

        Holder<CorpsePartItem> itemHolder = Holder.direct(AddonItems.SAINTS_LEFT_ARM.value());
        Player player = event.player instanceof Player p? p: null;
        RandomSource random = OOPMoment.RANDOM;

        if (player == null) return;
        boolean hasArm = CorpseData.get(player).getInventory().getPart(itemHolder.value().getType()) != ItemStack.EMPTY;

        if (!hasArm && random.nextFloat() < 0.2f) {} else itemHolder = null;

        if (itemHolder != null) {
            ItemStack item = itemHolder.value().getDefaultInstance();
            event.replacementItem = item;
            event.sendMenacingParticles = true;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDeathDrops(LivingDropsEvent event) {
        dropCorpseParts(event);
    }

    private static void dropCorpseParts(LivingDropsEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (!event.getEntity().level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
                if (!CorpseData.get(player).getInventory().isEmpty()) {
                    CorpseData.get(player).getInventory().forEach((slot, item) -> {
                        event.getDrops().add(new ItemEntity(
                                event.getEntity().level(),
                                player.position().x(),
                                player.position().y(),
                                player.position().z(),
                                item));
                        CorpseData.get(player).getInventory().clearPart(slot);
                    });
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void entityTickEvent(EntityTickEvent.Post event) {
        pushCorpseParts(event); // (??) it sometimes desyncs for some reason fixme
    }

    private static void pushCorpseParts(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof ItemEntity item && !item.hasPickUpDelay() && item.getItem().getItem() instanceof CorpsePartItem part) {
            List<Player> nearbyPlayers = item.level().getEntitiesOfClass(Player.class, item.getBoundingBox().inflate(8), e -> {
                if (e instanceof Player p) {
                    StandPower power = StandPower.get(p);
                    return power == null || power.getPowerType() == null ||
                            CorpseData.get(p).getInventory().getPart(part.getType()).getCount() < item.getItem().getMaxStackSize();
                } return false;
            });
            Player player = AddonUtil.getNearestEntity(nearbyPlayers, item);
            if (player == null) return;
            Vec3 toPlayer = player.position().subtract(item.position()).normalize();
            item.addDeltaMovement(toPlayer.scale(0.01));
            if (player.level().isClientSide()) {
                if (item.getRandom().nextFloat() < 0.1f)
                    player.level().addParticle(ModParticles.MENACING.get(), item.getRandomX(1), item.getRandomY() + 0.2, item.getRandomZ(1), 0, 0, 0);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onItemPickup(ItemEntityPickupEvent.Pre event) {
        pickupCorpse(event);
    }

    private static void pickupCorpse(ItemEntityPickupEvent.Pre event) {
        if (event.getPlayer().isCreative()) return;
        ItemStack stack = event.getItemEntity().getItem();
        if (stack.getItem() instanceof CorpsePartItem part && !event.getItemEntity().hasPickUpDelay()) {
            var data = CorpseData.get(event.getPlayer());
            var inventory = data.getInventory();
            if (inventory.getPart(part.getType()).getCount() >= stack.getMaxStackSize()) return;
            int left = inventory.insertItem(inventory.getSlot(part.getType()), stack.copy(), false).getCount();
            if (left == stack.getCount()) return;
            data.setHadCorpse(true);
            CorpsePartItem.grantStand(event.getPlayer(), part.getType());
            stack.setCount(left);
        }
    }
}
