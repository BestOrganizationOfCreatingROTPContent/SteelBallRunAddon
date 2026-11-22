package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.tracers.TrailRenderer;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities.ChaseEntityAbility;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.init.ModDataAttachmentTypes;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

import static net.minecraft.client.renderer.RenderStateShard.*;
import static net.minecraft.client.renderer.RenderStateShard.LIGHTMAP;
import static net.minecraft.client.renderer.RenderStateShard.OVERLAY;

public class IronSandTrail {
    public static void renderIronSandTrail(StandEntity totb,
                                           PoseStack poseStack,
                                           int packedLight,
                                           float partialTicks,
                                           int color,
                                           float alpha,
                                           MultiBufferSource bufferSource) {
        if (totb.getUserPower() != null) {
            EntityActionInstance entityAction = totb.getData(ModDataAttachmentTypes.LIVING_ACTION.get()).getAction();
            if (entityAction instanceof ChaseEntityAbility.ChaseEntity chase) {
                TrailRenderer.renderTrail(
                        chase.trailPoints,
                        7,
                        poseStack,
                        ClientUtil.MAX_LIGHT,
                        partialTicks,
                        color,
                        alpha,
                        0.5f,
                        bufferSource.getBuffer(TOTB_TRAIL)
                );
            }


        }
    }
    public static final RenderType TOTB_TRAIL = RenderType.create(
            "totb_trail",
            DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.QUADS,
            1536,
            true,
            true,
            RenderType.CompositeState.builder()
                    .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER)
                    .setTextureState(new RenderStateShard.TextureStateShard(
                            RipplesAddon.resLoc("textures/iron_sand.png"),
                            false, false))
                    .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                    .setCullState(NO_CULL)
                    .setLightmapState(LIGHTMAP)
                    .setOverlayState(OVERLAY)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(true)
    );
}
