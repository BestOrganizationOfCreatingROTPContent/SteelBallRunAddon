package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.MagnetBindingEffect;
import com.github.standobyte.jojo.subsystems.entity_puppetcontrol.client.ClientEntityController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class TotBClientHandler {
    @SubscribeEvent
    public static void onInput(MovementInputUpdateEvent event) {
        Input input = event.getInput();
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null) return;

        Vec3 deltaMovement = getAbsoluteMotion(new Vec3(input.leftImpulse, 0.0, input.forwardImpulse), 1.0, (float) mc.player.getY());

        if (MagnetBindingEffect.isMovementRestrictedForClient(deltaMovement))
            ClientEntityController.clearInput(input);
    }

    /**
     * @see com.github.standobyte.jojo.subsystems.entity_puppetcontrol.client.stand.ClientStandController#getAbsoluteMotion(net.minecraft.world.phys.Vec3, double, float)
     */
    private static Vec3 getAbsoluteMotion(Vec3 relative, double speed, float facingYRot) {
        double d0 = relative.lengthSqr();
        if (d0 < 1.0E-7D) {
            return Vec3.ZERO;
        } else {
            Vec3 vec3d = relative.normalize().scale(speed);
            float yRotSin = Mth.sin(facingYRot * ((float)Math.PI / 180F));
            float yRotCos = Mth.cos(facingYRot * ((float)Math.PI / 180F));
            return new Vec3(vec3d.x * (double)yRotCos - vec3d.z * (double)yRotSin, vec3d.y, vec3d.z * (double)yRotCos + vec3d.x * (double)yRotSin);
        }
    }
}
