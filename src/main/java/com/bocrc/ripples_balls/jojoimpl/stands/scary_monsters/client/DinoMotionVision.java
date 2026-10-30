package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import com.github.standobyte.jojo.powersystem.entityaction.LivingComponentAction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID, value = Dist.CLIENT)
public class DinoMotionVision {
    private static final Map<LivingEntity, Watched> watched = new WeakHashMap<>();
    private static boolean active;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        active = player != null && ScaryMonstersStandSummon.isInFullForm(player);
        if (!active) {
            watched.clear();
            return;
        }

        AABB dinoBox = player.getBoundingBox();
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || living == player) continue;
            if (living == player.getVehicle() || living.getVehicle() == player) {
                watched.remove(living);
                continue;
            }
            Watched w = watched.computeIfAbsent(living, Watched::new);
            if (w.pose != living.getPose() || isMoving(living) || touches(dinoBox, living.getBoundingBox())) {
                w.stillTicks = 0;
            } else {
                ++w.stillTicks;
            }
            w.pose = living.getPose();
        }
    }

    private static boolean touches(AABB a, AABB b) {
        return a.minX <= b.maxX && a.maxX >= b.minX
                && a.minY <= b.maxY && a.maxY >= b.minY
                && a.minZ <= b.maxZ && a.maxZ >= b.minZ;
    }

    private static boolean isMoving(LivingEntity entity) {
        if (entity instanceof ScaryMonstersMinion) {
            return true;
        }

        if (entity.position().distanceToSqr(entity.xo, entity.yo, entity.zo) > 0.01F * 0.01F) {
			return true;
		}

        if (Math.abs(Mth.wrapDegrees(entity.yHeadRot - entity.yHeadRotO)) > 0.5F
                || Math.abs(Mth.wrapDegrees(entity.yBodyRot - entity.yBodyRotO)) > 0.5F
                || Math.abs(entity.getXRot() - entity.xRotO) > 0.5F) {
			return true;
		}

        if (entity.swinging || entity.isUsingItem()) {
			return true;
		}

        if (entity.getItemInHand(InteractionHand.MAIN_HAND).is(AddonItems.STEEL_BALL) || entity.getItemInHand(InteractionHand.OFF_HAND).is(AddonItems.STEEL_BALL)) {
            return true; // TODO: проверочку на раскрутку спинчика
        }

        return LivingComponentAction.getCurEntityAction(entity) != null;
    }

    public static final int STILL_GRACE_TICKS = 6;
    public static final int UNSEEN_TICKS = 14;

    public static float getUnseen(Entity entity, float partialTick) {
        if (!active || !(entity instanceof LivingEntity living)) return -1;
        Watched w = watched.get(living);
        if (w == null || w.stillTicks <= STILL_GRACE_TICKS) return -1;
        return Mth.clamp((w.stillTicks - STILL_GRACE_TICKS + partialTick) / UNSEEN_TICKS, 0, 1);
    }

    private static class Watched {
        public int stillTicks;
        public Pose pose;

        private Watched(LivingEntity entity) {
            this.pose = entity.getPose();
        }
    }
}
