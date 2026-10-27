package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.mixin.client.accessor.CompositeRenderTypeAccessor;
import com.bocrc.ripples_balls.mixin.client.accessor.CompositeStateAccessor;
import com.bocrc.ripples_balls.mixin.client.accessor.EmptyTextureStateShardAccessor;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.io.IOException;
import java.util.Optional;
import java.util.function.Function;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class DinoUnseenRender {
    public static ShaderInstance unseenShader;
    private static TextureTarget sceneCopy;

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), RipplesAddon.resLoc("dino_unseen"), DefaultVertexFormat.NEW_ENTITY),
                shader -> unseenShader = shader);
    }

    private static void copyScene() {
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        if (sceneCopy == null) {
            sceneCopy = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
            sceneCopy.setFilterMode(GL11.GL_LINEAR);
        } else if (sceneCopy.width != main.width || sceneCopy.height != main.height) {
            sceneCopy.resize(main.width, main.height, Minecraft.ON_OSX);
        }

        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, sceneCopy.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        main.bindWrite(false);
        RenderSystem.setShaderTexture(3, sceneCopy.getColorTextureId());
    }

    private static final Function<ResourceLocation, RenderType> UNSEEN = Util.memoize(texture -> RenderType.create(
            RipplesAddon.MOD_ID + ":dino_unseen", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> unseenShader))
                    .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                    .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
                    .setCullState(RenderStateShard.NO_CULL)
                    .setLightmapState(RenderStateShard.LIGHTMAP)
                    .setOverlayState(RenderStateShard.OVERLAY)
                    .setTexturingState(new RenderStateShard.TexturingStateShard(RipplesAddon.MOD_ID + ":dino_scene_copy", DinoUnseenRender::copyScene, () -> {}))
                    .createCompositeState(false)));

    private static final ResourceLocation SHADOW_TEXTURE = ResourceLocation.withDefaultNamespace("textures/misc/shadow.png");

    private static RenderType toUnseen(RenderType type) {
        if (type.format() != DefaultVertexFormat.NEW_ENTITY || !(type instanceof CompositeRenderTypeAccessor composite)) return null;
        CompositeStateAccessor state = (CompositeStateAccessor) (Object) composite.ripples_balls$state();
        RenderStateShard.TransparencyStateShard transparency = state.ripples_balls$transparencyState();
        if (transparency == RenderStateShard.GLINT_TRANSPARENCY || transparency == RenderStateShard.ADDITIVE_TRANSPARENCY) return null;
        Optional<ResourceLocation> texture = ((EmptyTextureStateShardAccessor) state.ripples_balls$textureState()).ripples_balls$cutoutTexture();
        if (texture.isEmpty() || texture.get().equals(SHADOW_TEXTURE)) return null;
        return UNSEEN.apply(texture.get());
    }

    public static MultiBufferSource wrap(MultiBufferSource buffer, float unseen) {
        int unseenBits = Math.round(unseen * 255) << 4;
        return type -> {
            RenderType unseenType = toUnseen(type);
            return unseenType != null ? new UnseenVertexConsumer(buffer.getBuffer(unseenType), unseenBits) : NOTHING;
        };
    }

    private record UnseenVertexConsumer(VertexConsumer wrapped, int unseenBits) implements VertexConsumer {
        @Override public VertexConsumer addVertex(float x, float y, float z) { wrapped.addVertex(x, y, z); return this; }
        @Override public VertexConsumer setColor(int r, int g, int b, int a) { wrapped.setColor(r, g, b, a); return this; }
        @Override public VertexConsumer setUv(float u, float v) { wrapped.setUv(u, v); return this; }
        @Override public VertexConsumer setUv1(int u, int v) { wrapped.setUv1(u & 15 | unseenBits, v); return this; }
        @Override public VertexConsumer setUv2(int u, int v) { wrapped.setUv2(u, v); return this; }
        @Override public VertexConsumer setNormal(float x, float y, float z) { wrapped.setNormal(x, y, z); return this; }
    }

    private static final VertexConsumer NOTHING = new VertexConsumer() {
        @Override public VertexConsumer addVertex(float x, float y, float z) { return this; }
        @Override public VertexConsumer setColor(int r, int g, int b, int a) { return this; }
        @Override public VertexConsumer setUv(float u, float v) { return this; }
        @Override public VertexConsumer setUv1(int u, int v) { return this; }
        @Override public VertexConsumer setUv2(int u, int v) { return this; }
        @Override public VertexConsumer setNormal(float x, float y, float z) { return this; }
    };
}
