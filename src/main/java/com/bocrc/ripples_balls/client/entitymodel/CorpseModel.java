package com.bocrc.ripples_balls.client.entitymodel;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entityrenderer.CorpseRenderer;
import com.bocrc.ripples_balls.entity.CorpseEntity;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseData;
import com.bocrc.ripples_balls.jojoimpl.corpse.CorpseInventory;
import com.github.standobyte.jojo.client.ClientProxy;
import com.github.standobyte.jojo.client.entityanim.AnimationLoader;
import com.github.standobyte.jojo.client.entityanim.AnimationSet;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.player.Player;

public class CorpseModel extends SimpleEntityModel<CorpseEntity> {
    public CorpseModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(CorpseEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);

        Player player = ClientProxy.getClientPlayer();
        if (player != null) {
            for (CorpseInventory.CorpseParts part : CorpseInventory.CorpseParts.values()) {
                if (part == CorpseInventory.CorpseParts.ANY) continue;
                this.getAnyDescendantWithName(part.name().toLowerCase()).ifPresent(bone -> bone.visible = !CorpseData.get(player).getInventory().getPart(part).isEmpty()
                        && (CorpseRenderer.onlyPart == null || CorpseRenderer.onlyPart == part));
            }
            this.getAnyDescendantWithName("right_eye").ifPresent(eye -> eye.visible = CorpseData.get(player).getInventory().getPart(CorpseInventory.CorpseParts.EYES).getCount() >= 1);
            this.getAnyDescendantWithName("left_eye").ifPresent(eye -> eye.visible = CorpseData.get(player).getInventory().getPart(CorpseInventory.CorpseParts.EYES).getCount() >= 2);
        }

        AnimationSet anims = AnimationLoader.getInstance().getAnimSet(RipplesAddon.resLoc("corpse"));
        RotpAnimDefinition pose = anims != null? anims.getNamedAnim(ActionAnimIdentifier.getOrCreate("menu_pose")): null;
        if (pose != null) RotpAnimDefinition.animate(this, pose.calcAnimPose(pose.getAnimTime(ageInTicks), 1, null, null));
    }
}
