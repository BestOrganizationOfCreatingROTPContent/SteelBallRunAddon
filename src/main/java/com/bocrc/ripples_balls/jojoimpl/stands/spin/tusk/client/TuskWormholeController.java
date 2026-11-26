package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.bocrc.ripples_balls.jojoimpl.body_parts.SeveredPartEntity;
import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.WormholeEntity;
import com.bocrc.ripples_balls.network.toServer.TuskWormholeMovePacket;
import com.github.standobyte.jojo.client.input.InputHandler;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.subsystems.entity_puppetcontrol.client.ClientEntityController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.Input;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

public class TuskWormholeController extends ClientEntityController {
    private final WormholeEntity wormholeEntity;

    public TuskWormholeController(WormholeEntity wormholeEntity) {
        super(wormholeEntity);
        this.wormholeEntity = wormholeEntity;
    }

    @Override
    public void onSet() {
        NeoForge.EVENT_BUS.register(this);
        keepCamera();
        mc.player.displayClientMessage(Component.translatable("ripples_balls.message.exit_control_on"), true);
    }

    @Override
    public void onUnset() {
        NeoForge.EVENT_BUS.unregister(this);
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.translatable("ripples_balls.message.exit_control_off"), true);
        }
    }

    @Override
    public void tickPre() {
        if (wormholeEntity.isEnter() || wormholeEntity.pair() == null || !mc.player.isAlive()) {
            setInstance(null);
            return;
        }
        keepCamera();
    }

    private void keepCamera() {
        SeveredPartEntity head = WormholeEntity.partThrough(mc.player, BodyPartType.HEAD);
        Entity camera = head != null ? head : mc.player;
        if (ClientUtil.getCameraEntity() != camera) {
            ClientUtil.setCameraEntityPreventShaderSwitch(camera);
        }
    }

    @Override
    public boolean turn(double yRot, double xRot) {
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onInputUpdate(MovementInputUpdateEvent event) {
        Input input = event.getInput();
        if (input.forwardImpulse != 0 || input.leftImpulse != 0) {
            wormholeEntity.slideByInput(mc.player, input.forwardImpulse, input.leftImpulse);
            PacketDistributor.sendToServer(new TuskWormholeMovePacket(wormholeEntity.position()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void clearInput(MovementInputUpdateEvent event) {
        clearInput(event.getInput());
    }

    @EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
    public static class Toggle {
        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || !Screen.hasControlDown()) return;
            while (InputHandler.getInstance().vanillaKeybinds.standManualControl.consumeClick()) {
                if (getInstance() instanceof TuskWormholeController) {
                    setInstance(null);
                }
                else if (getInstance() == null && WormholeEntity.exitOf(mc.player) != null) {
                    setInstance(new TuskWormholeController(WormholeEntity.exitOf(mc.player)));
                }
            }
        }
    }
}
