package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component.MeatMaskComponent;
import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import com.github.standobyte.jojo.mechanics.clothes.client.layer.HumanoidClothesLayer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;

import java.util.Optional;
import java.util.stream.Stream;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID,value = Dist.CLIENT)
public class CSClientHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRender(RenderLivingEvent.Pre renderLivingEvent){
        LivingEntity entity = renderLivingEvent.getEntity();
        if(renderLivingEvent.getRenderer().getModel() instanceof HumanoidModel<?> model){
            ItemStack head =  entity.getItemBySlot(EquipmentSlot.HEAD);
            MeatMaskComponent data = head.get(AddonItemComponents.MEAT_MASK);
            if(data != null || (head.get(DataComponents.PROFILE) != null  && head.getItem() == AddonItems.MEAT_MASK.asItem() && !(entity instanceof Player))){
                skipDraw(model, true);
            }
        }
    }

    @SubscribeEvent
    public static void afterRender(RenderLivingEvent.Post renderLivingEvent){
        if(renderLivingEvent.getRenderer().getModel() instanceof HumanoidModel<?> model){
            skipDraw(model, false);
        }
    }

    private static void skipDraw(HumanoidModel<?> model, boolean skip){
        Stream.of(model.head, model.hat, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg).flatMap(ModelPart::getAllParts).forEach(part -> part.skipDraw = skip);
        if (model instanceof PlayerModel<?> playerModel) {
            Stream.of(playerModel.jacket, playerModel.rightSleeve, playerModel.leftSleeve, playerModel.rightPants, playerModel.leftPants).flatMap(ModelPart::getAllParts).forEach(part -> part.skipDraw = skip);
        }
    }

    @SubscribeEvent
    public static void onRenderArm(RenderArmEvent event){
        AbstractClientPlayer player = event.getPlayer();
        MeatMaskComponent data = player.getItemBySlot(EquipmentSlot.HEAD).get(AddonItemComponents.MEAT_MASK);
        if (data == null) return;
        Optional<EntityType<?>> type = EntityType.byString(data.getEntity().replace("entity.", "").replace(".", ":"));
        if (type.isEmpty()) return;
        Entity mob = type.get().create(player.level());
        if (!(mob instanceof LivingEntity)
                || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(mob) instanceof HumanoidMobRenderer<?, ?> renderer)
                || !(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer playerRenderer)) return;

        PlayerModel<AbstractClientPlayer> playerModel = playerRenderer.getModel();
        playerModel.attackTime = 0;
        playerModel.crouching = false;
        playerModel.swimAmount = 0;
        playerModel.setupAnim(player, 0, 0, 0, 0, 0);
        playerModel.rightArm.xRot = 0;
        playerModel.leftArm.xRot = 0;

        HumanoidModel<?> model = renderer.getModel();
        model.young = false;
        ModelPart arm = event.getArm() == HumanoidArm.RIGHT? model.rightArm: model.leftArm;
        arm.copyFrom(event.getArm() == HumanoidArm.RIGHT? playerModel.rightArm: playerModel.leftArm);
        VertexConsumer vertex = event.getMultiBufferSource().getBuffer(RenderType.entityTranslucent(((EntityRenderer<Entity>) (EntityRenderer<?>) renderer).getTextureLocation(mob)));
        arm.render(event.getPoseStack(), vertex, event.getPackedLight(), OverlayTexture.NO_OVERLAY);

        if (model instanceof PlayerModel<?> mobPlayerModel) {
            ModelPart sleeve = event.getArm() == HumanoidArm.RIGHT? mobPlayerModel.rightSleeve: mobPlayerModel.leftSleeve;
            sleeve.copyFrom(arm);
            sleeve.render(event.getPoseStack(), vertex, event.getPackedLight(), OverlayTexture.NO_OVERLAY);
        }

        new HumanoidClothesLayer<>(playerRenderer).renderHandFirstPerson(event.getArm(), event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(),
                player, playerRenderer, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onNameTag(RenderNameTagEvent event){
        Entity entity = event.getEntity();
        if(entity instanceof LivingEntity living){
            ItemStack head = living.getItemBySlot(EquipmentSlot.HEAD);
            MeatMaskComponent data = head.get(AddonItemComponents.MEAT_MASK);
            if (data != null) {
                event.setCanRender(TriState.FALSE);
            } else if (head.getItem() == AddonItems.MEAT_MASK.asItem() && head.get(DataComponents.PROFILE) != null && !(living instanceof Player)) {
                if (head.get(DataComponents.PROFILE).name().isPresent()) {
                    event.setContent(Component.literal(head.get(DataComponents.PROFILE).name().get()));
                }
            }
        }
    }


}
