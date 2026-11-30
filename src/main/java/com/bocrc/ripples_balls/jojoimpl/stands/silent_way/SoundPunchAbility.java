package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.network.toClient.UpdateAmountPacket;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityPunchAbility;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import static com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil.DaSoundsWae.*;
import static com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil.DaSoundsWae.CUTTING;

public class SoundPunchAbility extends StandEntityPunchAbility {

    public SoundPunchAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        createActionObj = Punch::new;
    }


    public static class Punch extends StandEntityPunch {
        public Punch(EntityActionType ability) {
            super(ability);
        }

        @Override
        protected boolean hitEntity(ActionTarget target, DamageSource dmgSource, Level level, StandEntity stand) {
            StandPower standPower = stand.getUserPower();
            ItemStack stack = stand.getWeaponItem();
            if(standPower != null){
                standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                    if(stack.isEnchanted()){
                        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
                        var enchantmentRegistry = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
                        var fireAspect = enchantmentRegistry.getHolder(ResourceLocation.withDefaultNamespace("fire_aspect"));
                        if(fireAspect.isPresent() && enchantments.getLevel(fireAspect.get())>0){
                            effect.addAmount(BURN,1);
                        }
                        if(!level.isClientSide && stand.getUser() instanceof ServerPlayer player){
                            PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), BURN,effect.getAmount(BURN)));
                        }
                    }
                    if(stack.is(ItemTags.MACE_ENCHANTABLE)){
                        effect.addAmount(MACE,1);
                        if(!level.isClientSide && stand.getUser() instanceof ServerPlayer player){
                            PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), MACE,effect.getAmount(MACE)));
                        }
                    } else if (stack.is(ItemTags.SWORDS)) {
                        effect.addAmount(CUTTING,1);
                        if(!level.isClientSide && stand.getUser() instanceof ServerPlayer player){
                            PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), CUTTING,effect.getAmount(CUTTING)));
                        }
                    }
                });
            }
            return super.hitEntity(target, dmgSource, level, stand);
        }
    }
}
