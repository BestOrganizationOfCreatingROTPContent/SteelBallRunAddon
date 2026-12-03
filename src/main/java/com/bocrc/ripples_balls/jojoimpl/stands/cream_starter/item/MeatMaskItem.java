package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.MeatMaskComponent;
import com.bocrc.ripples_balls.network.toServer.DeleteNonHumanoidModels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MeatMaskItem extends Item {

    public MeatMaskItem(Properties properties) {
        super(properties.stacksTo(1));

    }

    @Override
    public @NotNull InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity interactionTarget, InteractionHand usedHand) {
        MeatMaskComponent data = stack.get(AddonItemComponents.MEAT_MASK.get());
        boolean side = player.level().isClientSide;
        if (stack.get(DataComponents.PROFILE) == null && data == null) {
            String displayName = "item.ripples_balls.meat_mask_used";
            if (interactionTarget instanceof Player target) {
                if (!side) {
                    ResolvableProfile profile = new ResolvableProfile(target.getGameProfile());
                    ItemStack newStack = stack.copyAndClear();
                    newStack.set(DataComponents.PROFILE, profile);
                    player.setItemInHand(usedHand, newStack);
                    newStack.set(DataComponents.ITEM_NAME, Component.translatable(displayName, target.getDisplayName()));
                }

            } else {
                if (!interactionTarget.getType().is(AddonTags.EntityTypes.NO_MEAT)) {
                    if (!side) {
                        MeatMaskComponent meatMaskComponent = new MeatMaskComponent(interactionTarget.getType().getDescriptionId(), interactionTarget.getClassification(false) == MobCategory.MONSTER);
                        ItemStack newStack = stack.copyAndClear();
                        newStack.set(AddonItemComponents.MEAT_MASK.get(), meatMaskComponent);
                        player.setItemInHand(usedHand, newStack);
                        newStack.set(DataComponents.ITEM_NAME, Component.translatable(displayName, interactionTarget.getDisplayName()));
                    } else {
                        Minecraft mc = Minecraft.getInstance();
                        EntityRenderDispatcher entityRendererManager = mc.getEntityRenderDispatcher();
                        EntityRenderer<Entity> renderer = (EntityRenderer<Entity>) entityRendererManager.getRenderer(interactionTarget);
                        if (!(renderer instanceof HumanoidMobRenderer<?, ?>)) {
                            boolean main = usedHand == InteractionHand.MAIN_HAND;
                            PacketDistributor.sendToServer(new DeleteNonHumanoidModels(main));
                            return InteractionResult.FAIL;
                        }
                    }
                } else {
                    return InteractionResult.FAIL;
                }


            }
            return InteractionResult.PASS;
        }
        return super.interactLivingEntity(stack, player, interactionTarget, usedHand);
    }


    @Override
    public @Nullable EquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EquipmentSlot.HEAD;
    }

}
