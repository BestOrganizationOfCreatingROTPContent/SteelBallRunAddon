package com.bocrc.ripples_balls.mixin.client.accessor;

import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderType.CompositeState.class)
public interface CompositeStateAccessor {
    @Accessor("textureState")
    RenderStateShard.EmptyTextureStateShard ripples_balls$textureState();

    @Accessor("transparencyState")
    RenderStateShard.TransparencyStateShard ripples_balls$transparencyState();
}
