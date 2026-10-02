package com.bocrc.ripples_balls.client.ui.screen_jojomenu;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinUnlockableSkill;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.IJojoMenuScreen;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.Tab;
import com.github.standobyte.jojo.client.ui.screen_jojomenu.TabCategory;
import com.github.standobyte.jojo.client.ui.utils.BlitFloat;
import com.github.standobyte.jojo.core.JojoMod;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

// see <AdvancementsTab>

public class SpinSkillsScreen extends Screen implements IJojoMenuScreen {
    public static final ResourceLocation WINDOW = RipplesAddon.resLoc("textures/gui/paper_style/spin_scroll.png");
    protected ResourceLocation texture;
    protected TabCategory category;
    protected Tab tab;
    private double scrollX;
    private double scrollY;
    private boolean centered;

    public SpinSkillsScreen(Component title, TabCategory category, Tab tab) {
        this(title, category, tab, WINDOW);
    }

    public SpinSkillsScreen(Component title, TabCategory category, Tab tab, ResourceLocation texture) {
        super(title);
        this.category = category;
        this.tab = tab;
        this.texture = texture;
    }

    @Override
    public TabCategory getTabCategory() {
        return category;
    }

    @Override
    public Tab getTab() {
        return tab;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float p_283123_) {
        super.render(guiGraphics, mouseX, mouseY, p_283123_);
        int x = getWindowX(this);
        int y = getWindowY(this);
        int width = getWindowWidth();
        int height = getWindowHeight();
        if (!this.centered) {
            this.scrollX = (double)((width + x) / 2);
            this.scrollY = (double)((height + y) / 2);
            this.centered = true;
        }
        renderTabs(guiGraphics, this);
        BlitFloat.blit(guiGraphics.pose(), Minecraft.getInstance(), texture,
                x, y, width, height, 0,
                0, 0, width, height, 256, 256,
                BlitFloat.NO_TINT);

        Player player = Minecraft.getInstance().player;
        PlayerPower power = PlayerPower.get(player);
        SpinSkillWidget root = new SpinSkillWidget((SpinUnlockableSkill) power.getCurTypeData(AddonPlayerPowers.SPIN).get().getAllSkills().get("charge_spin"), x, y);
        int i = Mth.floor(this.scrollX);
        int j = Mth.floor(this.scrollY);
        root.draw(guiGraphics, i, j);
        renderTabTooltip(guiGraphics, this, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (clickTab(mouseX, mouseY, button, this)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
