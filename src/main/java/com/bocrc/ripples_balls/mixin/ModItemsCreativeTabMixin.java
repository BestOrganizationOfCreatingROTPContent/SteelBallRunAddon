package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.AddonItems;
import com.github.standobyte.jojo.init.ModItemsCreativeTab;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

@Mixin(ModItemsCreativeTab.class)
public class ModItemsCreativeTabMixin {
    @Inject(method = "addStands", at = @At("RETURN"))
    private void removeAddonDiscs(Collection<ItemStack> tabItems, Collection<ItemStack> searchItems, HolderLookup.Provider holders, CallbackInfo ci) {
        tabItems.removeIf(AddonItems::isSBRAddonDisc);
        searchItems.removeIf(AddonItems::isSBRAddonDisc);
    }

    @Inject(method = "buildContents", at = @At(value = "INVOKE", target = "Lcom/github/standobyte/jojo/core/JojoMod;disableDevStuff()Z"))
    private void removeAddonClothes(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci) {
        CreativeModeTab tab = (CreativeModeTab) (Object) this;
        tab.getDisplayItems().removeIf(AddonItems::isHumanSBRClothes);
        tab.getDisplayItems().removeIf(AddonItems::isHorseClothes);
        tab.getSearchTabDisplayItems().removeIf(AddonItems::isHumanSBRClothes);
        tab.getSearchTabDisplayItems().removeIf(AddonItems::isHorseClothes);
    }
}
