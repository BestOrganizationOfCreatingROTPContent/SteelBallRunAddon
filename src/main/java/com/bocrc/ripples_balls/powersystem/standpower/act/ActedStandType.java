package com.bocrc.ripples_balls.powersystem.standpower.act;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.powersystem.standpower.act.client.ActedStandSkinView;
import com.github.standobyte.jojo.config.stand.StandTypeClass;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.StandUnlockableSkill;
import com.github.standobyte.jojo.powersystem.standpower.entity.EntityStandType;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

public class ActedStandType extends EntityStandType {
    public static final String SKIN_VIEW_TYPE = RipplesAddon.MOD_ID + ":acted_stand";

    private StandStats[] actStats;

    public int getMaxAct(){
        if (!RipplesAddon.config.getCommon().enableSpoilerStands.getAsBoolean())
            return 0;
        return actStats.length-1;
    }

    public int getSkillAct(String skillName) {
        if (skillName.startsWith("act_")) {
            return Integer.parseInt(skillName.substring(4)) - 1;
        }
        StandUnlockableSkill skill = getUnlockableSkills().get(skillName);
        if (skill == null) return 0;
        int act = 0;
        for (String prerequisite : skill.prerequisiteSkills) {
            act = Math.max(act, getSkillAct(prerequisite));
        }
        return act;
    }

    public boolean isSpoilerSkill(String skillName) {
        return getSkillAct(skillName) > getMaxAct();
    }

    public ActedStandType(StandStats[] baseStats, MovesetBuilder moveset, EntityType<? extends ActedStandEntity> standEntityType, ResourceLocation id) {
        super(baseStats[0], moveset, standEntityType, id);
        actStats = baseStats;
        skinUIType = SKIN_VIEW_TYPE;
    }

    public StandStats getActStats(int act){
        return actStats[act];
    }

    public boolean canChangeAct(LivingEntity user) {
        return true;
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
