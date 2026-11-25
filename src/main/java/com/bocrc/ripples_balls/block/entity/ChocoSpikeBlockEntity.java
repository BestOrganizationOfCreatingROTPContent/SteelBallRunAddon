package com.bocrc.ripples_balls.block.entity;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.block.ChocoSpikeBlock;
import com.bocrc.ripples_balls.entity.projectile.ChocoSpikeNeedleEntity;
import com.bocrc.ripples_balls.init.AddonBlockEntityTypes;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.SteelBallProjectile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ChocoSpikeBlockEntity extends BlockEntity implements GameEventListener.Provider<VibrationSystem.Listener>, VibrationSystem {
    private int needles = 12;
    private int cooldown;
    private int reload;
    private VibrationSystem.Data vibrationData = new VibrationSystem.Data();
    private final VibrationSystem.Listener listener = new VibrationSystem.Listener(this);
    private final VibrationSystem.User vibrationUser;

    public ChocoSpikeBlockEntity(BlockPos pos, BlockState state) {
        super(AddonBlockEntityTypes.CHOCO_SPIKE.get(), pos, state);
        vibrationUser = new VibrationSystem.User() {
            private final PositionSource positionSource = new BlockPositionSource(pos);

            @Override
            public int getListenerRadius() {
                return 16;
            }

            @Override
            public PositionSource getPositionSource() {
                return positionSource;
            }

            @Override
            public boolean canTriggerAvoidVibration() {
                return false;
            }

            @Override
            public boolean canReceiveVibration(ServerLevel level, BlockPos pos, Holder<GameEvent> gameEvent, GameEvent.Context context) {
                return needles > 0 && cooldown <= 0 && (context.sourceEntity() instanceof LivingEntity
                        || context.sourceEntity() instanceof SteelBallProjectile ball && ball.getSpinCharge() > 0);
            }

            @Override
            public void onReceiveVibration(ServerLevel level, BlockPos pos, Holder<GameEvent> gameEvent, @Nullable Entity entity, @Nullable Entity projectileOwner, float distance) {
            }

            @Override
            public void onDataChanged() {
                setChanged();
            }
        };
    }


    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        if (vibrationData.getCurrentVibration() == null) {
            vibrationData.getSelectionStrategy().chosenCandidate(level.getGameTime()).ifPresent(vibration -> {
                vibrationData.setCurrentVibration(vibration);
                vibrationData.setTravelTimeInTicks(vibrationUser.calculateTravelTimeInTicks(vibration.distance()));
                vibrationData.getSelectionStrategy().startOver();
                setChanged();
            });
        }

        if (vibrationData.getCurrentVibration() != null) {
            vibrationData.decrementTravelTime();
            if (vibrationData.getTravelTimeInTicks() <= 0) {
                Entity source = vibrationData.getCurrentVibration().getEntity(level).orElse(null);
                vibrationData.setCurrentVibration(null);
                setChanged();

                LivingEntity target = source instanceof LivingEntity living ? living : source == null ? null : level.getNearestEntity(LivingEntity.class,
                        TargetingConditions.forNonCombat().selector(e -> !(source instanceof SteelBallProjectile ball) || e != ball.getOwner()),
                        null, source.getX(), source.getY(), source.getZ(), source.getBoundingBox().inflate(12));

                if (target != null && TargetingConditions.forNonCombat().test(null, target) && needles > 0 && cooldown <= 0) {
                    Vec3 to = target.getEyePosition().add(target.getKnownMovement().scale(target.getEyePosition().distanceTo(Vec3.atBottomCenterOf(pos)) / 2.0D));
                    Vec3 from = Vec3.atBottomCenterOf(pos).add(0, 0.6, 0).add(to.subtract(Vec3.atBottomCenterOf(pos).add(0, 0.6, 0)).normalize().scale(0.6F));
                    for (int i = 0; i < Math.min(needles, 3); i++) {
                        ChocoSpikeNeedleEntity needle = new ChocoSpikeNeedleEntity(AddonEntityTypes.CHOCO_SPIKE_NEEDLE.get(), level);
                        needle.setPos(from);
                        needle.shoot(to.x - from.x, to.y - from.y, to.z - from.z, 2.0F, i == 0 ? 0.5F : 3f);
                        level.addFreshEntity(needle);
                    }
                    needles -= Math.min(needles, 3);
                    cooldown = 8;
                    reload = 1200;
                    level.playSound(null, pos, SoundEvents.ARROW_SHOOT, SoundSource.BLOCKS, 0.5F, 1.8F);
                    if (getBlockState().getValue(ChocoSpikeBlock.ARMED) != needles > 0) {
                        level.setBlock(pos, getBlockState().setValue(ChocoSpikeBlock.ARMED, needles > 0), Block.UPDATE_ALL);
                    }
                    setChanged();
                }
            }
        }

        if (cooldown > 0) cooldown--;
        if (reload > 0 && --reload == 0) {
            needles = 12;
            if (!getBlockState().getValue(ChocoSpikeBlock.ARMED)) {
                level.setBlock(pos, getBlockState().setValue(ChocoSpikeBlock.ARMED, true), Block.UPDATE_ALL);
            }
            setChanged();
        }
    }


    @Override
    public VibrationSystem.Data getVibrationData() {
        return vibrationData;
    }

    @Override
    public VibrationSystem.User getVibrationUser() {
        return vibrationUser;
    }

    @Override
    public VibrationSystem.Listener getListener() {
        return listener;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        needles = tag.contains("Needles") ? tag.getInt("Needles") : 12;
        reload = tag.getInt("Reload");
        if (tag.contains("listener", 10)) {
            VibrationSystem.Data.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.getCompound("listener")).resultOrPartial(RipplesAddon.LOGGER::error).ifPresent(data -> vibrationData = data);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Needles", needles);
        tag.putInt("Reload", reload);
        VibrationSystem.Data.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), vibrationData).resultOrPartial(RipplesAddon.LOGGER::error).ifPresent(data -> tag.put("listener", data));
    }

}
