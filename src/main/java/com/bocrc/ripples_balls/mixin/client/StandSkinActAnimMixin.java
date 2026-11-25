package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.bocrc.ripples_balls.powersystem.standpower.act.client.ClientActCache;
import com.github.standobyte.jojo.client.entityanim.AnimVariantsList;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityModel;
import com.github.standobyte.jojo.client.entityrender.stand.StandEntityRenderer;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.github.standobyte.jojo.powersystem.standpower.type.StandType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = StandSkin.class, remap = false)
public class StandSkinActAnimMixin {
    @Inject(
            method = "getStandAnimation(Lcom/github/standobyte/jojo/powersystem/entityaction/ActionAnimIdentifier;)Lcom/github/standobyte/jojo/client/entityanim/RotpAnimDefinition;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void ripples_balls$actStandAnim(ActionAnimIdentifier animId, CallbackInfoReturnable<RotpAnimDefinition> cir) {
        int act = ripples_balls$currentAct((StandSkin) (Object) this);
        if (act < 0) return;

        StandSkin self = (StandSkin) (Object) this;
        RotpAnimDefinition anim = self.getAnimation(self.standTypeId.withSuffix("_act" + act), animId);
        if (anim != null) {
            cir.setReturnValue(anim);
        }
    }

    @Inject(method = "getStandAnimations", at = @At("HEAD"), cancellable = true, remap = false)
    private void ripples_balls$actStandAnimVariants(String name, CallbackInfoReturnable<AnimVariantsList> cir) {
        int act = ripples_balls$currentAct((StandSkin) (Object) this);
        if (act < 0) return;

        StandSkin self = (StandSkin) (Object) this;
        AnimVariantsList anims = self.getAnimations(self.standTypeId.withSuffix("_act" + act), name);
        if (anims != null) {
            cir.setReturnValue(anims);
        }
    }

    @Inject(method = "getStandModel", at = @At("HEAD"), cancellable = true, remap = false)
    private void ripples_balls$actStandModel(StandEntityRenderer<?, ?, ?> renderer, boolean baby,
                                             CallbackInfoReturnable<StandEntityModel> cir) {
        int act = ripples_balls$currentAct((StandSkin) (Object) this);
        if (act < 0) return;

        StandSkin self = (StandSkin) (Object) this;
        Object model = self.getModel(self.standTypeId.withSuffix("_act" + act), renderer::createStandModel);
        if (model != null) {
            cir.setReturnValue((StandEntityModel) model);
        }
    }

    @Inject(method = "getStandTexture", at = @At("HEAD"), cancellable = true, remap = false)
    private void ripples_balls$actStandTexture(ResourceLocation defaultTex, CallbackInfoReturnable<ResourceLocation> cir) {
        int act = ripples_balls$currentAct((StandSkin) (Object) this);
        if (act < 0) return;

        StandSkin self = (StandSkin) (Object) this;
        ResourceLocation actTexture = ResourceLocation.fromNamespaceAndPath(
                self.standTypeId.getNamespace(),
                "textures/entity/" + self.standTypeId.getPath() + "_act" + act + ".png");
        cir.setReturnValue(self.getTexture(actTexture, defaultTex));
    }

    private static int ripples_balls$currentAct(StandSkin skin) {
        if (!(StandType.fromId(skin.standTypeId) instanceof ActedStandType)) return -1;
        int act = ClientActCache.clientAct();
        return act < 0 ? -1 : act + 1;
    }
}
