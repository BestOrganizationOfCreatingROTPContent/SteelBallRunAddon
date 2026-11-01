package com.bocrc.ripples_balls.jojoimpl.stands.silent_way.client;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.DaSilentUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.SoundCloudEffect;
import com.github.standobyte.jojo.client.sound.util.SoundUtil;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTrackDebugMarker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class SoundMarker extends MarkerRenderer {

    public SoundMarker(Minecraft mc) {
        super((String) null, mc);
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
                    list.add(new SoundMarkerInstance(effect.getPos(),effect.getSoundsWae()));
                }
            }
        }
    }

    @Override
    protected void renderIcon(PoseStack poseStack, MarkerInstance marker, float partialTick, StandSkin standSkin) {
        SoundMarkerInstance markerInstance = (SoundMarkerInstance) marker;
        if(markerInstance.soundsWae != null){
            renderItem(poseStack,new ItemStack(DaSilentUtil.getSpriteItem(markerInstance.soundsWae)),partialTick);
            
        }
    }

    public static class SoundMarkerInstance extends MarkerInstance {
        final DaSilentUtil.DaSoundsWae soundsWae;
        public SoundMarkerInstance(Vec3 pos, DaSilentUtil.DaSoundsWae soundsWae) {
            super(pos);
            this.soundsWae = soundsWae;
        }
    }
}