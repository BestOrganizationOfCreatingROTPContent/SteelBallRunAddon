package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.jojoimpl.horse_clothes.StoryCharacterJpName;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.StoryCharacter;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Function;

@Mixin(StoryCharacter.class)
public class StoryCharacterMixin implements StoryCharacterJpName {
    @Unique
    private String ripples_balls$nameJp = "";

    @Override
    public String ripples_balls$getNameJp() {
        return ripples_balls$nameJp;
    }

    @Override
    public void ripples_balls$setNameJp(String nameJp) {
        ripples_balls$nameJp = nameJp;
    }

    @Redirect(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;create(Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;", remap = false), remap = false)
    private static Codec<StoryCharacter> ripples_balls$addJpNameField(Function<RecordCodecBuilder.Instance<StoryCharacter>, ? extends App<RecordCodecBuilder.Mu<StoryCharacter>, StoryCharacter>> original) {
        MapCodec<StoryCharacter> originalCodec = RecordCodecBuilder.mapCodec(original);
        return RecordCodecBuilder.create(builder ->
                builder.group(originalCodec.forGetter(character -> character), Codec.STRING.optionalFieldOf("name_jp", "")
                        .forGetter(character -> ((StoryCharacterJpName) character).ripples_balls$getNameJp()))
                .apply(builder, (character, nameJp) -> {
                    ((StoryCharacterJpName) character).ripples_balls$setNameJp(nameJp);
                    return character;
                }));
    }

    @Inject(method = "merge", at = @At("RETURN"), remap = false)
    private void ripples_balls$keepJpNameOnMerge(StoryCharacter other, CallbackInfoReturnable<StoryCharacter> cir) {
        String nameJp = ripples_balls$nameJp.isEmpty() ? ((StoryCharacterJpName) other).ripples_balls$getNameJp() : ripples_balls$nameJp;
        ((StoryCharacterJpName) cir.getReturnValue()).ripples_balls$setNameJp(nameJp);
    }
}
