package com.bocrc.ripples_balls.jojoimpl.body_parts.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.LivingBodyPartsData;
import com.bocrc.ripples_balls.jojoimpl.body_parts.SeveredPartEntity;
import com.bocrc.ripples_balls.network.toServer.BodyPartsModelTypesPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class BodyPartsClient {
	@SubscribeEvent
	public static void onClientLogin(ClientPlayerNetworkEvent.LoggingIn event) {
		Map<ResourceLocation, Integer> types = new HashMap<>();
		for (var entry : BodyPartsModelParser.parseAllEntityTypes().entrySet()) {
			types.put(BuiltInRegistries.ENTITY_TYPE.getKey(entry.getKey()), BodyPartType.toMask(entry.getValue()));
		}
		if (!types.isEmpty()) {
			PacketDistributor.sendToServer(new BodyPartsModelTypesPacket(types));
		}
	}

	private static final List<ModelPart> _hiddenParts = new ArrayList<>();

	private static void hide(ModelPart part) {
		if (part.visible) {
			part.visible = false;
			_hiddenParts.add(part);
		}
	}

	public static void restoreHiddenParts() {
		if (_hiddenParts.isEmpty())
			return;
		for (ModelPart part : _hiddenParts) {
			part.visible = true;
		}
		_hiddenParts.clear();
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void beforeLivingRender(RenderLivingEvent.Pre<?, ?> event) {
		restoreHiddenParts();
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void afterLivingRender(RenderLivingEvent.Post<?, ?> event) {
		restoreHiddenParts();
	}

	public static void hideDetachedParts(Model model, @Nullable LivingEntity entity) {
		LivingBodyPartsData data = LivingBodyPartsData.getExisting(entity);
		if (data == null || !data.hasMissingParts())
			return;
		BodyPartsModelParser.ParsedModel parsed = BodyPartsModelParser.parse(model);
		if (parsed.parts.isEmpty())
			return;

		for (BodyPartType type : BodyPartType.values()) {
			if (!data.hasPart(type)) {
				parsed.getModelParts(type).forEach(BodyPartsClient::hide);
			}
		}
		if (parsed.crossedArms != null
				&& (!data.hasPart(BodyPartType.LEFT_ARM) || !data.hasPart(BodyPartType.RIGHT_ARM))) {
			hide(parsed.crossedArms);
		}
	}

	public static void setCarryingArmPose(Model model, @Nullable LivingEntity entity) {
		if (entity == null || SeveredPartEntity.getCarriedPart(entity) == null)
			return;
		List<ModelPart> armParts = BodyPartsModelParser.parse(model)
				.getModelParts(BodyPartType.fromArm(entity.getMainArm().getOpposite()));
		if (armParts.isEmpty())
			return;

		ModelPart arm = armParts.get(0);
		arm.xRot = -(float) Math.PI / 10;
		arm.zRot = 0;
	}

	public static void setupLyingDown(LivingEntity entity, Model model, PoseStack poseStack, float partialTick) {
		if (entity instanceof Player)
			return;
		LivingBodyPartsData data = LivingBodyPartsData.getExisting(entity);
		if (data == null || !data.noLegs())
			return;
		BodyPartsModelParser.ParsedModel parsed = BodyPartsModelParser.parse(model);
		if (!parsed.parts.containsKey(BodyPartType.LEFT_LEG))
			return;
		float swimAmount = entity.getSwimAmount(partialTick);
		if (swimAmount <= 0)
			return;

		if (parsed.quadruped) {
			poseStack.translate(0, -parsed.legLength * swimAmount, 0);
		} else {
			poseStack.mulPose(Axis.XP.rotationDegrees(-90 * swimAmount));
			poseStack.translate(0, -(parsed.legLength + 0.25F) * swimAmount, 0.3F * swimAmount);
		}
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null)
			return;
		LivingBodyPartsData data = LivingBodyPartsData.getExisting(mc.player);
		boolean noHead = data != null && !data.hasPart(BodyPartType.HEAD);
		Entity camera = mc.getCameraEntity();

		if (camera instanceof SeveredPartEntity part) {
			if (!noHead || part.isRemoved() || part.getOwner() != mc.player) {
				mc.setCameraEntity(mc.player);
			}
		} else if (noHead && camera == mc.player && mc.level
				.getEntity(data.parts.get(BodyPartType.HEAD).clientEntityId) instanceof SeveredPartEntity head) {
			mc.setCameraEntity(head);
		}
	}

	@SubscribeEvent
	public static void onRenderHand(RenderHandEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.getCameraEntity() instanceof SeveredPartEntity) {
			event.setCanceled(true);
			return;
		}
		LivingEntity entity = mc.getCameraEntity() instanceof LivingEntity __ ? __ : mc.player;
		LivingBodyPartsData data = LivingBodyPartsData.getExisting(entity);
		if (data != null && data.isHandBlocked(event.getHand())) {
			event.setCanceled(true);
		}
	}

	private static final ResourceLocation HOTBAR_OFFHAND_LEFT_SPRITE = ResourceLocation
			.withDefaultNamespace("hud/hotbar_offhand_left");
	private static final ResourceLocation HOTBAR_OFFHAND_RIGHT_SPRITE = ResourceLocation
			.withDefaultNamespace("hud/hotbar_offhand_right");

	@SubscribeEvent
	public static void renderCarriedPartSlot(RenderGuiLayerEvent.Post event) {
		if (!VanillaGuiLayers.HOTBAR.equals(event.getName()))
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.player.isSpectator() || mc.options.hideGui)
			return;
		SeveredPartEntity part = SeveredPartEntity.getCarriedPart(mc.player);
		if (part == null)
			return;

		GuiGraphics gui = event.getGuiGraphics();
		int halfWidth = gui.guiWidth() / 2;
		int height = gui.guiHeight();
		int itemX;
		if (mc.player.getMainArm().getOpposite() == HumanoidArm.LEFT) {
			gui.blitSprite(HOTBAR_OFFHAND_LEFT_SPRITE, halfWidth - 91 - 29, height - 23, 29, 24);
			itemX = halfWidth - 91 - 26;
		} else {
			gui.blitSprite(HOTBAR_OFFHAND_RIGHT_SPRITE, halfWidth + 91, height - 23, 29, 24);
			itemX = halfWidth + 91 + 10;
		}
		int itemY = height - 16 - 3;

		float partHeight = part.getPartType() == BodyPartType.HEAD ? 0.5F : 0.75F;
		int scale = (int) (15 / partHeight);
		float yOffset = partHeight / 2 - part.getBbHeight() / 2;
		InventoryScreen.renderEntityInInventoryFollowsAngle(gui, itemX - 2, itemY - 2, itemX + 18, itemY + 18, scale,
				yOffset, -1.5F, -1.0F, part);
	}
}
