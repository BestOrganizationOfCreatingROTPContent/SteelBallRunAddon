package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlate;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlateItem;
import com.bocrc.ripples_balls.util.AddonUtil;
import com.github.standobyte.jojo.client.CustomRenderCreativeTab;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.core.JojoMod;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.init.ModItems;
import com.github.standobyte.jojo.init.power.ModStands;
import com.github.standobyte.jojo.mechanics.clothes.ClothesItem;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesDataComponent;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSet;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSlotType;
import com.github.standobyte.jojo.mechanics.standdisc.StandDiscItem;
import com.github.standobyte.jojo.powersystem.standpower.StandInstance;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import com.github.standobyte.jojo.subsystems.StoryPart;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.item.Items;
import net.neoforged.fml.loading.FMLLoader;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class AddonItemsCreativeTab extends CreativeModeTab implements CustomRenderCreativeTab {
    protected int standsRow = -1;
    protected int clothesRow = -1;
    protected int horseClothesRow = -1;
    private final List<HorseSetCell> _horseSetCells = new ArrayList<>();
    private int hiddenSpoilerStands;
    private int devStands;

    public AddonItemsCreativeTab(Builder builder) {
        super(builder);
    }

    @Override
    public void buildContents(CreativeModeTab.ItemDisplayParameters parameters) {
        super.buildContents(parameters);

        Collection<ItemStack> tabItems = new ArrayList<>(getDisplayItems());
        Set<ItemStack> searchItems = ItemStackLinkedSet.createTypeAndComponentsSet();
        searchItems.addAll(getSearchTabDisplayItems());

        this.displayItems = tabItems;
        this.displayItemsSearchTab = searchItems;

        standsRow = (tabItems.size() - 1) / ROWLEN + 1;
        rowBreak(tabItems, true);

        boolean devStandsShown = !FMLLoader.isProduction() && showDevStands;
        List<StandType> stands = StandType.getAllEnabledStands()
                .filter(stand -> !ModStands.EXCLUDE_FROM_CREATIVE_TAB.contains(stand)
                        && stand.getId().getNamespace().equals(RipplesAddon.MOD_ID)
                        && (AddonUtil.isSpoilerStandEnabled(stand)))
                .toList();

        devStands = FMLLoader.isProduction() ? 0 : (int) stands.stream().filter(AddonItemsCreativeTab::isExperimental).count();

        hiddenSpoilerStands = (int) JojoRegistries.DEFAULT_STANDS_REG.stream()
                .filter(stand -> !AddonUtil.isSpoilerStandEnabled(stand) && (devStandsShown || !isExperimental(stand)))
                .count() + (RipplesAddon.config.getCommon().enableSpoilerStands.getAsBoolean()? 0: 1);

        stands.stream()
                .filter(stand -> devStandsShown || !isExperimental(stand))
                .map(StandInstance::new)
                .sorted(discsOrder(parameters.holders()))
                .map(StandDiscItem::withStand)
                .forEach(item -> {
                    tabItems.add(item);
                    searchItems.add(item);
                });

        if (RipplesAddon.config.getCommon().enableSpoilerStands.getAsBoolean()) {
            StandInstance theWorld = new StandInstance(ModStands.THE_WORLD.get());
            theWorld.setCustomSkin(Optional.of(RipplesAddon.resLoc("the_world_sbr")));
            tabItems.add(StandDiscItem.withStand(theWorld));
            searchItems.add(StandDiscItem.withStand(theWorld));
        }

        clothesRow = (tabItems.size() - 1) / ROWLEN + 1;
        rowBreak(tabItems, true);
        addClothes(parameters, tabItems, searchItems, false);

        horseClothesRow = (tabItems.size() - 1) / ROWLEN + 1;
        rowBreak(tabItems, true);
        addHorseClothes(parameters, tabItems, searchItems);
    }

    public static boolean isExperimental(StandType stand) {
        if (stand == null) return false;
        return stand.discCategoryPriority == 300;
    }

    private record Mount(TagKey<ClothesSet> tag, ItemStack icon, EntityType<?> type) {}

    private static final List<Mount> MOUNTS = List.of(
            new Mount(AddonTags.Clothes.HORSE, new ItemStack(Items.HORSE_SPAWN_EGG), EntityType.HORSE),
            new Mount(AddonTags.Clothes.MULE, new ItemStack(Items.MULE_SPAWN_EGG), EntityType.MULE),
            new Mount(AddonTags.Clothes.CAMEL, new ItemStack(Items.CAMEL_SPAWN_EGG), EntityType.CAMEL),
            new Mount(AddonTags.Clothes.PIG, new ItemStack(Items.PIG_SPAWN_EGG), EntityType.PIG));

    private static final ClothesSlotType[] HORSE_SLOTS = { ClothesSlotType.HEAD, ClothesSlotType.CHEST, ClothesSlotType.LEGS };
    private static final ResourceLocation MISSING_PIECE = RipplesAddon.resLoc("container/slot/missing_piece");
    private static final int HORSE_SET_WIDTH = 1 + HORSE_SLOTS.length;

    private record HorseSetCell(int index, Mount mount, boolean missingPiece) {}

    private void addHorseClothes(CreativeModeTab.ItemDisplayParameters parameters, Collection<ItemStack> tabItems, Collection<ItemStack> searchItems) {
        _horseSetCells.clear();
        ClothesItem clothesFactory = ModItems.CLOTHES_BASE_ITEM.get();
        parameters.holders().lookup(JojoRegistries.CLOTHES_SETS_REG_KEY).ifPresent(clothesSets -> {
            for (Mount mount : MOUNTS) {
                clothesSets.listElements()
                        .filter(setHolder -> setHolder.is(mount.tag()))
                        .sorted(Comparator.comparing(setHolder -> setHolder.key().location().getPath()))
                        .forEach(setHolder -> addHorseSet(setHolder, mount, clothesFactory, tabItems, searchItems));
            }
        });

        rowBreak(tabItems, false);
        List<ItemStack> plates = List.of(
                AddonItems.NUMBER_PLATE.toStack(),
                NumberPlateItem.canon("valkyrie", new NumberPlate("636", 0x3DA39F, 0x3DA39F, 0x1D4A78)),
                NumberPlateItem.canon("slow_dancer", new NumberPlate("939", 0x62B6DC, 0xF4F1E6, 0x2B2F3D)),
                NumberPlateItem.canon("silver_bullet", new NumberPlate("001", 0x62B6DC, 0xF4F1E6, 0x2B2F3D)),
                NumberPlateItem.canon("urmds_camel", new NumberPlate("017", 0x62B6DC, 0xF4F1E6, 0x2B2F3D)));
        tabItems.addAll(plates);
        searchItems.addAll(plates);
    }

    private void addHorseSet(Holder<ClothesSet> setHolder, Mount mount, ClothesItem clothesFactory, Collection<ItemStack> tabItems, Collection<ItemStack> searchItems) {
        ItemStack[] pieces = new ItemStack[HORSE_SLOTS.length];
        boolean any = false;
        for (int i = 0; i < HORSE_SLOTS.length; i++) {
            ClothesDataComponent component = ClothesItem.makeItemComponent(setHolder, HORSE_SLOTS[i]);
            pieces[i] = component != null ? clothesFactory.makeClothesPieceStack(component) : ItemStack.EMPTY;
            any |= !pieces[i].isEmpty();
        }
        if (!any) return;

        int col = tabItems.size() % ROWLEN;
        int padTo = col == 0 ? 0 : col <= HORSE_SET_WIDTH ? HORSE_SET_WIDTH + 1 : ROWLEN;
        while (tabItems.size() % ROWLEN != padTo % ROWLEN) {
            tabItems.add(ItemStack.EMPTY);
        }

        _horseSetCells.add(new HorseSetCell(tabItems.size(), mount, false));
        tabItems.add(ItemStack.EMPTY);
        for (ItemStack piece : pieces) {
            if (piece.isEmpty()) {
                _horseSetCells.add(new HorseSetCell(tabItems.size(), mount, true));
            } else {
                searchItems.add(piece);
            }
            tabItems.add(piece);
        }
    }

    private void addClothes(CreativeModeTab.ItemDisplayParameters parameters, Collection<ItemStack> tabItems, Collection<ItemStack> searchItems, boolean horseClothes) {
        // add clothes items
        ClothesItem clothesFactory = ModItems.CLOTHES_BASE_ITEM.get();
        parameters.holders()
                .lookup(JojoRegistries.CLOTHES_SETS_REG_KEY)
                .ifPresent(
                        clothesSets -> clothesSets.listElements()
                                .map(setHolder -> {
                                    List<ItemStack> items = new ArrayList<>(ClothesSlotType.values().length);
                                    for (ClothesSlotType slot : ClothesSlotType.values()) {
                                        ClothesDataComponent component = ClothesItem.makeItemComponent(setHolder, slot);
                                        if (component != null) {
                                            ItemStack item = clothesFactory.makeClothesPieceStack(component);
                                            if (horseClothes ? AddonItems.isHorseClothes(item) : AddonItems.isHumanSBRClothes(item)) {
                                                items.add(item);
                                            }
                                        }
                                    }
                                    return items;
                                })
                                .filter(setItems -> !setItems.isEmpty())
                                .forEach(setItems -> {
                                    int setSize = setItems.size();
                                    int rowSpace = ROWLEN - tabItems.size() % ROWLEN;

                                    int spacesToAdd;
                                    // if the set doesn't fit on the row, move it to the next row
                                    if (rowSpace < setSize) spacesToAdd = rowSpace;
                                        // if it's not the beginning of the row, add a space between the previous and this sets
                                    else if (rowSpace < ROWLEN && rowSpace >= setSize + (horseClothes ? 2 : 1)) spacesToAdd = horseClothes ? 2 : 1;
                                    else spacesToAdd = 0;
                                    for (int i = 0; i < spacesToAdd; i++) {
                                        tabItems.add(ItemStack.EMPTY);
                                    }

                                    for (ItemStack item : setItems) {
                                        tabItems.add(item);
                                        searchItems.add(item);
                                    }
                                }));
    }

    public static final int ROWLEN = 9;
    public static void rowBreak(Collection<ItemStack> items, boolean addExtraRow) {
        int size = items.size();
        int toAdd = size > 0 ? ROWLEN - ((size - 1) % ROWLEN + 1) : 0;
        if (addExtraRow) {
            toAdd += 9;
        }
        for (int i = 0; i < toAdd; i++) {
            items.add(ItemStack.EMPTY);
        }
    }

    public static Comparator<StandInstance> discsOrder(HolderLookup.Provider registries) {
        return Comparator
                .comparing((StandInstance stand) -> StoryPart.getStoryPart(stand, registries), StoryPart.COMPARATOR)
                .thenComparingInt((StandInstance stand) -> stand.getStandType().discStoryPartPriority)
                .thenComparingInt((StandInstance stand) -> stand.getStandType().discCategoryPriority);
    }


    public static final ResourceLocation CATEGORY_STANDS = JojoMod.resLoc("textures/gui/container/creative_stands.png");
    public static final ResourceLocation CATEGORY_CLOTHES = JojoMod.resLoc("textures/gui/container/creative_clothes.png");
    public static final ResourceLocation CATEGORY_HORSE_CLOTHES = JojoMod.resLoc("textures/gui/container/creative_clothes.png");

    public boolean spoilerWarningHovered;
    public boolean devStandsToggleHovered;
    public static boolean showDevStands = true;
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick,
                       CreativeModeInventoryScreen screen, int rowScrolled) {
        spoilerWarningHovered = false;
        devStandsToggleHovered = false;
        if (standsRow >= 0) {
            renderCategoryNameAt(guiGraphics, standsRow - rowScrolled,
                    CATEGORY_STANDS,
                    Component.translatable("item.jojo_ripples.creative_tab.stand_discs"),
                    screen);
            renderSpoilerWarning(guiGraphics, mouseX, mouseY, standsRow - rowScrolled, screen);
            renderDevStandsToggle(guiGraphics, mouseX, mouseY, standsRow - rowScrolled, screen);
        }

        if (clothesRow >= 0) {
            renderCategoryNameAt(guiGraphics, clothesRow - rowScrolled,
                    CATEGORY_CLOTHES,
                    Component.translatable("jojo_ripples.menu.player.clothes"),
                    screen);
        }

        if (horseClothesRow >= 0) {
            renderCategoryNameAt(guiGraphics, horseClothesRow - rowScrolled,
                    CATEGORY_HORSE_CLOTHES,
                    Component.translatable("ripples_balls.menu.mount.clothes"),
                    screen);
        }

        renderHorseSetCells(guiGraphics, mouseX, mouseY, screen, rowScrolled);
    }

    private void renderSpoilerWarning(GuiGraphics guiGraphics, int mouseX, int mouseY, int row, CreativeModeInventoryScreen screen) {
        if (hiddenSpoilerStands == 0 || row < 0 || row > 4) return;
        int x = screen.getGuiLeft() + 8 + 162 - 17;
        int y = screen.getGuiTop() + 17 + row * 18 + 1;
        guiGraphics.blitSprite(JojoMod.resLoc("warning"), x, y, 16, 16);
        spoilerWarningHovered = mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16;
        if (spoilerWarningHovered) {
            guiGraphics.renderComponentTooltip(screen.getMinecraft().font, List.of(
                    Component.translatable("ripples_balls.spoiler_warning.creative_tab").withStyle(ChatFormatting.YELLOW),
                    Component.translatable("ripples_balls.spoiler_warning.creative_tab.hidden", hiddenSpoilerStands).withStyle(ChatFormatting.GRAY),
                    Component.translatable("ripples_balls.spoiler_warning.creative_tab.how").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)),
                    mouseX, mouseY);
        }
    }

    private void renderDevStandsToggle(GuiGraphics guiGraphics, int mouseX, int mouseY, int row, CreativeModeInventoryScreen screen) {
        if (devStands == 0 || row < 0 || row > 4) return;
        int x = screen.getGuiLeft() + 8 + 162 - 17 - (hiddenSpoilerStands > 0 ? 18 : 0);
        int y = screen.getGuiTop() + 17 + row * 18 + 1;
        devStandsToggleHovered = mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16;
        guiGraphics.blitSprite(JojoMod.resLoc("widget/visibility_toggle_" + (showDevStands ? "on" : "off") + (devStandsToggleHovered ? "_hovered" : "")), x + 3, y + 3, 10, 10);
        if (devStandsToggleHovered) {
            guiGraphics.renderComponentTooltip(screen.getMinecraft().font, List.of(
                    Component.translatable(showDevStands ? "ripples_balls.creative_tab.dev_stands.shown" : "ripples_balls.creative_tab.dev_stands.hidden", devStands).withStyle(ChatFormatting.YELLOW),
                    Component.translatable("ripples_balls.creative_tab.dev_stands.how").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC)),
                    mouseX, mouseY);
        }
    }

    private void renderHorseSetCells(GuiGraphics guiGraphics, int mouseX, int mouseY, CreativeModeInventoryScreen screen, int rowScrolled) {
        Mount hovered = null;
        for (HorseSetCell cell : _horseSetCells) {
            int row = cell.index() / ROWLEN - rowScrolled;
            if (row < 0 || row > 4) continue;
            int x = screen.getGuiLeft() + 9 + cell.index() % ROWLEN * 18;
            int y = screen.getGuiTop() + 18 + row * 18;
            if (cell.missingPiece()) {
                guiGraphics.blitSprite(MISSING_PIECE, x, y, 16, 16);
            }
            else {
                guiGraphics.renderFakeItem(cell.mount().icon(), x, y);
                if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                    hovered = cell.mount();
                }
            }
        }
        if (hovered != null) {
            guiGraphics.renderTooltip(screen.getMinecraft().font, hovered.type().getDescription(), mouseX, mouseY);
        }
    }

    public void renderCategoryNameAt(GuiGraphics guiGraphics, int row, ResourceLocation background, Component name, CreativeModeInventoryScreen screen) {
        if (row >= 0 && row <= 4) {
            Minecraft mc = screen.getMinecraft();
            int x = screen.getGuiLeft() + 8;
            int y = screen.getGuiTop() + 17 + row * 18;
            BlitFloat.blit(guiGraphics.pose(), mc, background,
                    x, y, 162, 18, 0,
                    0, 0, 162, 18, 256, 32,
                    BlitFloat.NO_TINT);
            guiGraphics.drawString(mc.font, name, x, y + 5, this.getLabelColor(), false);
        }
    }
}
