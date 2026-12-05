package com.bocrc.ripples_balls.mixin.client;

import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.subsystems.StoryPart;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(value = StandSkin.class, remap = false)
@Deprecated(forRemoval = true, since = "new beta with fix")
public abstract class _Temporary_Fix_StandSkinStoryPartMixin {
    @Shadow
    @Final
    protected Optional<ResourceLocation> storyPart;

    @Inject(method = "getStoryPart", at = @At("HEAD"), cancellable = true, remap = false)
    private void ripples_balls$getStoryPartFix(HolderLookup.Provider registries, CallbackInfoReturnable<Holder<StoryPart>> cir) {
        if (storyPart.isEmpty()) return;
        cir.setReturnValue(registries.lookup(JojoRegistries.STORY_PARTS_REG_KEY)
                .flatMap(registry -> registry.get(ResourceKey.create(JojoRegistries.STORY_PARTS_REG_KEY, storyPart.get())))
                .filter(Holder.Reference::isBound)
                .orElse(null));
    }
}
