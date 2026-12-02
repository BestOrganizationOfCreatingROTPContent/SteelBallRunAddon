package com.bocrc.ripples_balls.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entityrenderer.CorpseRenderer;
import com.bocrc.ripples_balls.client.entityrenderer.KamikazeBeltLayer;
import com.bocrc.ripples_balls.client.entityrenderer.NailProjectileRenderer;
import com.bocrc.ripples_balls.client.entityrenderer.WormholeEntityRenderer;
import com.bocrc.ripples_balls.client.renderitem.SteelBallRenderer;
import com.bocrc.ripples_balls.client.ui.ActSelectionWheel;
import com.bocrc.ripples_balls.client.ui.screen_jojomenu.SBRMenuTabs;
import com.bocrc.ripples_balls.config.AddonConfig;
import com.bocrc.ripples_balls.config.stand_toggles.AddonStandToggles;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.AddonParticles;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.init.power.stands.StandInitScaryMonsters;
import com.bocrc.ripples_balls.init.power.stands.StandInitTwentyCenturyBoy;
import com.bocrc.ripples_balls.jojoimpl.body_parts.client.SeveredPartRenderer;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.client.CamelClothesLayer;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.client.HorseClothesLayer;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.client.PigClothesLayer;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client.entityrender.*;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client.BNRWKBombEntityRenderer;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client.BNRWKBombMarker;
import com.bocrc.ripples_balls.jojoimpl.stands.bnrwk.client.BNRWKBombParticle;
import com.bocrc.ripples_balls.jojoimpl.stands.catchtr.client.CTRLayer;
import com.bocrc.ripples_balls.jojoimpl.stands.catchtr.client.entityrenderer.RainKnifeRenderer;
import com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco.client.CSSelectedEntityMarker;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.DisguiseLayer;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.MeatDeformRender;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.MeatHarmRenderer;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client.renderer.MeatHealRender;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client.ScaryMonstersSkinView;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client.renderer.ScaryMonstersMinionRenderer;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.client.SoundMarker;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client.NailHudElement;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client.TuskBarrageArmsLayer;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.TotBEntityMagnetsMarker;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.TotBMagnetBingingMarker;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.TotBMagnifyParticlesMarker;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client.particles.IronSandParticle;
import com.bocrc.ripples_balls.jojoimpl.stands.twentycenturyboy.client.TwentyCenturyBoyStandSkinView;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer.WiredHookRenderer;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer.WiredMouthLayer;
import com.bocrc.ripples_balls.jojoimpl.stands.wired.client.renderer.WiredPotHookRenderer;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.bocrc.ripples_balls.powersystem.standpower.act.client.ActedCosmeticStandStats;
import com.bocrc.ripples_balls.powersystem.standpower.act.client.ActedStandConfigScreen;
import com.bocrc.ripples_balls.powersystem.standpower.act.client.ActedStandRenderer;
import com.bocrc.ripples_balls.powersystem.standpower.act.client.ActedStandSkinView;
import com.github.standobyte.jojo.adventure.npc.client.CharacterMobRenderer;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.entityrender.entities.BulletRenderer;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityRenderer;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.input.VanillaKeyMappingExtended;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.client.standskin.StandSkinsScreen;
import com.github.standobyte.jojo.client.ui.StandStatsRenderer;
import com.github.standobyte.jojo.client.ui.hud_power.PowerHud;
import com.github.standobyte.jojo.client.ui.marker.MarkerRenderer;
import com.github.standobyte.jojo.client.ui.screen_widgets.ScrolleableButtonList;
import com.github.standobyte.jojo.client.ui.utils.OnButtonClick;
import com.github.standobyte.jojo.config.client.ClientModSettingsScreen;
import com.github.standobyte.jojo.config.client.ConfigGuiHelper;
import com.github.standobyte.jojo.config.client.RegisterRotpConfigScreenTabEvent;
import com.github.standobyte.jojo.config.core.ModConfig;
import com.github.standobyte.jojo.config.core.ModConfigType;
import com.github.standobyte.jojo.config.internal.ConfigEventHandler;
import com.github.standobyte.jojo.config.internal.ConfigNetworkFunctions;
import com.github.standobyte.jojo.config.stand.StandCommonConfig;
import com.github.standobyte.jojo.core.JojoRegistries;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.Mule;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

import static com.bocrc.ripples_balls.init.AddonItemsCreativeTab.isExperimental;
import static com.github.standobyte.jojo.client.ModEntityTypeRenderers.castToHumanoid;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class ClientSetUp {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onClientSetup(FMLClientSetupEvent event) {
        SBRMenuTabs.initDefaults();

        StandStatsRenderer.overrideCosmeticStats(AddonStands.TWENTY_CENTURY_BOY.getId(), new StandStatsRenderer.CosmeticStandStats() {
            @Override
            public String statRankLetter(StandStatsRenderer.HexagonStandStat stat, StandPower standData, double statConvertedValue) {
                if (stat.name().equals(StandStatsRenderer.HexagonStandStat.RANGE.name())) {
                    return "∅";
                }
                return super.statRankLetter(stat, standData, statConvertedValue);
            }
        });

        StandStatsRenderer.overrideCosmeticStats(AddonStands.TUSK.getId(), new ActedCosmeticStandStats());
        Minecraft mc = Minecraft.getInstance();
        registerMarkers(mc);

        StandSkinsScreen.skinViewTypes.put(StandInitTwentyCenturyBoy.SKIN_UI_TYPE, TwentyCenturyBoyStandSkinView::new);
		StandSkinsScreen.skinViewTypes.put(StandInitScaryMonsters.SKIN_VIEW_TYPE, ScaryMonstersSkinView::new);
        StandSkinsScreen.skinViewTypes.put(ActedStandType.SKIN_VIEW_TYPE, ActedStandSkinView::new);
        PowerHud.abilityHUDInstance.addElement(new NailHudElement("nail_hud", 89, 36, 98, 8));
    }

    @SubscribeEvent
    public static void registerConfigScreenTab(RegisterRotpConfigScreenTabEvent event) {
        event.register(RipplesAddon.MOD_ID, (screen, tab, standInStandTab) -> {
            switch (tab) {
                case CLIENT -> {
                    ConfigGuiHelper helper = new ConfigGuiHelper(screen, AddonConfig.ID);
                    helper.addModSettingsList(RipplesAddon.config);
                }
                case COMMON -> {
                    ConfigGuiHelper helper = new ConfigGuiHelper(screen, AddonConfig.ID);
                    helper.addModSettingsList(RipplesAddon.config);

                    ConfigGuiHelper.ConfigButton spoilerButton = helper.addBooleanOptionButton(RipplesAddon.config.getCommon().enableSpoilerStands, ModConfigType.COMMON, null);
                    spoilerButton.optionName = ConfigGuiHelper.prependIcon(spoilerButton.optionName, RipplesAddon.resLoc("textures/gui/sprites/settings/enable_spoiler_stands.png"));
                    Component spoilerMessage = spoilerButton.getValueMessage.apply(spoilerButton.optionName, spoilerButton.configOption.get());
                    spoilerButton.setMessage(spoilerMessage);
                    spoilerButton.tooltip.setTitle(spoilerMessage.copy().withStyle(ChatFormatting.BOLD));
                    spoilerButton.tooltip.body.add(Component.translatable("ripples_balls.config.enableSpoilerStands.tooltip2")
                            .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
                }
                case STANDS -> {
                    if (standInStandTab instanceof ActedStandType actedStand) {
                        ActedStandConfigScreen.populateUI(screen, AddonConfig.ID, actedStand, ConfigGuiHelper.getStandConfig(standInStandTab));
                    } else {
                        ConfigGuiHelper helper = new ConfigGuiHelper(screen, AddonConfig.ID);
                        ModConfig<?, ?, ?> standConfig = ConfigGuiHelper.getStandConfig(standInStandTab);
                        helper.config = standConfig;
                        addStandsList(screen, AddonConfig.ID);
                        if (standInStandTab != null && standConfig != null && standConfig.commonConfig instanceof StandCommonConfig commonConfig) {
                            helper.addStandSettingsList(standInStandTab);
                            helper.addStandAbilityConfigSettings(commonConfig);
                            if (standInStandTab == AddonStands.WIRED.get()) {
                                helper.addCategoryTitle(Component.translatable("jojo_ripples.config_category.client"));
                                ConfigGuiHelper.ConfigButton wiredMouthButton = helper.addBooleanOptionButton(RipplesAddon.config.getPlayerBroadcast(null).wiredMouth, ModConfigType.CLIENT_BROADCAST, null);
                                wiredMouthButton.optionName = ConfigGuiHelper.prependIcon(wiredMouthButton.optionName, RipplesAddon.resLoc("textures/gui/sprites/settings/wired_mouth.png"));
                                Component wiredMouthMessage = wiredMouthButton.getValueMessage.apply(wiredMouthButton.optionName, wiredMouthButton.configOption.get());
                                wiredMouthButton.setMessage(wiredMouthMessage);
                                wiredMouthButton.tooltip.setTitle(wiredMouthMessage.copy().withStyle(ChatFormatting.BOLD));
                                wiredMouthButton.tooltip.body.add(Component.translatable("ripples_balls.config.client.wiredMouth.tooltip2").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));

                                OnButtonClick toggle = wiredMouthButton.onPress2;
                                wiredMouthButton.onPress2 = (button, mouseButton) -> {
                                    toggle.onPress(button, mouseButton);
                                    RipplesAddon.config.saveClient();
                                    if (ConfigNetworkFunctions.clientIsConnectedToAServer()) {
                                        RipplesAddon.config.sendClientBroadcast(true);
                                    }
                                };
                            }
                        }
                    }
                }
            }
        });
        event.registerIcon(RipplesAddon.MOD_ID, RipplesAddon.resLoc("textures/gui/addon_icon.png"));
    }

    public static void addStandsList(ClientModSettingsScreen screen, String modId) {
        Minecraft mc = Minecraft.getInstance();
        ScrolleableButtonList standsList = new ScrolleableButtonList(mc, screen.width - 50, 33, 50, screen.height - 66, 18);
        for (ResourceLocation standId : ConfigEventHandler.ALL_CONFIGS.getAllConfigsFromMod(modId).standConfigs.keySet()) {
            StandType standType = JojoRegistries.DEFAULT_STANDS_REG.get(standId);
            if (standType == null || FMLLoader.isProduction() && isExperimental(standType)) continue;
            StandSkin standSkin = StandSkinsLoader.getInstance().getDefaultSkin(standId);
            standsList.addEntry(new ScrolleableButtonList.EntryWithButtons().add(new ClientModSettingsScreen.StandSelectionButton(screen, standType, standSkin), 20, 0));
        }
        screen.addConfigWidget(standsList);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void afterKeybindsRegister(RegisterKeyMappingsEvent event) {
        VanillaKeyMappingExtended summonStandKey = InputHandler.getInstance().vanillaKeybinds.summonStand;
        summonStandKey.setUseClickHoldSystem(ambiguity -> {
            StandPower stand = ClientPowerCache.getPower(PowerClass.STAND);
            if (stand != null && stand.getPowerType() instanceof ActedStandType) {
                ambiguity.onHold = timeTook -> ActSelectionWheel.openWheel();
            }
        });
    }

    @SubscribeEvent
    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(AddonParticles.BNRWK_BOMB.get(), BNRWKBombParticle.Factory::new);
        event.registerSpriteSet(AddonParticles.IRON_SAND.get(), IronSandParticle.Factory::new);
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        Minecraft mc = Minecraft.getInstance();

        event.registerEntityRenderer(AddonEntityTypes.ACTED_STAND.get(), ActedStandRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.BNRWK_BOMB.get(), BNRWKBombEntityRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.STEEL_BALL.get(), SteelBallProjectileRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.WRECKING_BALL_SATELLITE.get(), ctx -> new ThrownItemRenderer<>(ctx, 0.5F, false));
        event.registerEntityRenderer(AddonEntityTypes.STEEL_BALL_ON_GROUND.get(), ctx -> new SteelBallShardShooterRenderer(ctx, new SteelBallRenderer(mc)));
        event.registerEntityRenderer(AddonEntityTypes.CORPSE.get(), CorpseRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.MEAT_HARM.get(), MeatHarmRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.MEAT_HEAL.get(), MeatHealRender::new);
        event.registerEntityRenderer(AddonEntityTypes.MEAT_DEFORM.get(), MeatDeformRender::new);
        event.registerEntityRenderer(AddonEntityTypes.BLOCK_BALL.get(), ctx -> new BlockBallProjectileRenderer(ctx).initResourceModel(RipplesAddon.resLoc("block_ball"), SimpleEntityModel::new, true));
        event.registerEntityRenderer(AddonEntityTypes.NAIL.get(), ctx -> new NailProjectileRenderer(ctx)
                .initResourceModel(RipplesAddon.resLoc("nail"), SimpleEntityModel::new, true)
                .initTexture(RipplesAddon.resLoc("textures/entity/nail.png"), true));
        event.registerEntityRenderer(AddonEntityTypes.SAND_PROJECTILE.get(), (EntityRendererProvider) BulletRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.WORMHOLE.get(), ctx -> new WormholeEntityRenderer<>(ctx)
                .initResourceModel(RipplesAddon.resLoc("wormhole"), SimpleEntityModel::new, true)
                .initTexture(RipplesAddon.resLoc("textures/entity/wormhole.png"), true)
                .setDefaultSkinId(AddonStands.TUSK.getId()));
        // todo separate model for the void
        event.registerEntityRenderer(AddonEntityTypes.VOID.get(), ctx -> new WormholeEntityRenderer<>(ctx)
                .initResourceModel(RipplesAddon.resLoc("wormhole"), SimpleEntityModel::new, true)
                .initTexture(RipplesAddon.resLoc("textures/entity/wormhole.png"), true)
                .setDefaultSkinId(AddonStands.TUSK.getId()));
        event.registerEntityRenderer(AddonEntityTypes.EXPLOSIVE.get(), ctx -> new ThrownItemRenderer<>(ctx, 1f, false));
        event.registerEntityRenderer(AddonEntityTypes.CHOCO_SPIKE_NEEDLE.get(), ctx -> new SimpleEntityRenderer<>(ctx)
                .initResourceModel(RipplesAddon.resLoc("choco_spike_needle"), SimpleEntityModel::new, false)
                .initTexture(RipplesAddon.resLoc("textures/entity/choco_spike_needle.png"), false));
        event.registerEntityRenderer(AddonEntityTypes.RAIN_KNIFE.get(), RainKnifeRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.WIRED_HOOK.get(), WiredHookRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.WIRED_POT_HOOK.get(), WiredPotHookRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.SEVERED_PART.get(), SeveredPartRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.SCARY_MONSTERS_WALKABLE_MINION.get(), ctx -> new ScaryMonstersMinionRenderer<>(ctx, "walkable", 0.3F));
        event.registerEntityRenderer(AddonEntityTypes.SCARY_MONSTERS_FLYABLE_MINION.get(), ctx -> new ScaryMonstersMinionRenderer<>(ctx, "flyable", 0.3F));
        event.registerEntityRenderer(AddonEntityTypes.SCARY_MONSTERS_SWIMMABLE_MINION.get(), ctx -> new ScaryMonstersMinionRenderer<>(ctx, "swimmable", 0.35F));
        event.registerEntityRenderer(AddonEntityTypes.SCARY_MONSTERS_HITBOX_PART.get(), NoopRenderer::new);
        AddonEntityTypes.STRUCTURES.forEach(type -> event.registerEntityRenderer(type.get(), NoopRenderer::new));
        event.registerEntityRenderer(AddonEntityTypes.SPIN_MASTER.get(), CharacterMobRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.EXECUTIONER_STUDENT.get(), CharacterMobRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.EXECUTIONER_MASTER.get(), CharacterMobRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.ROYAL_GUARD_STUDENT.get(), CharacterMobRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.ROYAL_GUARD_MASTER.get(), CharacterMobRenderer::new);
        event.registerEntityRenderer(AddonEntityTypes.ILLUSION.get(), IllusionRenderer::new);
    }

    public static void registerMarkers(Minecraft mc) {
        MarkerRenderer.registerMarkerRenderer(new BNRWKBombMarker(mc));
        MarkerRenderer.registerMarkerRenderer(new TotBMagnifyParticlesMarker(mc));
        MarkerRenderer.registerMarkerRenderer(new TotBEntityMagnetsMarker(mc));
        MarkerRenderer.registerMarkerRenderer(new TotBMagnetBingingMarker(mc));
        MarkerRenderer.registerMarkerRenderer(new CSSelectedEntityMarker(mc));
        MarkerRenderer.registerMarkerRenderer(new SoundMarker(mc));
    }

    @SubscribeEvent
    public static void registerKeyBindings(RegisterKeyMappingsEvent event) {
        AddonStandToggles.makeKeyBindings();
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        var renderers = Minecraft.getInstance().getEntityRenderDispatcher();
        var context = event.getContext();

        for (var renderer : renderers.renderers.values()) {
            castToHumanoid(renderer).ifPresent(r -> addHumanoidLayers(r, context));
        }
        for (var playerRenderer : renderers.getSkinMap().values()) {
            castToHumanoid(playerRenderer).ifPresent(r -> addHumanoidLayers(r, context));
        }
        if (event.getRenderer(EntityType.HORSE) instanceof HorseRenderer horseRenderer) {
            horseRenderer.addLayer(new HorseClothesLayer<>(horseRenderer));
        }
        ChestedHorseRenderer<Mule> muleRenderer = event.getRenderer(EntityType.MULE);
        muleRenderer.addLayer(new HorseClothesLayer<>(muleRenderer));
        CamelRenderer camelRenderer = event.getRenderer(EntityType.CAMEL);
        camelRenderer.addLayer(new CamelClothesLayer(camelRenderer));
        PigRenderer pigRenderer = event.getRenderer(EntityType.PIG);
        pigRenderer.addLayer(new PigClothesLayer(pigRenderer));
    }

    private static <T extends LivingEntity, M extends HumanoidModel<T>> void addHumanoidLayers(LivingEntityRenderer<T, M> renderer, EntityRendererProvider.Context context) {
        renderer.addLayer(new DisguiseLayer<>(renderer));
        renderer.addLayer(new GyroHolsterBallsLayer<>(renderer));
        renderer.addLayer(new TightenSkinGlintLayer<>(renderer));
        renderer.addLayer(new KamikazeBeltLayer<>(renderer,
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR))));
        renderer.addLayer(new CTRLayer<>(renderer));
        renderer.addLayer(new WiredMouthLayer<>(renderer));
        renderer.addLayer(new TuskBarrageArmsLayer<>(renderer,
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR))));
    }
}
