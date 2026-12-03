package com.bocrc.ripples_balls.mixin.client;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.HorseClothesInventory;
import com.github.standobyte.jojo.client.util.functions.ClientUtil;
import com.github.standobyte.jojo.mechanics.clothes.itemdata.ClothesSet;
import com.github.standobyte.jojo.mechanics.clothes.sewing.client.SewingMachineScreen;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(SewingMachineScreen.class)
public class SewingMachineScreenMixin {
    @Unique private static final Map<EntityType<?>, Mob> ripples_balls$mounts = new HashMap<>();

    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lcom/github/standobyte/jojo/mechanics/clothes/sewing/client/SewingMachineScreen;renderSetShowcase(FFLnet/minecraft/client/player/LocalPlayer;Ljava/util/List;FFF)V"))
    private void ripples_balls$render(float x, float y, LocalPlayer player, List<Slot> slots, float partialTick, float yRotation, float scale) {
        Holder<ClothesSet> clothesSet = ((SewingMachineScreen) (Object) this).getSettings().getSelectedSet();
        EntityType<? extends Mob> type = clothesSet.is(AddonTags.Clothes.HORSE) ? EntityType.HORSE : clothesSet.is(AddonTags.Clothes.MULE) ? EntityType.MULE : clothesSet.is(AddonTags.Clothes.CAMEL) ? EntityType.CAMEL : clothesSet.is(AddonTags.Clothes.PIG) ? EntityType.PIG : null;
        if (type == null) {
            SewingMachineScreen.renderSetShowcase(x, y, player, slots, partialTick, yRotation, scale);
            return;
        }

        Mob mount = ripples_balls$mounts.get(type);
        if (mount == null || mount.level() != player.level()) {
            mount = type.create(player.level());
            if (mount == null) return;
            ripples_balls$mounts.put(type, mount);
        }

        mount.setCustomName(clothesSet.value().getCharacter().value().getName(false));
        mount.tickCount = player.tickCount;
        mount.setYRot(157.5F);
        mount.setXRot(0);
        mount.yRotO = 157.5F;
        mount.yBodyRot = 157.5F;
        mount.yBodyRotO = 157.5F;
        mount.yHeadRot = 157.5F;
        mount.yHeadRotO = 157.5F;

        for (int i = 0; i < mount.getData(AddonDataAttachmentTypes.HORSE_CLOTHES).getSlots(); i++) {
            mount.getData(AddonDataAttachmentTypes.HORSE_CLOTHES).setStackInSlot(i, i < HorseClothesInventory.PLATE_SLOT ? slots.get(i).getItem().copy() : ItemStack.EMPTY);
        }

        PoseStack poseStack = new PoseStack();
        poseStack.translate(x, y, 1050);
        poseStack.scale(1, 1, -1);
        poseStack.translate(0, 0, 1000);
        float mountScale = Math.min(scale * 1.5F / mount.getBbHeight(), scale * 1.15F);
        poseStack.scale(mountScale, mountScale, mountScale);
        Quaternionf quaternion = Axis.ZP.rotationDegrees(180.0F);
        poseStack.mulPose(quaternion);
        quaternion.conjugate();
        Minecraft.getInstance().getEntityRenderDispatcher().overrideCameraOrientation(quaternion);

        Minecraft.getInstance().getEntityRenderDispatcher().setRenderShadow(false);
        Lighting.setupForEntityInInventory();
        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        Mob finalMount = mount;
        RenderSystem.runAsFancy(() -> Minecraft.getInstance().getEntityRenderDispatcher().render(finalMount, 0, 0, 0, 0, partialTick, poseStack, buffer, ClientUtil.MAX_LIGHT));
        buffer.endBatch();
        Minecraft.getInstance().getEntityRenderDispatcher().setRenderShadow(true);
        Lighting.setupFor3DItems();
    }
}
