package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.ui.screen_jojomenu.container.CorpseMenu;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.PigClothesMenu;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.MinionMountMenu;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersWalkableMinion;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AddonContainers {
    public static final DeferredRegister<MenuType<?>> CONTAINERS = DeferredRegister.create(Registries.MENU, RipplesAddon.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<CorpseMenu>> CORPSE_INVENTORY = CONTAINERS.register("corpse",
            key -> new MenuType<>(CorpseMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final DeferredHolder<MenuType<?>, MenuType<PigClothesMenu>> PIG_CLOTHES = CONTAINERS.register("pig_clothes",
            key -> IMenuTypeExtension.create((id, inventory, buf) -> new PigClothesMenu(id, inventory, (Pig) inventory.player.level().getEntity(buf.readVarInt()))));

    public static final DeferredHolder<MenuType<?>, MenuType<MinionMountMenu>> MINION_MOUNT = CONTAINERS.register("minion_mount",
            key -> IMenuTypeExtension.create((id, inventory, buf) -> new MinionMountMenu(id, inventory,
                    (ScaryMonstersWalkableMinion) inventory.player.level().getEntity(buf.readVarInt()), new SimpleContainer(buf.readVarInt() * 3))));
}
