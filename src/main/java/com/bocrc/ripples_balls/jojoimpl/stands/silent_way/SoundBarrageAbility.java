package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.SoundInfo;
import com.bocrc.ripples_balls.network.toClient.UpdateAmountPacket;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityBarrageAbility;
import net.minecraft.core.BlockPos;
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

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil.DaSoundsWae.*;
import static com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil.DaSoundsWae.CUTTING;

public class SoundBarrageAbility extends StandEntityBarrageAbility {

    public SoundBarrageAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        createActionObj = SoundBarrage::new;
    }
    public static class SoundBarrage extends StandEntityBarrageAbility.StandEntityBarrage{
        public SoundBarrage(EntityActionType ability) {
            super(ability);
        }


        @Override
        protected boolean hitEntity(ActionTarget target, DamageSource dmgSource, Level level, StandEntity stand) {
            boolean sound = false;
            StandPower power = stand.getUserPower();
            ItemStack stack = stand.getWeaponItem();
            if(power != null && !(stack.is(ItemTags.SWORDS) || stack.is(ItemTags.MACE_ENCHANTABLE))){
                Optional<OwnSoundEffect> optional = power.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get());
                if(optional.isPresent()){
                    OwnSoundEffect effect = optional.get();
                    SoundInfo data = target.getEntity().getData(AddonDataAttachmentTypes.SOUNDS_WAE);
                    sound = !data.isActive() && effect.getCurrAmount()>0;
                    if(sound){
                        SoundCloudEffect soundCloudEffect = AddonStandEffects.SILENT_WAY.get().create(level).withSound(effect.getInnerSound());
                        power.userStandEffects.addEffect(soundCloudEffect.withTarget(target.getEntity()));
                        effect.addAmount(effect.getInnerSound(),-1);
                        if(!level.isClientSide && stand.getUser() instanceof ServerPlayer player){
                            PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), effect.getInnerSound(),effect.getAmount(effect.getInnerSound())));
                        }
                    }
                }
            }
            if(sound) return true;
            boolean hit = super.hitEntity(target, dmgSource, level, stand);
            if(power != null) {
                power.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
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
            return hit;
        }


        @Override
        protected boolean hitBlock(ActionTarget target, Level level, StandEntity stand) {
            BlockPos pos= target.getBlockPos().immutable();
            boolean sound = false;
            StandPower power = stand.getUserPower();
            if(power != null){
                Optional<OwnSoundEffect> optional = power.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get());
                if(optional.isPresent()){
                    OwnSoundEffect effect = optional.get();
                    sound = effect.getCurrAmount() >0;
                    if(sound){
                        AtomicBoolean hasEffect = new AtomicBoolean(false);
                        power.userStandEffects.getEffectsOfType(AddonStandEffects.SILENT_WAY.get()).forEach(ewfeect ->{
                            hasEffect.set(pos.equals(ewfeect.getBlockPos()));
                        });
                        if(!hasEffect.get()){
                            SoundCloudEffect soundCloudEffect = AddonStandEffects.SILENT_WAY.get().create(level).withSound(effect.getInnerSound()).withBlock(pos);
                            power.userStandEffects.addEffect(soundCloudEffect);
                            effect.addAmount(effect.getInnerSound(),-1);
                            if(!level.isClientSide && stand.getUser() instanceof ServerPlayer player){
                                PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), effect.getInnerSound(),effect.getAmount(effect.getInnerSound())));
                            }
                        }
                    }
                }
            }
            if(!sound){
                return super.hitBlock(target, level, stand);
            }
            return true;
        }
    }
}
