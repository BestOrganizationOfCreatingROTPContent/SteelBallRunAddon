package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ShulkerBoxBlock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddonMinionSources {
    private static final Map<Item, MinionSource> BY_ITEM = new HashMap<>();
    private static final Map<EntityType<?>, MinionSource> BY_ENTITY = new HashMap<>();

    public static final MinionSource NONE = new MinionSource();

    public static final MinionSource TNT = register(new IgnitableSource(80, 4, SoundEvents.TNT_PRIMED), Items.TNT, Items.TNT_MINECART);
    public static final MinionSource CREEPER = registerEntity(new IgnitableSource(30, 3, SoundEvents.CREEPER_PRIMED), EntityType.CREEPER);
    public static final MinionSource END_CRYSTAL = registerEntity(register(new ExplodesOnHitSource(6), Items.END_CRYSTAL), EntityType.END_CRYSTAL);
    public static final MinionSource BED = new BedSource();

    public static final MinionSource BURNING = register(new BurningSource(), Items.CAMPFIRE, Items.SOUL_CAMPFIRE, Items.BLAZE_POWDER, Items.BLAZE_ROD, Items.FIRE_CHARGE);
    public static final MinionSource MELTING = register(new MeltingSource(), Items.LAVA_BUCKET);
    public static final MinionSource MAGMA_BLOCK = register(new MagmaBlockSource(), Items.MAGMA_BLOCK);
    public static final MinionSource MAGMA_CUBE = registerEntity(register(new MagmaCubeSource(), Items.MAGMA_CREAM), EntityType.MAGMA_CUBE);
    public static final MinionSource FREEZING = register(new FreezingSource(), Items.SNOW_BLOCK, Items.SNOWBALL, Items.POWDER_SNOW_BUCKET);
    public static final MinionSource ICE = register(new FreezingWaterSource(), Items.ICE, Items.PACKED_ICE, Items.BLUE_ICE);

    public static final MinionSource REDSTONE_BLOCK = register(new RedstoneSource(15), Items.REDSTONE_BLOCK);
    public static final MinionSource REDSTONE = register(new RedstoneSource(7), Items.REDSTONE);
    public static final MinionSource LEVER = register(new LeverSource(), Items.LEVER);

    public static final MinionSource NOTE_BLOCK = register(new NoteSource(), Items.NOTE_BLOCK);
    public static final MinionSource JUKEBOX = register(new JukeboxSource(), Items.JUKEBOX);
    public static final MinionSource BELL = register(new HurtSoundSource(SoundEvents.BELL_BLOCK), Items.BELL);

    public static final MinionSource THORNS = register(new ThornySource(2), Items.SWEET_BERRIES, Items.POINTED_DRIPSTONE);
    public static final MinionSource CACTUS = register(new CactusSource(), Items.CACTUS);
    public static final MinionSource SLIME = registerEntity(register(new BouncySource(), Items.SLIME_BLOCK, Items.SLIME_BALL), EntityType.SLIME);
    public static final MinionSource STICKY = register(new HitEffectSource(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), Items.HONEY_BLOCK, Items.HONEY_BOTTLE, Items.COBWEB);
    public static final MinionSource WITHER_ROSE = register(new HitEffectSource(MobEffects.WITHER, 100, 0), Items.WITHER_ROSE);
    public static final MinionSource POISONOUS = register(new HitEffectSource(MobEffects.POISON, 100, 0), Items.PUFFERFISH, Items.POISONOUS_POTATO, Items.SPIDER_EYE);

    public static final MinionSource CHEST = register(new StorageSource(27, ChestMenu::threeRows, SoundEvents.CHEST_OPEN), Items.CHEST, Items.TRAPPED_CHEST);
    public static final MinionSource BARREL = register(new StorageSource(27, ChestMenu::threeRows, SoundEvents.BARREL_OPEN), Items.BARREL);
    public static final MinionSource HOPPER = register(new StorageSource(5, HopperMenu::new, SoundEvents.IRON_TRAPDOOR_OPEN), Items.HOPPER);
    public static final MinionSource DISPENSER = register(new StorageSource(9, DispenserMenu::new, SoundEvents.DISPENSER_DISPENSE), Items.DISPENSER, Items.DROPPER);
    public static final MinionSource SHULKER_BOX = register(new StorageSource(27, ShulkerBoxMenu::new, SoundEvents.SHULKER_BOX_OPEN), shulkerBoxes());
    public static final MinionSource ENDER_CHEST = register(new EnderStorageSource(), Items.ENDER_CHEST);

    public static final MinionSource CRAFTING_TABLE = register(WorkstationSource.CRAFTING_TABLE, Items.CRAFTING_TABLE);
    public static final MinionSource SMITHING_TABLE = register(WorkstationSource.SMITHING_TABLE, Items.SMITHING_TABLE);
    public static final MinionSource GRINDSTONE = register(WorkstationSource.GRINDSTONE, Items.GRINDSTONE);
    public static final MinionSource STONECUTTER = register(WorkstationSource.STONECUTTER, Items.STONECUTTER);
    public static final MinionSource LOOM = register(WorkstationSource.LOOM, Items.LOOM);
    public static final MinionSource CARTOGRAPHY_TABLE = register(WorkstationSource.CARTOGRAPHY_TABLE, Items.CARTOGRAPHY_TABLE);
    public static final MinionSource ENCHANTING_TABLE = register(WorkstationSource.ENCHANTING_TABLE, Items.ENCHANTING_TABLE);
    public static final MinionSource ANVIL = register(new AnvilSource(), Items.ANVIL, Items.CHIPPED_ANVIL, Items.DAMAGED_ANVIL);

    public static final MinionSource CAKE = register(new CakeSource(), Items.CAKE);
    public static final MinionSource SIGN = new SignSource();

    public static final MinionSource WARDEN = registerEntity(new WardenSource(), EntityType.WARDEN);
    public static final MinionSource WITHER = registerEntity(new WitherSource(), EntityType.WITHER);
    public static final MinionSource WITHER_SKELETON = registerEntity(new HitEffectSource(MobEffects.WITHER, 200, 0), EntityType.WITHER_SKELETON);
    public static final MinionSource PIGLIN = registerEntity(new PiglinSource(), EntityType.PIGLIN);
    public static final MinionSource MOUNT = registerEntity(new MountSource(), EntityType.HORSE, EntityType.DONKEY, EntityType.MULE, EntityType.LLAMA, EntityType.TRADER_LLAMA,
            EntityType.CAMEL, EntityType.SKELETON_HORSE, EntityType.ZOMBIE_HORSE, EntityType.PIG, EntityType.STRIDER);

    private static MinionSource register(MinionSource source, Item... items) {
        for (Item item : items) {
            BY_ITEM.put(item, source);
        }
        return source;
    }

    private static MinionSource registerEntity(MinionSource source, EntityType<?>... types) {
        for (EntityType<?> type : types) {
            BY_ENTITY.put(type, source);
        }
        return source;
    }

    private static Item[] shulkerBoxes() {
        List<Item> items = new ArrayList<>();
        items.add(Items.SHULKER_BOX);
        for (DyeColor color : DyeColor.values()) {
            items.add(ShulkerBoxBlock.getBlockByColor(color).asItem());
        }
        return items.toArray(new Item[0]);
    }

    public static MinionSource get(ScaryMonstersMinion minion) {
        Item item = minion.sourceAsItem();
        if (item != Items.AIR) {
            if (new ItemStack(item).is(ItemTags.SIGNS) || new ItemStack(item).is(ItemTags.HANGING_SIGNS)) return SIGN;
            return new ItemStack(item).is(ItemTags.BEDS) ? BED : BY_ITEM.getOrDefault(item, NONE);
        }
        if (minion.sourceEntity == null) return NONE;
        return BY_ENTITY.getOrDefault(EntityType.by(minion.sourceEntity).orElse(null), NONE);
    }
}
