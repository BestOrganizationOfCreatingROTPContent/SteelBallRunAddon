package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class DinoItemGlint extends RenderStateShard {
    private static final ResourceLocation ITEM_TEXTURE = RipplesAddon.resLoc("textures/misc/dino_glint_item.png");
    private static final ResourceLocation ENTITY_TEXTURE = RipplesAddon.resLoc("textures/misc/dino_glint_entity.png");

    private static final RenderType GLINT = create("dino_glint", RENDERTYPE_GLINT_SHADER, ITEM_TEXTURE, GLINT_TEXTURING, MAIN_TARGET);
    private static final RenderType GLINT_TRANSLUCENT = create("dino_glint_translucent", RENDERTYPE_GLINT_TRANSLUCENT_SHADER, ITEM_TEXTURE, GLINT_TEXTURING, ITEM_ENTITY_TARGET);
    private static final RenderType ENTITY_GLINT = create("dino_entity_glint", RENDERTYPE_ENTITY_GLINT_SHADER, ENTITY_TEXTURE, ENTITY_GLINT_TEXTURING, ITEM_ENTITY_TARGET);
    private static final RenderType ENTITY_GLINT_DIRECT = create("dino_entity_glint_direct", RENDERTYPE_ENTITY_GLINT_DIRECT_SHADER, ENTITY_TEXTURE, ENTITY_GLINT_TEXTURING, MAIN_TARGET);

    private DinoItemGlint(String name, Runnable setupState, Runnable clearState) {
        super(name, setupState, clearState);
    }

    private static RenderType create(String name, ShaderStateShard shader, ResourceLocation texture, TexturingStateShard texturing, OutputStateShard output) {
        return RenderType.create(RipplesAddon.MOD_ID + ":" + name, DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 1536,
                RenderType.CompositeState.builder()
                        .setShaderState(shader)
                        .setTextureState(new TextureStateShard(texture, true, false))
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .setDepthTestState(EQUAL_DEPTH_TEST)
                        .setTransparencyState(GLINT_TRANSPARENCY)
                        .setTexturingState(texturing)
                        .setOutputState(output)
                        .createCompositeState(false));
    }

    public static MultiBufferSource wrap(MultiBufferSource buffer) {
        return type -> {
            if (type == RenderType.glint()) return buffer.getBuffer(GLINT);
            if (type == RenderType.glintTranslucent()) return buffer.getBuffer(GLINT_TRANSLUCENT);
            if (type == RenderType.entityGlint()) return buffer.getBuffer(ENTITY_GLINT);
            if (type == RenderType.entityGlintDirect()) return buffer.getBuffer(ENTITY_GLINT_DIRECT);
            return buffer.getBuffer(type);
        };
    }

    @SubscribeEvent
    public static void registerBuffers(RegisterRenderBuffersEvent event) {
        event.registerRenderBuffer(GLINT);
        event.registerRenderBuffer(GLINT_TRANSLUCENT);
        event.registerRenderBuffer(ENTITY_GLINT);
        event.registerRenderBuffer(ENTITY_GLINT_DIRECT);
    }

    @SubscribeEvent
    public static void addTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().has(AddonItemComponents.DINO_ITEM.get())) {
            event.getToolTip().add(Component.translatable("item.ripples_balls.dino_item.tooltip").withStyle(ChatFormatting.GREEN));
        }
    }
}
