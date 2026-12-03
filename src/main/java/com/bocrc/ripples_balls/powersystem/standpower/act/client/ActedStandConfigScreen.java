package com.bocrc.ripples_balls.powersystem.standpower.act.client;

import com.bocrc.ripples_balls.client.ClientSetUp;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandCommonConfig;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.client.ui.screen_widgets.ScrolleableButtonList;
import com.github.standobyte.jojo.client.ui.screen_widgets.ScrolleableButtonList.EntryWithButtons;
import com.github.standobyte.jojo.client.ui.utils.Alignment;
import com.github.standobyte.jojo.client.ui.utils.tooltip.MultiLineScreenTooltip;
import com.github.standobyte.jojo.config.client.ClientModSettingsScreen;
import com.github.standobyte.jojo.config.client.ConfigGuiHelper;
import com.github.standobyte.jojo.config.client.NumericField;
import com.github.standobyte.jojo.config.client.stand.StandNameForScrolleableList;
import com.github.standobyte.jojo.config.client.stand.StandStatsHexagonForScrolleableList;
import com.github.standobyte.jojo.config.core.ModConfig;
import com.github.standobyte.jojo.config.core.ModConfigType;
import com.github.standobyte.jojo.config.core.types.ConfigDouble;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandStats.StatWithValue;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ActedStandConfigScreen {
    private static int _selectedAct = 0;

    public static void populateUI(ClientModSettingsScreen screen, String modId, ActedStandType standType, ModConfig<?, ?, ?> standConfig) {
        ConfigGuiHelper helper = new ConfigGuiHelper(screen, modId);
        helper.config = standConfig;
        ClientSetUp.addStandsList(screen, modId);
        if (!(standConfig.commonConfig instanceof ActedStandCommonConfig actedConfig)) return;

        int act = Math.min(_selectedAct, standType.getMaxAct());
        StandStats stats = standType.getActStats(act);
        Minecraft mc = Minecraft.getInstance();

        ScrolleableButtonList list = new ScrolleableButtonList(mc, 30, 33, screen.width - 80, screen.height - 66, 25);
        EntryWithButtons title = new EntryWithButtons();
        title.addRenderable(new ConfigGuiHelper.TextLine(
                Component.translatable("jojo_ripples.stand_config.stand_stats"),
                Alignment.CENTER, ConfigGuiHelper.TextLine.GRAY), list.getWidth() / 2 + 10, 0);
        StandNameForScrolleableList standName = StandNameForScrolleableList.fromDefaultSkin(standType, Alignment.LEFT);
        title.addRenderable(standName, Math.max(list.getWidth() / 2 - mc.font.width(standName.line) - 100, 2), 0);
        list.addEntry(title);
        list.addAlwaysRenderedObject(new StandStatsHexagonForScrolleableList(standType, stats),
                Math.min(-1 + list.getWidth() / 2, list.getWidth() - 154), 7);

        for (StatWithValue stat : StatWithValue.values()) {
            Component statName = stat.name;
            ConfigDouble statField = stats.getField(stat);
            NumericField statNumField = new NumericField(67, 20, statName);
            statNumField.tieToNumericConfigOption(standConfig, ModConfigType.COMMON, statField, statField.getFieldName(), statName);
            statNumField.addScrolling(ConfigGuiHelper.STAT_SCROLLING);

            MultiLineScreenTooltip tooltip = new MultiLineScreenTooltip(CommonComponents.EMPTY, stat.description);
            list.addEntry(new EntryWithButtons()
                    .add(statNumField, list.getWidth() / 2 - 73, 0)
                    .addRenderable(new ConfigGuiHelper.TextLine(statName, Alignment.RIGHT, ConfigGuiHelper.TextLine.WHITE) {
                        @Override
                        protected void renderTooltip(Screen curScreen) {
                            Component message = Component.translatable("options.generic_value", statName, statNumField.getValue());
                            tooltip.setTitle(message.copy().withStyle(ChatFormatting.BOLD));
                            curScreen.setTooltipForNextRenderPass(tooltip, DefaultTooltipPositioner.INSTANCE, true);
                        }
                    }, -78 + list.getWidth() / 2, 6));
        }

        if (standType.getMaxAct() > 0) {
            int actCount = standType.getMaxAct() + 1;
            int buttonWidth = 38;
            EntryWithButtons actButtons = new EntryWithButtons();
            int x = list.getWidth() / 2 - 6 - actCount * (buttonWidth + 2) + 2;
            for (int i = 0; i < actCount; i++) {
                int buttonAct = i;
                Button button = Button.builder(Component.literal("ACT " + (i + 1)), b -> {
                            _selectedAct = buttonAct;
                            screen.switchStand(null);
                            screen.switchStand(standType);
                        })
                        .size(buttonWidth, 20)
                        .build();
                button.active = i != act;
                actButtons.add(button, x + i * (buttonWidth + 2), 0);
            }
            list.addEntry(actButtons);
        }

        screen.addConfigWidget(list);
        helper.list = list;
        helper.addStandAbilityConfigSettings(actedConfig);
    }
}
