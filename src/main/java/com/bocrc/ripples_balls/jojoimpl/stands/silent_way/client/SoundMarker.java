package com.bocrc.ripples_balls.jojoimpl.stands.silent_way.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.SoundCloudEffect;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTrackDebugMarker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SoundMarker extends MarkerRenderer {

    public SoundMarker(Minecraft mc) {
        super("wae_inventory", mc);
        renderThroughBlocks = true;
        useStandSkinColor = true;
    }
    @Override
    protected boolean shouldRender() {
        LocalPlayer player = mc.player;
        StandPower power = StandPower.get(player);
        if(power != null && power.hasPower()){
            return power.userStandEffects.getEffectsOfType(AddonStandEffects.SILENT_WAY.get()).findAny().isPresent();
        }
        return false;
    }

    @Override
    protected void updatePositions(List<MarkerInstance> list, float partialTick) {
        ItemTracking allTrackers = ItemTracking.getItemTracking(mc.level);
        LocalPlayer player = mc.player;
        StandPower power = StandPower.get(player);
        if(power != null && power.hasPower()){
            List<SoundCloudEffect>  effects = power.userStandEffects.getEffectsOfType(AddonStandEffects.SILENT_WAY.get()).toList();
            for (SoundCloudEffect effect: effects){
                if(effect.getPos() != null){
                    list.add(new MarkerInstance(effect.getPos()));
                }
            }
            for (ItemTracker tracker : allTrackers.values()) {
                if ("silent_wae".equals(tracker.context)) {
                    Vec3 pos = null;
                    Entity entity = tracker.getAtEntity(mc.level);
                    if (entity != null) {
                        pos = entityMarkerPos(entity, partialTick);
                    }
                    if (pos == null) {
                        BlockPos blockPos = tracker.getAtBlockPos();
                        if (blockPos != null) {
                            pos = blockMarkerPos(blockPos);
                        }
                    }
                    if (pos != null) {
                        list.add(new ItemTrackDebugMarker.ItemMarkerInstance(pos, false, tracker.getItem()));
                    }
                }
            }
        }
    }
}