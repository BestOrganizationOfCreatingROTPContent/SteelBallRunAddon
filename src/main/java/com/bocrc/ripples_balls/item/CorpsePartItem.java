package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.init.AddonItemsCreativeTab;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseInventory;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.powersystem.standpower.StandInstance;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import com.github.standobyte.jojo.subsystems.StoryPart;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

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
        int slot = partType == CorpseInventory.CorpseParts.ANY ? CorpseData.get(player).getInventory().getFreeSlot() : CorpseData.get(player).getInventory().getSlot(partType);
        InteractionResultHolder<ItemStack> interactionResult = putPart(player, usedHand);

        if (interactionResult.getResult().equals(InteractionResult.SUCCESS)) {
            StandPower standPower = StandPower.get(player);

            if (standPower != null) {
                if (!standPower.hasPower()) {
                    StandType pickedStand = pickStandToGive(player, partType);
                    if (pickedStand != null) {
                        standPower.setStand(pickedStand);
                        CorpseData.get(player).tempStand = pickedStand.getId().toString();
                        CorpseData.get(player).tempStandSlot = slot;
                        if (player instanceof ServerPlayer serverPlayer) {
                            CorpseData.get(player).syncToPlayer(serverPlayer);
                        }
                    }
                }
            }
        }

        return interactionResult;
    }

    private InteractionResultHolder<ItemStack> putPart(Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);

        CorpseData corpseData = CorpseData.get(player);

        corpseData.setHadCorpse(true);

        ItemStack newStack = this.partType.equals(CorpseInventory.CorpseParts.ANY) && !corpseData.getInventory().isFull()?
                corpseData.getInventory().getStackInSlot(corpseData.getInventory().getFreeSlot()): corpseData.getInventory().getPart(partType);
        // for 's bone if slots are full
        if (this.partType == CorpseInventory.CorpseParts.ANY &&
                corpseData.getInventory().isFull()) {
            return InteractionResultHolder.fail(stack);

        } else {
            if (!player.getAbilities().instabuild) {
                player.setItemInHand(usedHand, newStack);
                corpseData.getInventory().putPart(stack); // idk if this would kill any form of exploiting
            } else corpseData.getInventory().putPart(stack.copy());
        }

        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        Player player = ClientProxy.getClientPlayer();
        if (player != null) {
            addStandNamesToTooltip(player, partType, tooltipComponents, context);
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    private static void addStandNamesToTooltip(Player player, CorpseInventory.CorpseParts part, List<Component> tooltipComponents, TooltipContext context) {
        List<AddonStands.CorpseStand> enabled = getEnabledStands();
        for (AddonStands.CorpseStand corpseStand : enabled) {
            if (!corpseStand.guaranteed.test(player, part)) continue;
            float chance = corpseStand.chance.apply(player);
            MutableComponent name = standName(corpseStand.stand.get(), context);
            if (chance < 1) {
                name.append(Component.literal(" (" + Math.round(chance * 100) + "%)").withStyle(ChatFormatting.DARK_GRAY));
            }
            tooltipComponents.add(name);
            if (chance >= 1) return;
        }
        for (AddonStands.CorpseStand corpseStand : enabled) {
            if (corpseStand.condition.test(player, part)) {
                tooltipComponents.add(standName(corpseStand.stand.get(), context));
            }
        }
    }

    private static MutableComponent standName(StandType stand, TooltipContext context) {
        StandInstance standInstance = new StandInstance(stand);
        MutableComponent standName = standInstance.getStandName().plainCopy().withStyle(ChatFormatting.GRAY);
        StandSkin defaultSkin = StandSkinsLoader.getInstance().getSkin(standInstance);
        if (defaultSkin != null) {
            Holder<StoryPart> storyPart = defaultSkin.getStoryPart(context.registries());
            if (storyPart != null) {
                return storyPart.value().getPartIconAsText().copy().append(standName);
            }
        }
        return standName;
    }

    private static List<AddonStands.CorpseStand> getEnabledStands() {
        return AddonStands.STANDS_FROM_CORPSE.stream()
                .filter(corpseStand -> corpseStand.stand.get().isEnabled()
                        && !AddonItemsCreativeTab.isExperimental(corpseStand.stand.get())

                        // TODO: remove / replace with better system
                        && corpseStand.stand.get() != AddonStands.SCARY_MONSTERS.get()
                        && corpseStand.stand.get() != AddonStands.CIVIL_WAR.get()
                ).toList();
    }

    /** {@link com.github.standobyte.jojo.mechanics.standarrow.StandArrowItem#pickStandToGive(LivingEntity entity)} */
    @Nullable
    public static StandType pickStandToGive(LivingEntity entity, @Nullable CorpseInventory.CorpseParts part) {
        List<AddonStands.CorpseStand> enabled = getEnabledStands();
        for (AddonStands.CorpseStand corpseStand : enabled) {
            if (corpseStand.guaranteed.test(entity, part) && entity.getRandom().nextFloat() < corpseStand.chance.apply(entity)) {
                return corpseStand.stand.get();
            }
        }
        List<StandType> stands = enabled.stream()
                .filter(corpseStand -> corpseStand.condition.test(entity, part))
                .<StandType>map(corpseStand -> corpseStand.stand.get()).toList();
        if (stands.isEmpty()) {
            return null;
        }
        return stands.get(entity.getRandom().nextInt(stands.size()));
    }
}
