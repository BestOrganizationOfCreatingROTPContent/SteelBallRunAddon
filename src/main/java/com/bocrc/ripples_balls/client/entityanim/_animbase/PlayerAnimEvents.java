package com.bocrc.ripples_balls.client.entityanim._animbase;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entityanim.GunPlayerAnimDefinition;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client.ScaryMonstersBarrageAnimDefinition;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client.TuskPlayerAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityanim.pose.AnimatedEntity;
import com.github.standobyte.jojo.client.entityrender.stand.HumanoidPart;
import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import com.github.standobyte.jojo.event.client.ReplacePlayerModelEvent;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.apache.commons.lang3.ArrayUtils;

import java.util.List;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class PlayerAnimEvents {
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void playAnimation(ReplacePlayerModelEvent event) {
        if (event.replacingModel != null || event.animation != null) return;

        for (PlayerAnimDefinition anim : getAnimationsList()) {
            if (anim.pickAnimation(event)) {
                event.animation = anim;
                return;
            }
        }
    }

    @SubscribeEvent
    public static void hidePartsInAnimation(RenderLivingEvent.Pre<?, ?> event) {
        if (!FirstPersonRender.isRenderingFirstPersonAnim || !(event.getRenderer().getModel() instanceof PlayerModel<?> model)) return;

        LivingEntity entity = event.getEntity();
        FirstPersonParts parts = PlayerAnimDefinition.getFirstPersonParts(entity);
        if (parts == null) return;

        HumanoidPart[] kept = parts.firstPersonParts(entity);
        AnimFramePose pose = ((AnimatedEntity) entity).jojo_ripples$getModelPose(AnimatedEntity.PoseType.FINAL);
        if (!ArrayUtils.contains(kept, HumanoidPart.HEAD)) {
            model.head.visible = false;
            model.hat.visible = false;
        }
        if (!ArrayUtils.contains(kept, HumanoidPart.BODY)) {
            model.body.visible = false;
            model.jacket.visible = false;
        }
        if (!ArrayUtils.contains(kept, HumanoidPart.LEGS)) {
            model.leftLeg.visible = false;
            model.rightLeg.visible = false;
            model.leftPants.visible = false;
            model.rightPants.visible = false;
        }
        if (!ArrayUtils.contains(kept, HumanoidPart.LEFT_ARM) || pose != null && pose.getIfPresent("left_arm") == null) {
            model.leftArm.visible = false;
            model.leftSleeve.visible = false;
        }
        if (!ArrayUtils.contains(kept, HumanoidPart.RIGHT_ARM) || pose != null && pose.getIfPresent("right_arm") == null) {
            model.rightArm.visible = false;
            model.rightSleeve.visible = false;
        }
    }

    private static List<PlayerAnimDefinition> __anims;

    // oh yeah, developer is dumb as shit, but we need that to work...
    private static List<PlayerAnimDefinition> getAnimationsList() {
        if (__anims == null) {
            __anims = List.of(ScaryMonstersBarrageAnimDefinition.ANIM, GunPlayerAnimDefinition.ANIM, TuskPlayerAnimDefinition.ANIM);
        }
        return __anims;
    }
}
