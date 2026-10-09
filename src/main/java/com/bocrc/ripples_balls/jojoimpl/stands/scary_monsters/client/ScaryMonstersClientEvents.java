package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.bocrc.ripples_balls.network.toServer.ScaryMonstersMenuPacket;
import com.bocrc.ripples_balls.powersystem.standpower.type.ScaryMonstersPowerType;
import com.github.standobyte.jojo.client.ClientPowerCache;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class ScaryMonstersClientEvents {
	private static int menuPacketCooldown;

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		if (menuPacketCooldown > 0) --menuPacketCooldown;
		if (Minecraft.getInstance().player == null) return;
		StandPower standPower = ClientPowerCache.getPower(PowerClass.STAND);
		if (standPower == null || !(standPower.getPowerType() instanceof ScaryMonstersPowerType)) return;

		boolean menuOpen = InputHandler.getInstance().curPowerClassToggle == PowerClass.STAND;
		boolean partialForm = standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand && !stand.isFullForm();
		boolean needsUpdate = menuOpen ? !standPower.isSummoned() : partialForm;
		if (needsUpdate && menuPacketCooldown <= 0) {
			PacketDistributor.sendToServer(new ScaryMonstersMenuPacket(menuOpen));
			menuPacketCooldown = 10;
		}
	}
}