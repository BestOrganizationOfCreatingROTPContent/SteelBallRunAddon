package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonTags;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects.EntityMagnetsEffect;
import com.github.standobyte.jojo.entityattachment.ComponentUtil;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.UUID;

public class TotBUtil {
    public static boolean blockContainsIron(BlockState state) {
        return state.is(AddonTags.Blocks.CONTAINS_IRON);
    }

    public static boolean itemContainsIron(ItemStack itemStack) {
        return itemStack.is(AddonTags.Items.CONTAINS_IRON);
    }

    public static void addMagnetism(Entity target, Projectile projectile) {
        if (target instanceof LivingEntity living && projectile.getOwner() instanceof LivingEntity owner) {
            Optional<Boolean> shares = Optional.ofNullable(
                    ComponentUtil.getExistingDataOrNull(projectile, AddonDataAttachmentTypes.PROJECTILE_SHARE_MAGNETISM));
            if (shares.isPresent() && shares.get()) {
                var effect = new EntityMagnetsEffect(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get());
                StandPower stand = StandPower.get(owner);
                if (stand == null) return;
                if (stand.userStandEffects.getEffectTargeting(AddonStandEffects.EFFECT_ENTITY_MAGNETS.get(), living).isPresent()) return;
                stand.userStandEffects.addEffect(effect);
                effect.setTargetEntity(living);
                effect.withStand(stand);
            }
        }
    }
}
