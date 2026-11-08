package com.bocrc.ripples_balls.item;

import com.bocrc.ripples_balls.init.AddonSpecies;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseInventory;
import com.github.standobyte.jojo.adventure.character.CharacterPersonData;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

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
        InteractionResultHolder<ItemStack> interactionResult = putPart(player, usedHand);

        if (interactionResult.getResult().equals(InteractionResult.SUCCESS)) {
            StandPower standPower = StandPower.get(player);

            if (standPower != null) {
                if (!standPower.hasPower()) {
                    StandType pickedStand = pickStandToGive(player);
                    if (pickedStand != null) {
                        standPower.setStand(pickedStand);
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

    /** {@link com.github.standobyte.jojo.mechanics.standarrow.StandArrowItem#getStandsForPlayer()} */
    public static Stream<StandType> getStandsForPlayer() {
        return StandType.getAllEnabledStands().filter(AddonStands.PLAYER_CAN_GET_FROM_CORPSE::contains);
    }

    /** {@link com.github.standobyte.jojo.mechanics.standarrow.StandArrowItem#pickStandToGive(LivingEntity entity)} */
    @Nullable
    public static StandType pickStandToGive(LivingEntity entity) {
        StandType scaryMonsters = AddonStands.SCARY_MONSTERS.get();
        if (scaryMonsters.isEnabled()) {
            CharacterPersonData character = CharacterPersonData.get(entity);
            if (character != null && character.getSpecies() == AddonSpecies.DINOSAUR) return scaryMonsters;
            if (entity.getRandom().nextFloat() < 0.01F) return scaryMonsters;
        }
        List<StandType> stands = getStandsForPlayer().toList();
        if (!stands.isEmpty()) {
            return stands.get(entity.getRandom().nextInt(stands.size()));
        }
        return null;
    }
}
