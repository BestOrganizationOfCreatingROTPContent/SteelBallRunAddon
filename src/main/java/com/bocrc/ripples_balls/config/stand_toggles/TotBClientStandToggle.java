package com.bocrc.ripples_balls.config.stand_toggles;

import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.client.ui.utils.GuiIcon;
import com.github.standobyte.jojo.config.BoolOrPlayerPref;
import com.github.standobyte.jojo.config.ModConfigInterface;
import com.github.standobyte.jojo.config.core.ConfigOption;
import com.github.standobyte.jojo.config.core.ModConfigType;
import com.github.standobyte.jojo.config.stand_toggles.ClientStandToggle;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class TotBClientStandToggle extends ClientStandToggle {
    public TotBClientStandToggle(ModConfigInterface modConfigInterface, ConfigOption<Boolean> setting, @Nullable ConfigOption<BoolOrPlayerPref> overrulingCommonSetting, ModConfigType configToSave, ConfigOption<Boolean> hudVisibilitySetting, Supplier<KeyMapping> keybind, GuiIcon icon, @Nullable GuiIcon offIcon, Component text) {
        super(modConfigInterface, setting, overrulingCommonSetting, configToSave, hudVisibilitySetting, keybind, icon, offIcon, text);
    }

    @Override
    public boolean isAvailable(StandPower standPower) {
        return super.isAvailable(standPower) &&
                standPower.getPowerType() == AddonStands.TOMB_OF_THE_BOOM.get() &&
                standPower.getCurTypeData().isSkillUnlocked("projectile_magnets");
    }
}
