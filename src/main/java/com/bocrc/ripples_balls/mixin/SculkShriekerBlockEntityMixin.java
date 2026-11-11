package com.bocrc.ripples_balls.mixin;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonStandEffects;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.bocrc.ripples_balls.network.toClient.UpdateAmountPacket;
import com.bocrc.ripples_balls.powersystem.standpower.type.DaWaeEntityStandType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SculkShriekerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.List;

import static com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil.DaSoundsWae.SHRIEKER;

@Mixin(value = SculkShriekerBlockEntity.class)
public abstract class SculkShriekerBlockEntityMixin  extends BlockEntity implements GameEventListener.Provider<VibrationSystem.Listener>, VibrationSystem {
    public SculkShriekerBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Inject(method = "Lnet/minecraft/world/level/block/entity/SculkShriekerBlockEntity;shriek(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)V",
    at = @At("TAIL"))
    private void onShriek(ServerLevel level, @Nullable Entity sourceEntity, CallbackInfo ci){
        AABB aabb = new AABB(this.getBlockPos()).inflate(5);
        List<Entity> entities = level.getEntities(null,aabb).stream().filter(Entity::isAlive).filter(entity -> entity instanceof LivingEntity).toList();
        for(Entity entity: entities){
            if(entity instanceof LivingEntity user){
                StandPower standPower = StandPower.get(user);
                if(standPower != null && standPower.getPowerType() instanceof DaWaeEntityStandType){
                    standPower.userStandEffects.getEffectOfType(AddonStandEffects.OWN_SOUND.get()).ifPresent(effect -> {
                        effect.addAmount(SHRIEKER,1);
                        if(!user.level().isClientSide && user instanceof ServerPlayer player){
                            PacketDistributor.sendToPlayer(player,new UpdateAmountPacket(player.getId(), SHRIEKER,effect.getAmount(SHRIEKER)));
                        }
                    });
                }
            }
        }
    }

}