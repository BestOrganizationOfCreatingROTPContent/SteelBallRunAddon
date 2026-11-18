package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AirLensCustomEffect;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.IllusionEntity;
import com.github.standobyte.jojo.client.ClientProxy;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;

import static com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AirLensCustomEffect.getActualAirLensEffect;
import static com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AirLensCustomEffect.hasAirLensEffect;
import static com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.AttackRedirectCustomEffect.getActualAttackRedirectEffect;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class SpinClientEvents {
    private static boolean _inLevel;

    @SubscribeEvent
    public static void trackLevelRender(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            _inLevel = true;
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            _inLevel = false;
        }
    }

    @SubscribeEvent
    public static void applyIllusionOffset(RenderLivingEvent.Pre event) {
        if (!_inLevel) return;
        Player watcher = ClientProxy.getClientPlayer();
        if (hasAirLensEffect(watcher)) {
            LivingEntity entity = event.getEntity();
            IllusionEntity illusion = IllusionEntity.getOpticalIllusion(ClientProxy.getClientWorld(), entity);
            if (illusion != null) {
                Vec3 offset = entity.getData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_OFFSET);
                event.getPoseStack().translate(offset.x(), offset.y(), offset.z());
            }
        }
    }

    private static final ResourceLocation EFFECT = ResourceLocation.fromNamespaceAndPath(
            RipplesAddon.MOD_ID, "shaders/post/lens.json");
    private static PostChain chain;
    private static int width, height;

    @SubscribeEvent
    public static void render(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (!hasAirLensEffect(mc.player)) return;
        RenderTarget target = mc.getMainRenderTarget();
        if (target.width <= 0 || target.height <= 0) return;
        event.getGuiGraphics().flush();
        try {
            if (chain == null) {
                chain = new PostChain(mc.getTextureManager(), mc.getResourceManager(), target, EFFECT);
                width = height = -1;
            }
            if (width != target.width || height != target.height) {
                width = target.width;
                height = target.height;
                chain.resize(width, height);
            }
            AirLensCustomEffect lensCustomEffect = getActualAirLensEffect(mc.player, false);
            float multiplier = 1;
            if (lensCustomEffect.center != null) {
                 multiplier = (Math.abs((float) mc.player.position().distanceTo(lensCustomEffect.center))) / 8f;
            }

            chain.setUniform("Magnification", 4.0f);
            chain.setUniform("Radius", 1f);
            chain.setUniform("Curvature", 4.0f * multiplier);
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            chain.process(event.getPartialTick().getGameTimeDeltaTicks());
        } catch (Exception exception) {
            if (chain != null) {
                chain.close();
                chain = null;
            }
        } finally {
            target.bindWrite(true);
            RenderSystem.enableDepthTest();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1, 1, 1, 1);
        }
    }



}
