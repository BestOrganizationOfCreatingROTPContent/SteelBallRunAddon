package com.bocrc.ripples_balls.powersystem.standpower.act;

import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.datapack.StandTypeClass;
import com.github.standobyte.jojo.powersystem.standpower.entity.EntityStandType;
import com.github.standobyte.jojo.powersystem.standpower.type.StandTypePersistentData;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class ActedStandType extends EntityStandType {

    private StandStats[] actStats;

    public ActedStandType(StandStats baseStats, MovesetBuilder moveset, ResourceLocation id, int actCount) {
        super(baseStats, moveset, id);
        actStats = new StandStats[Math.max(1, actCount)];
        actStats[0] = baseStats;
    }

    @Override
    public @NotNull StandTypePersistentData newDataInstance() {
        return new StandActData();
    }

    @Override
    public JsonObject makeConfigTemplate() {
        JsonObject json = super.makeConfigTemplate();
        StandTypeClass.addClassToJson(json, this.getClass());
        for (int i = 1; i <= actStats.length; i++) {
            json.add("stats_act"+actStats.length, stats.makeConfigTemplate());
        }
        return json;
    }

    @Override
    public void applyConfig(JsonElement json) {
        super.applyConfig(json);
        JsonObject config = json.getAsJsonObject();
        for (int i = 0; i < actStats.length; i++){
            StandStats actStats = this.actStats[i];
            Optional.ofNullable(config.get("stats_act"+(i+1))).ifPresent(actStats::applyConfig);
        }

    }
}
