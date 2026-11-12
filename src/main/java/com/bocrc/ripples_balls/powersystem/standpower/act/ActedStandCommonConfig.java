package com.bocrc.ripples_balls.powersystem.standpower.act;

import com.github.standobyte.jojo.config.core.ConfigId;
import com.github.standobyte.jojo.config.core.ConfigOption;
import com.github.standobyte.jojo.config.core.ModConfig;
import com.github.standobyte.jojo.config.core.RegisterRotpConfigEvent;
import com.github.standobyte.jojo.config.internal.ObjectConfigHelper;
import com.github.standobyte.jojo.config.stand.GetAbilityConfigOptionFields;
import com.github.standobyte.jojo.config.stand.StandCommonConfig;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandStats.StatWithValue;
import com.github.standobyte.jojo.util.functions.JSONUtil;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.neoforged.api.distmarker.Dist;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class ActedStandCommonConfig extends StandCommonConfig {
    public final ActedStandType standType;
    public final Map<String, Map<String, ConfigOption<?>>> actStatConfigs;

    protected ActedStandCommonConfig(Dist environment, ActedStandType standType,
                                     Map<StatWithValue, ConfigOption<?>> statConfigs,
                                     Map<String, Map<String, ConfigOption<?>>> abilityAndActConfigs,
                                     Map<String, Map<String, ConfigOption<?>>> actStatConfigs) {
        super(environment, standType, statConfigs, abilityAndActConfigs);
        this.standType = standType;
        this.actStatConfigs = actStatConfigs;
        abilityConfigs.keySet().removeAll(actStatConfigs.keySet());
    }

    public static String actKey(int act) {
        return "stats_act" + (act + 1);
    }

    public static ActedStandCommonConfig makeConfig(Dist environment, ActedStandType standType) {
        Map<StatWithValue, ConfigOption<?>> statConfigs = new EnumMap<>(StatWithValue.class);
        for (StatWithValue stat : StatWithValue.values()) {
            statConfigs.put(stat, standType.getActStats(0).getField(stat));
        }

        Map<String, Map<String, ConfigOption<?>>> abilityAndActConfigs = new HashMap<>();
        for (var abilityEntry : standType.getMoveset().value.abilities.entrySet()) {
            Ability ability = abilityEntry.getValue();
            Map<String, ConfigOption<?>> abilityConfig = GetAbilityConfigOptionFields.get(ability);
            if (!abilityConfig.isEmpty()) {
                abilityAndActConfigs.put(abilityEntry.getKey(), abilityConfig);
            }
        }

        Map<String, Map<String, ConfigOption<?>>> actStatConfigs = new LinkedHashMap<>();
        for (int act = 1; act <= standType.getMaxAct(); act++) {
            StandStats stats = standType.getActStats(act);
            Map<String, ConfigOption<?>> actConfig = new LinkedHashMap<>();
            for (StatWithValue stat : StatWithValue.values()) {
                actConfig.put(stat.nameInJson, stats.getField(stat));
            }
            actStatConfigs.put(actKey(act), actConfig);
        }
        abilityAndActConfigs.putAll(actStatConfigs);

        return new ActedStandCommonConfig(environment, standType, statConfigs, abilityAndActConfigs, actStatConfigs);
    }

    public static void register(RegisterRotpConfigEvent event, ActedStandType standType) {
        ConfigId configId = new ConfigId(ConfigId.ConfigClass.STAND, standType.getId().toString());
        event.configs.put(configId, new ModConfig<>(event.environment, configId, null, makeConfig(event.environment, standType), null));
    }

    @Override
    protected void applyJson(JsonObject configJson, boolean doReset) {
        super.applyJson(configJson, doReset);
        for (var actEntry : actStatConfigs.entrySet()) {
            JsonObject actJson = JSONUtil.asObject(configJson.get(actEntry.getKey()));
            if (actJson == null) continue;
            for (var statEntry : actEntry.getValue().entrySet()) {
                JsonElement statJson = actJson.get(statEntry.getKey());
                if (statJson != null) {
                    statEntry.getValue().fromJson(statJson, statEntry.getKey());
                }
            }
        }
    }

    @Override
    protected void fillSavedState(Map<Path, JsonElement> state) {
        super.fillSavedState(state);
        for (var actEntry : actStatConfigs.entrySet()) {
            state.put(Path.of(actEntry.getKey()), ObjectConfigHelper.settingsToJson(actEntry.getValue()));
        }
    }

    @Override
    public void saveToFileSystem(Map<String, ConfigOption<?>> editedConfigOptions) {
        Map<String, ConfigOption<?>> notActOptions = new HashMap<>();
        for (var editedEntry : editedConfigOptions.entrySet()) {
            String actKey = editedEntry.getKey().split(ABILITY_CFG_SEPARATOR)[0];
            Map<String, ConfigOption<?>> actConfig = actStatConfigs.get(actKey);
            if (actConfig != null) {
                JsonElement actState = ObjectConfigHelper.settingsToJson(actConfig);
                Path actPath = Path.of(actKey);
                if (!actState.equals(lastSavedState.get(actPath))) {
                    saveFile(actPath, actState);
                }
            }
            else {
                notActOptions.put(editedEntry.getKey(), editedEntry.getValue());
            }
        }
        if (!notActOptions.isEmpty()) {
            super.saveToFileSystem(notActOptions);
        }
    }
}
