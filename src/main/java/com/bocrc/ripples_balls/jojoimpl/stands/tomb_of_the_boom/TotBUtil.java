package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.bocrc.ripples_balls.datagen.AddonEntityTypeTagsProvider;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.EntityMagnetsEffect;
import com.github.standobyte.jojo.entityattachment.ComponentUtil;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Optional;

public class TotBUtil {
    // @weever tf player was ServerPlayer when there is no sync (??) <- blunder
    public static void setDisguise(Player player, @Nullable GameProfile disguise) {
        var data = new TotBDisguiseData(player);
        data.setProfile(disguise != null
                ? new ResolvableProfile(disguise)
                : TotBDisguiseData.EMPTY_PROFILE);
        player.setData(AddonDataAttachmentTypes.PLAYER_DISGUISE, data);
        player.refreshDisplayName();
        if (player instanceof ServerPlayer)
            ((ServerPlayer) player).refreshTabListName();
    }

    public static Optional<String> getDisguiseName(Entity entity) {
        var data = entity.getData(AddonDataAttachmentTypes.PLAYER_DISGUISE);
        return data.getProfile().name();
    }

    public static boolean blockContainsIron(BlockState state) {
        return state.is(AddonTags.Blocks.CONTAINS_IRON);
    }

    public static boolean itemContainsIron(ItemStack itemStack) {
        if (itemStack.getItem() instanceof BlockItem block) {
            return block.getBlock().getStateDefinition().getPossibleStates().stream().anyMatch(TotBUtil::blockContainsIron);
        }
        return itemStack.is(AddonTags.Items.CONTAINS_IRON);
    }

    public static boolean entityContainsIron(Entity entity) {
        return entity.getType().is(AddonEntityTypeTagsProvider.CONTAINS_IRON);
    }

    public static void pushOnControllingSide(Entity entity, Vec3 movement) {
        boolean controlledHere = entity.level().isClientSide()
                ? entity instanceof Player player && player.isLocalPlayer()
                : !(entity instanceof Player);
        if (!controlledHere) return;

        if (entity.getDeltaMovement().add(movement).length() > 1.5 && entity.getDeltaMovement().add(movement).length() > entity.getDeltaMovement().length()) {
            entity.setDeltaMovement(entity.getDeltaMovement().add(movement).normalize().scale(Math.max(entity.getDeltaMovement().length(), 1.5)));
        } else {
            entity.setDeltaMovement(entity.getDeltaMovement().add(movement));
        }
    }

    public static void addMagnetism(Entity target, Projectile projectile) {
        if (projectile.level().isClientSide()) return;
        if (target instanceof LivingEntity living && projectile.getOwner() instanceof LivingEntity owner) {
            Optional<Boolean> shares = Optional.ofNullable(
                    ComponentUtil.getExistingDataOrNull(projectile, AddonDataAttachmentTypes.PROJECTILE_SHARE_MAGNETISM));
            if (shares.isPresent() && shares.get()) {
                var effect = new EntityMagnetsEffect(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get());
                StandPower stand = StandPower.get(owner);
                if (stand == null) return;
                if (stand.userStandEffects.getEffectTargeting(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get(), living).isPresent())
                    return;
                stand.userStandEffects.addEffect(effect);
                effect.setTargetEntity(living);
                effect.withStand(stand);
            }
        }
    }
}
