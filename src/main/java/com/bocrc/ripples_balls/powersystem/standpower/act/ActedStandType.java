package com.bocrc.ripples_balls.powersystem.standpower.act;

import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsScreen;
import com.github.standobyte.jojo.config.stand.StandTypeClass;
import com.github.standobyte.jojo.powersystem.MovesetBuilder;
import com.github.standobyte.jojo.powersystem.standpower.StandStats;
import com.github.standobyte.jojo.powersystem.standpower.entity.EntityStandType;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;

import static com.github.standobyte.jojo.client.standskin.StandSkinsScreen.renderStandModel;

public class ActedStandType extends EntityStandType {

    private StandStats[] actStats;

    public int getMaxAct(){
        return actStats.length-1;
    }

    public ActedStandType(StandStats[] baseStats, MovesetBuilder moveset, EntityType<? extends ActedStandEntity> standEntityType, ResourceLocation id) {
        super(baseStats[0], moveset, standEntityType, id);
        actStats = baseStats;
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

    @Override
    public StandSkinsScreen.SkinView makeSkinUIElement(StandSkin skin, StandSkinsScreen screen, int x, int y, int standY, int row, int column, boolean isBottomRow) {
        return new StandSkinsScreen.SkinView(this, skin, screen, x, y, standY, row, column, isBottomRow) {

            @Override
            public void renderStand(GuiGraphics gui, int mouseX, int mouseY, float ticks, boolean isHovered,
                                    float posX, float posY, float scale, float scaleZoom,
                                    float yRot, float xRot, float xOffsetRatio, float yOffsetRatio) {
                if (standType instanceof ActedStandType actedStandType) {
                    // (GuiGraphics gui, float posX, float posY,
                    //				float scale, float scaleZoom, float yRot, float xRot, float xOffsetRatio, float yOffsetRatio,
                    //				StandType standType, StandSkin standSkin,
                    //				boolean extractRenderState, float ticks, int color, MenuType screen)
                    renderStandModel(gui, posX, posY,
                            scale, scaleZoom, yRot, xRot, xOffsetRatio, yOffsetRatio,
                            actedStandType, skin,
                            false, ticks, 0xFFFFFFFF, StandEntityRenderer.MenuType.STAND_SKINS);
                }
            }
        };
    }
}
