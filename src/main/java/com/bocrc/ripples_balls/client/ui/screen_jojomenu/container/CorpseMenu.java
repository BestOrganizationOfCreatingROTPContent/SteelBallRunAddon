package com.bocrc.ripples_balls.client.ui.screen_jojomenu.container;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.ui.screen_jojomenu.SBRMenuTabs;
import com.bocrc.ripples_balls.init.AddonContainers;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseInventory;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.IJojoMenuScreen;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.TabCategory;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

// Despite this being in the client package this one is called on a server too
public class CorpseMenu extends AbstractContainerMenu implements IJojoMenuScreen {
    // todo change textures and make it 20x
    public static final ResourceLocation TEXTURE = RipplesAddon.resLoc("textures/gui/paper_style/widget/slot.png");

    private final ItemStackHandler inventory;
    private final Player player;

    private Tab tab;
    private TabCategory tabCategory;

    public CorpseMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory.player);
    }

    public CorpseMenu(int containerId, Inventory playerInventory, Player player) {
        this(containerId, playerInventory.player);
    }

    public CorpseMenu(int containerId, Player player) {
        super(AddonContainers.CORPSE_INVENTORY.get(), containerId);
        this.inventory = CorpseData.get(player).getInventory();
        this.player = player;

        this.tab = SBRMenuTabs.CORPSE_TAB;
        this.tabCategory = tab.getCategory();

        initSlots();
    }


    protected void initSlots() {
        addCorpseSlot(getWindowWidth() - 60, 30, CorpseInventory.CorpseParts.SKULL);
        addCorpseSlot(60, 30, CorpseInventory.CorpseParts.EYES);

        addCorpseSlot(95, 75, CorpseInventory.CorpseParts.BODY);
        addCorpseSlot(105, 115, CorpseInventory.CorpseParts.SPINE);
        addCorpseSlot(getWindowWidth() - 90, 80, CorpseInventory.CorpseParts.HEART);

        addCorpseSlot(40, 80, CorpseInventory.CorpseParts.RIGHT_ARM);
        addCorpseSlot(getWindowWidth() - 40, 80, CorpseInventory.CorpseParts.LEFT_ARM);

        addCorpseSlot(50, 160, CorpseInventory.CorpseParts.RIGHT_LEG);
        addCorpseSlot(getWindowWidth() - 50, 160, CorpseInventory.CorpseParts.LEFT_LEG);
    }

    // todo quick interaction with slots (item auto-throwing)

    private void addCorpseSlot(int windowPosX, int windowPosY, CorpseInventory.CorpseParts partType) {
        int width = 20;
        int height = 20;
        windowPosX -= width / 2;
        windowPosY += (int)(height * 0.75f) - 9; // Minecraft.getInstance().font.lineHeight;
        windowPosX = Math.clamp(windowPosX, 0, getWindowWidth());
        windowPosY = Math.clamp(windowPosY, 0, getWindowHeight());
        int x = windowPosX + getWindowX();
        int y = windowPosY + getWindowY();

        this.addSlot(new SlotItemHandler(this.inventory, partType.ordinal() - 1, x, y));
    }

    private int getWindowX() { return (0) / 2; }
    private int getWindowY() { return (0) / 2; }

    @Override
    public ItemStack quickMoveStack(Player player, int i) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive();
    }

    @Override
    public TabCategory getTabCategory() {
        return tabCategory;
    }

    @Override
    public Tab getTab() {
        return tab;
    }

    public static void openOnButtonClick(ServerPlayer player) {
        player.doCloseContainer();
        // !!! ПОДДЕРЖИВАЮ !!!
        // MenuSupplier, MenuConstructor, MenuProvider, ёбаный ваш рот, какой долбоёб все эти интерфейсы писал, заебёшься в этом ООПшном говне копаться
        player.openMenu(new SimpleMenuProvider(CorpseMenu::new, CommonComponents.EMPTY));
    }
}
