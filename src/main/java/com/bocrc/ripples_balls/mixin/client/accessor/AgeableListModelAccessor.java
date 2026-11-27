package com.bocrc.ripples_balls.mixin.client.accessor;

import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AgeableListModel.class)
public interface AgeableListModelAccessor {
    @Invoker("headParts")
    Iterable<ModelPart> ripples_balls$headParts();

    @Invoker("bodyParts")
    Iterable<ModelPart> ripples_balls$bodyParts();

    @Accessor("scaleHead")
    boolean ripples_balls$scaleHead();

    @Accessor("babyHeadScale")
    float ripples_balls$babyHeadScale();

    @Accessor("babyYHeadOffset")
    float ripples_balls$babyYHeadOffset();

    @Accessor("babyZHeadOffset")
    float ripples_balls$babyZHeadOffset();

    @Accessor("babyBodyScale")
    float ripples_balls$babyBodyScale();

    @Accessor("bodyYOffset")
    float ripples_balls$bodyYOffset();
}
