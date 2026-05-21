package com.bocrc.ripples_balls.client.renderitem;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.item.CorpsePartItem;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseHolder;
import com.github.standobyte.jojo.client.itemrender.custommodel.CustomItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class CorpsePartRenderer extends CustomItemRenderer {
    public CorpsePartRenderer(Minecraft mc) {
        super(mc, RipplesAddon.resLoc("corpse"), RipplesAddon.resLoc("textures/entity/corpse/corpse.png"));
    }

    @Override
    protected void doRender(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
        if (itemStack.getItem() instanceof CorpsePartItem corpsePartItem){
            CorpseHolder.CorpseParts corpsePart = corpsePartItem.getType();
            String partKey = corpsePart.name().toLowerCase();
            if (displayContext != ItemDisplayContext.GUI && !partKey.contains("eyes")){
                if (model.getModel() instanceof HierarchicalModel<?> corpseModel){
                    corpseModel.getAnyDescendantWithName(partKey).ifPresent(corpseModelPart -> {
                        corpseModel.root().getAllParts().forEach(modelPart -> {
                            if (!modelPart.hasChild(partKey)) {
                                modelPart.visible = false;
                            }
                        });

                        corpseModelPart.visible = true;
                        corpseModelPart.xRot = 0;
                        corpseModelPart.yRot = 0;
                        corpseModelPart.zRot = 0;
                        corpseModelPart.x = 0;
                        corpseModelPart.y = 20;
                        corpseModelPart.z = 0;
                        VertexConsumer vertexBuilder = ItemRenderer.getFoilBufferDirect(
                                renderTypeBuffer, renderType(texture), false, itemStack.hasFoil());
                        corpseModel.root().render(poseStack, vertexBuilder, light, overlay, 0xFFFFFFFF);
                    });
                }
            }
            else {
                // todo 2d текстуры
            }
        }
    }
}
