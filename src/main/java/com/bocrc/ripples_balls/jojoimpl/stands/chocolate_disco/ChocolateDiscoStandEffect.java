package com.bocrc.ripples_balls.jojoimpl.stands.chocolate_disco;

import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.entityattachment.syncheddata.SyncedDataHolderExtended;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ChocolateDiscoStandEffect extends StandEffectInstance implements SyncedDataHolderExtended {
    public static final EntityDataAccessor<Integer> SELECTED_LETTER = SynchedEntityData.defineId(ChocolateDiscoStandEffect.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> SELECTED_NUMBER = SynchedEntityData.defineId(ChocolateDiscoStandEffect.class, EntityDataSerializers.INT);

    private Vec3 gridOrigin;

    public ChocolateDiscoStandEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
        this.removeOnStandChanged = true;
        this.removeOnUserDeath = true;
    }

    @Override
    public void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SELECTED_LETTER, 0);
        builder.define(SELECTED_NUMBER, 0);
    }

    @Override
    public <T> void onSyncedDataUpdated(T oldValue, T newValue, EntityDataAccessor<T> dataAccessor) {}

    public int getSelectedLetter() {
        return synchedData.get(SELECTED_LETTER);
    }

    public void setSelectedLetter(int index) {
        synchedData.set(SELECTED_LETTER, index);
    }

    public int getSelectedNumber() {
        return synchedData.get(SELECTED_NUMBER);
    }

    public void setSelectedNumber(int index) {
        synchedData.set(SELECTED_NUMBER, index);
    }

    @Override
    protected void start() {
        if (getEntity() != null) {
            this.gridOrigin = getEntity().position();
        }
    }

    @Override
    protected void tick() {
        if (level.isClientSide()) return;
        if (gridOrigin == null && getEntity() != null) {
            gridOrigin = getEntity().position();
        }
        if (gridOrigin == null) return;

        AABB gridBox = new AABB(
                gridOrigin.x - 5.5, gridOrigin.y - 1.0, gridOrigin.z - 5.5,
                gridOrigin.x + 9.5, gridOrigin.y + 10.0, gridOrigin.z + 5.5
        );

        List<Projectile> projectiles = level.getEntitiesOfClass(Projectile.class, gridBox);
        for (Projectile projectile : projectiles) {
            if (projectile.getOwner() == getEntity()) continue;

            int letter = getSelectedLetter();
            int number = getSelectedNumber();

            double targetX = ((int) gridOrigin.x) + 1.5 + (letter - 1);
            double targetY = gridOrigin.y + 4.0;
            double targetZ = ((int) gridOrigin.z) + 0.5 + (number - 5);

            if (userPower != null && userPower.getStamina() >= 40) {
                projectile.setPos(targetX, targetY, targetZ);
                projectile.setDeltaMovement(0, -1.2, 0);
                projectile.hurtMarked = true;

                userPower.consumeStamina(40);
                userPower.addExp(0.05f);

                level.playSound(null, BlockPos.containing(targetX, targetY, targetZ), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 1.5f, 1.2f);
                level.playSound(null, getEntity().blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 1.0f, 1.0f);
            }
        }
    }

    @Override
    protected void stop() {
        this.gridOrigin = null;
    }

    public Vec3 getGridOrigin() { return gridOrigin; }
}