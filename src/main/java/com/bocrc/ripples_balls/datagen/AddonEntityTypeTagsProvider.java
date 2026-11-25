package com.bocrc.ripples_balls.datagen;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class AddonEntityTypeTagsProvider extends IntrinsicHolderTagsProvider<EntityType<?>> {
    public AddonEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider, ExistingFileHelper existingFileHelper) {
        this(output, provider, RipplesAddon.MOD_ID, existingFileHelper);
    }

    public AddonEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider, String modId, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, Registries.ENTITY_TYPE, provider, (type) -> type.builtInRegistryHolder().key(), modId, existingFileHelper);
    }

    public static final TagKey<EntityType<?>> CONTAINS_IRON = createEntityTypeTag("contains_iron");

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(CONTAINS_IRON)
                .addTag(Tags.EntityTypes.MINECARTS)
                .add(EntityType.IRON_GOLEM, EntityType.RAVAGER);
    }

    private static TagKey<EntityType<?>> createEntityTypeTag(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, RipplesAddon.resLoc(name));
    }
}
