package com.bocrc.ripples_balls.client.renderitem;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemDataComponents;
import com.bocrc.ripples_balls.jojoimpl.spin.ItemSpinCharge;
import com.github.standobyte.jojo.client.item.custommodel.CustomItemRenderer;
import com.github.standobyte.jojo.init.ModItemDataComponents;
import com.github.standobyte.jojo.mc.item.component.StandWrittenOnDisc;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;

public class SteelBallRenderer extends CustomItemRenderer {
    private float rotation;

    public SteelBallRenderer(Minecraft mc) {
        super(mc, RipplesAddon.resLoc("steel_ball"), RipplesAddon.resLoc("textures/item/steel_ball.png"));
        this.rotation = 0;
    }

    @Override
    public void renderByItem(ItemStack itemStack, ItemDisplayContext displayContext, PoseStack poseStack, MultiBufferSource renderTypeBuffer, int light, int overlay) {
        ItemSpinCharge spinCharge = itemStack.get(AddonItemDataComponents.SPIN_CHARGE.get());
        if (!Minecraft.getInstance().isPaused() && !Minecraft.getInstance().level.tickRateManager().isFrozen()){
            spinCharge.updateRotation();
        }
        setRotationInDegrees(spinCharge.getRotationDegrees());
        poseStack.popPose();
        poseStack.rotateAround(Axis.ZP.rotationDegrees(getRotationInDegrees()), 0, -0.1F, 0);
        poseStack.translate(0, -1.45, -0.1);
        poseStack.pushPose();
        doRender(itemStack, displayContext, poseStack, renderTypeBuffer, light, overlay);
    }

    private void setRotationInDegrees(float rotation){
        if (rotation < 360){
            this.rotation = rotation;
        }
        else {
            this.rotation = rotation % 360;
        }
    }

    private float getRotationInDegrees(){
        return rotation;
    }
}
