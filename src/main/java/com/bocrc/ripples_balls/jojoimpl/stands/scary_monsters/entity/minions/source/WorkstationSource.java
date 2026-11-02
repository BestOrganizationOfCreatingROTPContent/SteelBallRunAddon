package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.source;

import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.StonecutterMenu;

import java.util.function.Predicate;

public class WorkstationSource extends MinionSource {
    public static final WorkstationSource CRAFTING_TABLE = new WorkstationSource((id, inventory, access, valid) -> new CraftingMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return valid.test(player);
        }
    });

    public static final WorkstationSource SMITHING_TABLE = new WorkstationSource((id, inventory, access, valid) -> new SmithingMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return valid.test(player);
        }
    });

    public static final WorkstationSource GRINDSTONE = new WorkstationSource((id, inventory, access, valid) -> new GrindstoneMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return valid.test(player);
        }
    });

    public static final WorkstationSource STONECUTTER = new WorkstationSource((id, inventory, access, valid) -> new StonecutterMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return valid.test(player);
        }
    });

    public static final WorkstationSource LOOM = new WorkstationSource((id, inventory, access, valid) -> new LoomMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return valid.test(player);
        }
    });

    public static final WorkstationSource CARTOGRAPHY_TABLE = new WorkstationSource((id, inventory, access, valid) -> new CartographyTableMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return valid.test(player);
        }
    });

    public static final WorkstationSource ENCHANTING_TABLE = new WorkstationSource((id, inventory, access, valid) -> new EnchantmentMenu(id, inventory, access) {
        @Override
        public boolean stillValid(Player player) {
            return valid.test(player);
        }
    });

    private final WorkstationMenu _menu;

    public WorkstationSource(WorkstationMenu menu) {
        _menu = menu;
    }

    @Override
    public InteractionResult use(ScaryMonstersMinion minion, Player player, InteractionHand hand) {
        if (minion.level().isClientSide()) return InteractionResult.SUCCESS;

        ContainerLevelAccess access = ContainerLevelAccess.create(minion.level(), minion.blockPosition());
        openMenu(minion, player, (id, inventory, __) -> _menu.create(id, inventory, access, user -> minion.isInReach(user)));
        return InteractionResult.CONSUME;
    }

    public interface WorkstationMenu {
        AbstractContainerMenu create(int id, Inventory inventory, ContainerLevelAccess access, Predicate<Player> valid);
    }
}
