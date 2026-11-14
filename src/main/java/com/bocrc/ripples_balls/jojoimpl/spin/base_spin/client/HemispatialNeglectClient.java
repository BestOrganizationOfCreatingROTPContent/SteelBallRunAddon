package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonMobEffects;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.effects.HemispatialNeglectEffect;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class HemispatialNeglectClient {
    private static float _amount;
    private static float _amountO;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Player player = Minecraft.getInstance().player;
        _amountO = _amount;
        boolean lost = player != null && player.hasEffect(AddonMobEffects.HEMISPATIAL_NEGLECT);
        _amount = Mth.clamp(_amount + (lost ? 0.05F : -0.08F), 0, 1);
    }

    public static float getAmount(float partialTick) {
        return Mth.lerp(partialTick, _amountO, _amount);
    }

    @SubscribeEvent
    public static void driftLeft(MovementInputUpdateEvent event) {
        if (!event.getEntity().hasEffect(AddonMobEffects.HEMISPATIAL_NEGLECT)) return;
        Input input = event.getInput();
        if (input.forwardImpulse == 0 && input.leftImpulse == 0) return;
        input.leftImpulse = Mth.clamp(input.leftImpulse + 0.4F, -1, 1);
    }

    @SubscribeEvent
    public static void hideIcon(RegisterClientExtensionsEvent event) {
        event.registerMobEffect(new IClientMobEffectExtensions() {
            @Override
            public boolean isVisibleInInventory(MobEffectInstance instance) {
                return false;
            }

            @Override
            public boolean isVisibleInGui(MobEffectInstance instance) {
                return false;
            }
        }, AddonMobEffects.HEMISPATIAL_NEGLECT.get());
    }

    public static float soundVolume(SoundInstance sound, float volume) {
        if (_amount <= 0 || sound.isRelative() || sound.getAttenuation() == SoundInstance.Attenuation.NONE)
            return volume;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return volume;
        Vec3 toSound = new Vec3(sound.getX(), sound.getY(), sound.getZ()).subtract(mc.gameRenderer.getMainCamera().getPosition()).multiply(1, 0, 1);
        if (toSound.lengthSqr() < 2.25) return volume;
        float onTheLeft = (float) toSound.normalize().dot(HemispatialNeglectEffect.leftOf(mc.player));
        return volume * (1 - Mth.clamp((onTheLeft - 0.1F) / 0.35F, 0, 1) * _amount);
    }

    private static final ResourceLocation POST_EFFECT = RipplesAddon.resLoc("shaders/post/hemispatial_neglect.json");
    private static PostChain _chain;
    private static int _width, _height;
    private static boolean _failed;

    @SubscribeEvent
    public static void renderGuiEventPost(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float amount = getAmount(partialTick);
        if (amount <= 0 || mc.player == null || _failed) return;
        RenderTarget target = mc.getMainRenderTarget();
        if (target.width <= 0 || target.height <= 0) return;
        event.getGuiGraphics().flush();
        try {
            if (_chain == null) {
                _chain = new PostChain(mc.getTextureManager(), mc.getResourceManager(), target, POST_EFFECT);
                _width = _height = -1;
            }
            if (_width != target.width || _height != target.height) {
                _width = target.width;
                _height = target.height;
                _chain.resize(_width, _height);
            }
            float[] fog = RenderSystem.getShaderFogColor();
            _chain.setUniform("Time", (mc.player.tickCount + partialTick) / 20F);
            _chain.setUniform("Amount", amount);
            _chain.setUniform("FogR", fog[0]);
            _chain.setUniform("FogG", fog[1]);
            _chain.setUniform("FogB", fog[2]);
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            _chain.process(event.getPartialTick().getGameTimeDeltaTicks());
        } catch (Exception e) {
            RipplesAddon.getLogger().error("hemispatial neglect shader failed", e);
            _failed = true;
            if (_chain != null) {
                _chain.close();
                _chain = null;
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
