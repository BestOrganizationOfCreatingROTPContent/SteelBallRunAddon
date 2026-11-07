package com.bocrc.ripples_balls.jojoimpl.stands.mandom.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public final class MandomClientHandler {
    private static long effectStartMillis = 0L;

    private MandomClientHandler() {
    }

    public static void triggerRewindEffect() {
        effectStartMillis = Util.getMillis();
        MandomParticleRewind.start();
    }

    public static void onRevived(LivingEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (entity == mc.player && mc.screen instanceof DeathScreen) {
            mc.setScreen(null);
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        long durationMs = 1550L;
        long elapsed = Util.getMillis() - effectStartMillis;
        if (effectStartMillis <= 0L || elapsed >= durationMs) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        float t = clamp01(elapsed / (float) durationMs);
        float env = envelope(t);
        if (env <= 0.003F) {
            return;
        }

        float sweepTurns = 1.25F;
        float sweep = (float) (-t * sweepTurns * Math.PI * 2.0);
        renderRewind(event.getGuiGraphics(), resolveColor(mc), env, sweep);
    }

    private static void renderRewind(GuiGraphics gui, int color, float env, float sweep) {
        int segments = 150;
        float innerFactor = 0.56F;
        double tau = Math.PI * 2.0;

        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;

        float cx = gui.guiWidth() / 2.0F;
        float cy = gui.guiHeight() / 2.0F;
        float outerRadius = (float) Math.sqrt(cx * cx + cy * cy) * 1.06F;
        float innerRadius = outerRadius * innerFactor;

        Matrix4f matrix = gui.pose().last().pose();
        VertexConsumer buffer = gui.bufferSource().getBuffer(RenderType.gui());

        for (int i = 0; i < segments; i++) {
            float a0 = (float) (tau * i / segments);
            float a1 = (float) (tau * (i + 1) / segments);
            float c0 = (float) Math.cos(a0);
            float s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1);
            float s1 = (float) Math.sin(a1);

            float h0 = comet(a0, sweep);
            float h1 = comet(a1, sweep);

            addVertex(buffer, matrix, cx + c0 * innerRadius, cy + s0 * innerRadius, r, g, b, innerAlpha(h0, env), h0);
            addVertex(buffer, matrix, cx + c1 * innerRadius, cy + s1 * innerRadius, r, g, b, innerAlpha(h1, env), h1);
            addVertex(buffer, matrix, cx + c1 * outerRadius, cy + s1 * outerRadius, r, g, b, outerAlpha(h1, env), h1);
            addVertex(buffer, matrix, cx + c0 * outerRadius, cy + s0 * outerRadius, r, g, b, outerAlpha(h0, env), h0);
        }

        gui.flush();
    }

    private static void addVertex(VertexConsumer buffer, Matrix4f matrix, float x, float y,
                                  int r, int g, int b, float alpha, float highlight) {
        float white = Math.min(1.0F, highlight) * 0.7F;
        int vr = (int) (r + (255 - r) * white);
        int vg = (int) (g + (255 - g) * white);
        int vb = (int) (b + (255 - b) * white);
        int va = (int) (clamp01(alpha) * 255.0F);
        buffer.addVertex(matrix, x, y, 0.0F).setColor(vr, vg, vb, va);
    }

    private static float innerAlpha(float highlight, float env) {
        float maxAlpha = 1.0F;
        return clamp01(highlight * 0.35F) * maxAlpha * env;
    }

    private static float outerAlpha(float highlight, float env) {
        float maxAlpha = 1.0F;
        float edgeAlpha = 0.8F;
        return clamp01(edgeAlpha + highlight * 0.6F) * maxAlpha * env;
    }

    private static float comet(float angle, float sweep) {
        int comets = 1;
        double tau = Math.PI * 2.0;
        float highlight = 0.0F;
        for (int j = 0; j < comets; j++) {
            float head = cometHead(angle, sweep + (float) (tau * j / comets));
            highlight = Math.max(highlight, j == 0 ? head : head * 0.7F);
        }
        return highlight;
    }

    private static float cometHead(float angle, float sweep) {
        float tail = 3.8F;
        double tau = Math.PI * 2.0;
        double d = angle - sweep;
        d -= tau * Math.floor(d / tau);
        float x = (float) (d / tail);
        return x < 1.0F ? (1.0F - x) * (1.0F - x) : 0.0F;
    }

    private static float envelope(float t) {
        float attack = 0.18F;
        if (t < attack) {
            return smoothstep(0.0F, attack, t);
        }
        return 1.0F - smoothstep(attack, 1.0F, t);
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float v = clamp01((x - edge0) / (edge1 - edge0));
        return v * v * (3.0F - 2.0F * v);
    }

    private static float clamp01(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static int resolveColor(Minecraft mc) {
        int fallbackColor = 0xFF6496;
        StandPower power = StandPower.get(mc.player);
        if (power != null && power.hasPower() && power.getPowerType() == AddonStands.MANDOM.get()) {
            StandSkin skin = StandSkinsLoader.getInstance().getSkin(power);
            if (skin != null) {
                return skin.getColor();
            }
        }

        StandSkin defaultSkin = StandSkinsLoader.getInstance().getDefaultSkin(AddonStands.MANDOM.get().getId());
        return defaultSkin != null ? defaultSkin.getColor() : fallbackColor;
    }
}
