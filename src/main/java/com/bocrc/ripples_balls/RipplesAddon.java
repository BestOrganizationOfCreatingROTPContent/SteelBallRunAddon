package com.bocrc.ripples_balls;

import com.bocrc.ripples_balls.config.AddonConfig;
import com.bocrc.ripples_balls.config.stand_toggles.AddonStandToggles;
import com.bocrc.ripples_balls.init.*;
import com.bocrc.ripples_balls.init.power.*;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.BNRWKExplosion;
import com.github.standobyte.jojo.config.ModConfigInterface;
import com.github.standobyte.jojo.config.core.RegisterRotpConfigEvent;
import com.github.standobyte.jojo.init.ModCustomExplosions;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

import java.util.UUID;

@Mod(RipplesAddon.MOD_ID)
public class RipplesAddon {
    public static final String MOD_ID = "ripples_balls";
    public static final Logger LOGGER = LogUtils.getLogger();
    // todo replace all the default uuid with this
    public static final UUID DEFAULT_UUID = UUID.fromString("681a5650-b715-4b39-b1b5-86b399dbba69");

    public RipplesAddon(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.register(this);
        // Vanilla registries
        AddonParticles.PARTICLES.register(modEventBus);
        AddonContainers.CONTAINERS.register(modEventBus);
        AddonBlocks.BLOCKS.register(modEventBus);
        AddonBlockEntityTypes.BLOCK_ENTITY_TYPES.register(modEventBus);
        AddonItems.ATTRIBUTES.register(modEventBus);
        AddonItems.ITEMS.register(modEventBus);
        AddonItems.RECIPE_SERIALIZERS.register(modEventBus);
        AddonItems.CREATIVE_MODE_TABS.register(modEventBus);
        AddonEntityTypes.ENTITY_TYPES.register(modEventBus);
        AddonSoundEvents.SOUNDS.register(modEventBus);
        AddonMobEffects.EFFECTS.register(modEventBus);
        AddonStructureTypes.STRUCTURE_TYPES.register(modEventBus);
        // Data
        AddonDataAttachmentTypes.ATTACHMENT_TYPES.register(modEventBus);
        AddonItemComponents.DATA_COMPONENT_TYPES.register(modEventBus);
        // Powers
        AddonSpecies.load();
        AddonStandAbilities.load();
        AddonStandAbilities.STAND_EFFECTS.register(modEventBus);
        AddonPlayerPowers.PLAYER_POWERS.register(modEventBus);
        AddonPlayerPowers.ABILITY_TYPES.register(modEventBus);
        AddonStands.STANDS.register(modEventBus);
        AddonStandEffects.STAND_EFFECT_TYPES.register(modEventBus);
        AddonCustomEffects.CUSTOM_EFFECT_TYPES.register(modEventBus);
    }

    @SubscribeEvent
    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> ModCustomExplosions.REGISTER.put(BNRWKExplosion.EXPLOSION_TYPE, BNRWKExplosion::new));
    }

    public static ModConfigInterface<AddonConfig.Client, AddonConfig.ClientBroadcast, AddonConfig.Common> config;

    @SubscribeEvent
    private void registerConfig(RegisterRotpConfigEvent event) {
        switch (event.environment) {
            case CLIENT -> {
                config = event.registerConfig(AddonConfig.ID,
                        AddonConfig.Client::new,
                        AddonConfig.ClientBroadcast::new,
                        AddonConfig.Common::new);
                AddonStandToggles.makeToggles();
            }
            case DEDICATED_SERVER -> {
                config = event.registerConfig(AddonConfig.ID,
                        null,
                        AddonConfig.ClientBroadcast::new,
                        AddonConfig.Common::new);
            }
        }

        AddonStands.addStandConfigs(event);
    }

    @SubscribeEvent
    private void registerNetwork(RegisterPayloadHandlersEvent event) {
        PacketsAddonRegister.register(event);
    }

    public static ResourceLocation resLoc(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static Logger getLogger() {
        return LOGGER;
    }
}
