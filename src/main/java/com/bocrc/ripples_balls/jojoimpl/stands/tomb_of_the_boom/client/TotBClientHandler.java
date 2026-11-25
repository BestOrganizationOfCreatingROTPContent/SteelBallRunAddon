package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.IronSandTrail;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.abilities.ChaseEntityAbility;
import com.github.standobyte.jojo.client.entityrender.ModelUtil;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityModel;
import com.github.standobyte.jojo.init.ModDataAttachmentTypes;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.v1_21_4_stuff.missingmethods.Model_1_21_2plus;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class TotBClientHandler {

    @SubscribeEvent
    public static void onTotBRenderPre(RenderLivingEvent.Pre<?, ?> event) {
        if (event.getEntity() instanceof StandEntity standEntity && standEntity.getStandType().equals(AddonStands.TOMB_OF_THE_BOOM.getId())) {
            EntityActionInstance entityAction = standEntity.getData(ModDataAttachmentTypes.LIVING_ACTION.get()).getAction();
            StandEntityModel standEntityModel = (StandEntityModel) ModelUtil.getEntityModel(standEntity);
            Model_1_21_2plus standModelCast = (Model_1_21_2plus) standEntityModel;
            if (standModelCast.jojo_ripples$getAnyDescendantWithName("tail_pos").isPresent()) {
                standModelCast.jojo_ripples$getAnyDescendantWithName("tail_pos").get().visible = entityAction instanceof ChaseEntityAbility.ChaseEntity;
            }
        }
    }

    @SubscribeEvent
    public static void onTotBRender(RenderLivingEvent.Post event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof StandEntity standEntity && standEntity.getStandType().equals(AddonStands.TOMB_OF_THE_BOOM.getId())) {
            //trail
            PoseStack poseStack = event.getPoseStack();
            poseStack.pushPose();
            Vec3 source = ModelUtil.getModelPartPos(standEntity, "tail_pos", new Vec3(0, 0.0f, 0));
            if (source != null) {
                poseStack.translate(0, source.y, 0);
                IronSandTrail.renderIronSandTrail(
                        standEntity,
                        event.getPoseStack(),
                        event.getPackedLight(),
                        event.getPartialTick(),
                        0xFFFFFF,
                        1f,
                        event.getMultiBufferSource()
                );
                poseStack.popPose();
            }
        }
    }
}
