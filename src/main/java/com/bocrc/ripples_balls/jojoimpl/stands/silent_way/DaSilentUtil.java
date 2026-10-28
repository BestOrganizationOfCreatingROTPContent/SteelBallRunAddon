package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
@EventBusSubscriber
public class DaSilentUtil {

    public static void renderSprite(GuiGraphics guiGraphics,DaSoundsWae soundsWae, int x, int y){
        switch (soundsWae){
            case NONE -> {guiGraphics.renderFakeItem(new ItemStack(Items.BARRIER),x,y);}
            case BURN -> {guiGraphics.renderFakeItem(new ItemStack(Items.FLINT_AND_STEEL),x,y);}
            case CUTTING -> {guiGraphics.renderFakeItem(new ItemStack(Items.DIAMOND_SWORD),x,y);}
            case MACE -> {guiGraphics.renderFakeItem(new ItemStack(Items.MACE),x,y);}
            case FREEZE -> {guiGraphics.renderFakeItem(new ItemStack(Items.POWDER_SNOW_BUCKET),x,y);}
            case SHRIEKER -> {guiGraphics.renderFakeItem(new ItemStack(Items.SCULK_SHRIEKER),x,y);}
            case EXPLOSION -> {guiGraphics.renderFakeItem(new ItemStack(Items.TNT_MINECART),x,y);}
            case LIGHTNING -> {guiGraphics.renderFakeItem(new ItemStack(Items.LIGHTNING_ROD),x,y);}
            case GRIND_STONE -> {guiGraphics.renderFakeItem(new ItemStack(Items.GRINDSTONE),x,y);}
            case WIND_CHARGE -> {guiGraphics.renderFakeItem(new ItemStack(Items.WIND_CHARGE),x,y);}
            case ELDER_GUARDIAN -> {guiGraphics.renderFakeItem(new ItemStack(Items.ELDER_GUARDIAN_SPAWN_EGG),x,y);}
        }
    }

    @SubscribeEvent
    public static void onUserBlock(UseItemOnBlockEvent event){
        ItemStack stack = event.getItemStack();
        ItemTracker tracker = ItemTracking.getItemTracker(stack,event.getLevel(),false);
        if(tracker != null && !event.getLevel().isClientSide && stack.getItem() instanceof BlockItem blockItem){
            Player player = tracker.getTrackingPlayer((ServerLevel) event.getLevel());
            if(player != null){
                StandPower power = StandPower.get(player);
                if(power != null && event.getFace() != null){
                    power.userStandEffects.getEffectOfType(AddonStandEffects.SILENT_WAY.get()).ifPresent(soundCloudEffect -> {
                        if(soundCloudEffect.getTargetType() == SoundCloudEffect.TargetType.ITEM){
                            if(tracker.trackerId.equals(soundCloudEffect.getItemTracker())){
                                BlockPos truePos = getBlockPos(event);
                                if(!event.getLevel().getBlockState(truePos).is(blockItem.getBlock())){
                                    SoundCloudEffect newEffect = AddonStandEffects.SILENT_WAY.get().create(event.getLevel());
                                    newEffect.withBlock(truePos).withSound(soundCloudEffect.getSoundsWae());
                                    power.userStandEffects.addEffect(newEffect);
                                    soundCloudEffect.remove();
                                    return;
                                }
                            }
                        }
                    });
                }
            }
        }
    }

    public enum DaSoundsWae{
        NONE,
        BURN,
        CUTTING,
        ELDER_GUARDIAN,
        SHRIEKER,
        FREEZE,
        WIND_CHARGE,
        MACE,
        EXPLOSION,
        LIGHTNING,
        GRIND_STONE;
        public static final Codec<DaSoundsWae> CODEC =
                Codec.STRING.xmap(DaSoundsWae::valueOf, Enum::name);
    }

    @NotNull
    private static BlockPos getBlockPos(UseItemOnBlockEvent event) {
        BlockPos truePos = event.getPos();
        switch (event.getFace()){
            case UP -> {truePos = truePos.above();}
            case DOWN -> {truePos = truePos.below();}
            case SOUTH -> {truePos = truePos.south();}
            case NORTH -> {truePos =truePos.north();}
            case EAST -> {truePos = truePos.east();}
            case WEST -> {truePos = truePos.west();}
            default -> {}
        }
        return truePos;
    }
}