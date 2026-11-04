package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.client.CigaretteArmPose;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.jojoimpl.body_parts.client.BodyPartsClient;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.MeatMaskComponent;
import net.minecraft.client.model.*;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(value = HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> extends AgeableListModel<T> implements ArmedModel, HeadedModel {
    @Shadow
    public ModelPart rightArm;
    @Shadow
    public ModelPart leftArm;

    protected HumanoidModelMixin() {}

    @Inject(method = "Lnet/minecraft/client/model/HumanoidModel;setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",at = @At("TAIL"))
    private void onSetUpAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo cl){
        CigaretteArmPose.poseArm((HumanoidModel<?>) (Object) this, entity, ageInTicks);

        ItemStack stack = entity.getItemBySlot(EquipmentSlot.HEAD);
        MeatMaskComponent data = stack.get(AddonItemComponents.MEAT_MASK.get());
        if(data != null){
            Optional<EntityType<?>> entityOp = EntityType.byString(data.getEntity().replace("entity.","")
                    .replace(".",":"));
            if(entityOp.isPresent()){
                Entity newEntity = entityOp.get().create(entity.level());
                if(newEntity != null){
                    if(newEntity instanceof Zombie){
                        AnimationUtils.animateZombieArms(this.leftArm,this.rightArm,false,entity.swingTime,ageInTicks);
                    }
                }
            }
        }
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void ripples_balls$hideSeveredBodyParts(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        BodyPartsClient.hideDetachedParts((Model) (Object) this, entity);
        BodyPartsClient.setCarryingArmPose((Model) (Object) this, entity);
    }
}