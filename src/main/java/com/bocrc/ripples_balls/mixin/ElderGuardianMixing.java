package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.network.toClient.UpdateAmountPacket;
import com.bocrc.ripples_balls.powersystem.standpower.type.DaWaeEntityStandType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

import static com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil.DaSoundsWae.ELDER_GUARDIAN;


@Mixin(value = ElderGuardian.class)
public abstract class ElderGuardianMixing extends Guardian {
    public ElderGuardianMixing(EntityType<? extends Guardian> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "Lnet/minecraft/world/entity/monster/ElderGuardian;customServerAiStep()V",at=@At("TAIL"))
    private void onAIStep(CallbackInfo ci){
        if ((this.tickCount + this.getId()) % 1200 == 0){
            MobEffectInstance mobeffectinstance = new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 6000, 2);
            List<ServerPlayer> list = MobEffectUtil.addEffectToPlayersAround((ServerLevel)this.level(), this, this.position(), 50.0, mobeffectinstance, 1200);
            list.forEach(serverPlayer -> {
                StandPower standPower = StandPower.get(serverPlayer);
                if(standPower != null && standPower.getPowerType() instanceof DaWaeEntityStandType){
                    standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                        effect.addAmount(ELDER_GUARDIAN,1);
                        PacketDistributor.sendToPlayer(serverPlayer,new UpdateAmountPacket(serverPlayer.getId(), ELDER_GUARDIAN,effect.getAmount(ELDER_GUARDIAN)));
                    });
                }
            });
        }
    }

}