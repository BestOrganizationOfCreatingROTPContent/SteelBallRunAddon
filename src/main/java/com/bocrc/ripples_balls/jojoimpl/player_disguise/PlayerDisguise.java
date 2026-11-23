package com.bocrc.ripples_balls.jojoimpl.player_disguise;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import javax.annotation.Nullable;
import java.util.Optional;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class PlayerDisguise {
    @Nullable
    public static ResolvableProfile get(LivingEntity entity) {
        ItemStack head = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (head.is(AddonItems.MEAT_MASK) && head.has(DataComponents.PROFILE)) {
            return head.get(DataComponents.PROFILE);
        }
        if (entity.hasData(AddonDataAttachmentTypes.PLAYER_DISGUISE)) {
            Optional<ResolvableProfile> totbDisguise = Optional.ofNullable(entity.getData(AddonDataAttachmentTypes.PLAYER_DISGUISE).getProfile());
            if (totbDisguise.isPresent() && totbDisguise.get().name().isPresent()) return totbDisguise.get();
        }
        return null;
    }

    @Nullable
    private static Component getName(LivingEntity entity) {
        ResolvableProfile disguise = get(entity);
        return disguise != null && disguise.name().isPresent() ? Component.literal(disguise.name().get()) : null;
    }

    @SubscribeEvent
    public static void onNameFormat(PlayerEvent.NameFormat event) {
        Component name = getName(event.getEntity());
        if (name != null) {
            event.setDisplayname(name);
        }
    }

    @SubscribeEvent
    public static void onTabListNameFormat(PlayerEvent.TabListNameFormat event) {
        Component name = getName(event.getEntity());
        if (name != null) {
            event.setDisplayName(name);
        }
    }

    @SubscribeEvent
    public static void onHeadChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() == EquipmentSlot.HEAD && event.getEntity() instanceof ServerPlayer player) {
            player.refreshDisplayName();
            player.refreshTabListName();
        }
    }
}
