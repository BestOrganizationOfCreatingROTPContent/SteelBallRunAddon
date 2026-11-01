package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.SoundInfo;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojo.subsystems.target.ActionTarget;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityBarrageAbility;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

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
        protected void hitEntity(ActionTarget target, Level level, StandEntity stand) {
            boolean sound = false;
            StandPower power = stand.getUserPower();
            if(power != null){
                Optional<OwnSoundEffect> optional = power.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get());
                if(optional.isPresent()){
                    OwnSoundEffect effect = optional.get();
                    SoundInfo data = target.getEntity().getData(AddonDataAttachmentTypes.SOUNDS_WAE);
                    sound = effect.getInnerSound() != DaSilentUtil.DaSoundsWae.NONE && !data.isActive();
                    if(sound){
                        SoundCloudEffect soundCloudEffect = AddonStandEffects.SILENT_WAY.get().create(level).withSound(effect.getInnerSound());
                        power.userStandEffects.addEffect(soundCloudEffect.withTarget(target.getEntity()));
                    }
                }
            }
            if(!sound) super.hitEntity(target, level, stand);
        }


        @Override
        protected void hitBlock(ActionTarget target, Level level, StandEntity stand) {
            BlockPos pos= target.getBlockPos().immutable();
            boolean sound = false;
            StandPower power = stand.getUserPower();
            if(power != null){
                Optional<OwnSoundEffect> optional = power.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get());
                if(optional.isPresent()){
                    OwnSoundEffect effect = optional.get();
                    sound = effect.getInnerSound() != DaSilentUtil.DaSoundsWae.NONE;
                    if(sound){
                        AtomicBoolean hasEffect = new AtomicBoolean(false);
                        power.userStandEffects.getEffectsOfType(AddonStandEffects.SILENT_WAY.get()).forEach(ewfeect ->{
                            hasEffect.set(pos.equals(ewfeect.getBlockPos()));
                        });
                        if(!hasEffect.get()){
                            SoundCloudEffect soundCloudEffect = AddonStandEffects.SILENT_WAY.get().create(level).withSound(effect.getInnerSound()).withBlock(pos);
                            power.userStandEffects.addEffect(soundCloudEffect);
                        }
                    }
                }
            }
            if(!sound){
                super.hitBlock(target, level, stand);
            }


        }
    }
}