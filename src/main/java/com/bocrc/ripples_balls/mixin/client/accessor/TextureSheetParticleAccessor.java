package com.bocrc.ripples_balls.mixin.client.accessor;

import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TextureSheetParticle.class)
public interface TextureSheetParticleAccessor {
    @Accessor("sprite")
    TextureAtlasSprite ripples_balls$sprite();

    @Accessor("sprite")
    void ripples_balls$setSprite(TextureAtlasSprite sprite);
}
