package com.bocrc.ripples_balls.datagen;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public class AddonStandTypeTagsProvider extends IntrinsicHolderTagsProvider<StandType> {
    public AddonStandTypeTagsProvider(PackOutput output, ResourceKey<? extends Registry<StandType>> registryKey, CompletableFuture<HolderLookup.Provider> lookupProvider, Function<StandType, ResourceKey<StandType>> keyExtractor, String modId, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, registryKey, lookupProvider, keyExtractor, modId, existingFileHelper);
    }

    public AddonStandTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider, String modId, @Nullable ExistingFileHelper existingFileHelper) {
        this(output, JojoRegistries.DEFAULT_STANDS_REG_KEY, provider, (type) -> JojoRegistries.DEFAULT_STANDS_REG.getResourceKey(type).orElse(null), modId, existingFileHelper);
    }

    public AddonStandTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider, @Nullable ExistingFileHelper existingFileHelper) {
        this(output, JojoRegistries.DEFAULT_STANDS_REG_KEY, provider, (type) -> JojoRegistries.DEFAULT_STANDS_REG.getResourceKey(type).orElse(null), RipplesAddon.MOD_ID, existingFileHelper);
    }

    public static final TagKey<StandType> SPOILER_STANDS = createStandTag("spoiler_stands");

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(SPOILER_STANDS)
                .add(/*AddonStands.CREAM_STARTER.getKey(),*/ AddonStands.MANDOM.getKey(), AddonStands.CTR.getKey(), AddonStands.SILENT_WAE.getKey(),
                    AddonStands.SUGAR_MOUNTAIN.getKey(), AddonStands.TATTOO_YOU.getKey(), AddonStands.TUBULAR_BELLS.getKey(),
                    AddonStands.TWENTY_CENTURY_BOY.getKey(), AddonStands.CIVIL_WAR.getKey(), AddonStands.D4C.getKey(),
                    AddonStands.CHOCOLATE_DISCO.getKey(), AddonStands.TICKET_TO_RIDE.getKey(), AddonStands.BALL_BREAKER.getKey());
    }

    private static TagKey<StandType> createStandTag(String name) {
        return TagKey.create(JojoRegistries.DEFAULT_STANDS_REG_KEY, RipplesAddon.resLoc(name));
    }
}
