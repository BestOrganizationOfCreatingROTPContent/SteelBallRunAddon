package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ability.ScaryMonstersBarrageAbility;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.bocrc.ripples_balls.network.toServer.ScaryMonstersMenuPacket;
import com.bocrc.ripples_balls.powersystem.standpower.type.ScaryMonstersPowerType;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.firstperson.FirstPersonRender;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.input.VanillaKeybinds;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.MapItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class ScaryMonstersClientEvents {
	private static int menuPacketCooldown;
	private static PowerClass<?> lastMenuToggle;

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		if (menuPacketCooldown > 0) --menuPacketCooldown;
		if (Minecraft.getInstance().player == null) return;
		StandPower standPower = ClientPowerCache.getPower(PowerClass.STAND);
		if (standPower == null || !(standPower.getPowerType() instanceof ScaryMonstersPowerType)) return;

		InputHandler input = InputHandler.getInstance();
		boolean toggled = input.curPowerClassToggle != lastMenuToggle;
		if (toggled && (standPower.isSummoned() || input.curPowerClassToggle != PowerClass.STAND)) {
			if (input.curPowerClassToggle == PowerClass.STAND) input.curPowerClassToggle = null;
			PacketDistributor.sendToServer(new ScaryMonstersMenuPacket(false, true));
			menuPacketCooldown = 10;
		}
		lastMenuToggle = input.curPowerClassToggle;

		boolean menuOpen = input.curPowerClassToggle == PowerClass.STAND;
		boolean partialForm = standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand && !stand.isFullForm();
		boolean needsUpdate = menuOpen ? !standPower.isSummoned() : partialForm;
		if (needsUpdate && menuPacketCooldown <= 0) {
			PacketDistributor.sendToServer(new ScaryMonstersMenuPacket(menuOpen, false));
			menuPacketCooldown = 10;
		}
	}

	@SubscribeEvent
	public static void exitWithStandHudKey(InputEvent.Key event) {
		Minecraft mc = Minecraft.getInstance();
		if (event.getAction() != GLFW.GLFW_PRESS || mc.player == null || mc.screen != null) return;
		StandPower standPower = ClientPowerCache.getPower(PowerClass.STAND);
		if (standPower == null || !(standPower.getPowerType() instanceof ScaryMonstersPowerType) || !standPower.isSummoned())
			return;

		VanillaKeybinds binds = InputHandler.getInstance().vanillaKeybinds;
		KeyMapping hudKey = binds.standArmsOnlyHUD;
		if (hudKey.getKey().getValue() != event.getKey() || !hudKey.getKeyModifier().isActive(KeyConflictContext.IN_GAME))
			return;

		while (binds.summonStand.consumeClick());
		InputHandler.getInstance().curPowerClassToggle = null;
		lastMenuToggle = null;
		PacketDistributor.sendToServer(new ScaryMonstersMenuPacket(false, true));
		menuPacketCooldown = 10;
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void renderHybridArms(RenderHandEvent event) {
		if (!event.getItemStack().isEmpty()) return;
		if (!(Minecraft.getInstance().cameraEntity instanceof LivingEntity living) || !ScaryMonstersStandSummon.isInHybridForm(living)) return;

		float barrageTime = ScaryMonstersBarrageAbility.barrageTime(living, event.getPartialTick());
		if (barrageTime >= 0) {
			ReplacePlayerModelWithDino.renderBarrageArm(event, living, barrageTime);
			return;
		}
		if (event.getHand() != InteractionHand.OFF_HAND || living.getMainHandItem().getItem() instanceof MapItem) return;

		FirstPersonRender.renderOnEvent(event, living);
		event.setCanceled(true);
	}
}