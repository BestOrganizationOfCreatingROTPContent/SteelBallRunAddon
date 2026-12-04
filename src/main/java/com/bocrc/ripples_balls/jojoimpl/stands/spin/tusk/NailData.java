package com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk;

import com.bocrc.ripples_balls.jojoimpl.stands.spin.tusk.entity.NailProjectile;
import com.bocrc.ripples_balls.network.toClient.NailSyncPacket;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.type.TuskPowerType;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.entityattachment.SynchronizablePlayerData;
import com.github.standobyte.jojo.entityattachment.TickingEntityData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.network.PacketDistributor;

public class NailData implements INBTSerializable<CompoundTag>, TickingEntityData, SynchronizablePlayerData {
    private LivingEntity thisLivingEntity;

    private final Nail[] nails = new Nail[10];

    public static int[] NAIL_RECHARGE_TIME = { 60, 180, 260, 380 };
    public static int GOLDEN_NAIL_RECHARGE_TIME = 200;
    public boolean lastShotFromOffHand;
    public static int NAIL_MAX_SPIN_CHARGE = 25;

    public NailData(LivingEntity entity){
        thisLivingEntity = entity;
        addSynchronization(entity);
        addTicking(entity);
        for (int i = 0; i < nails.length; i++) {
            nails[i] = new Nail(0, 0, false);
        }
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        ListTag nailsTag = new ListTag();
        for (Nail nail: nails){
            nailsTag.add(nail.toNBT());
        }
        tag.put("Nails", nailsTag);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        ListTag nailsTag = (ListTag) nbt.get("Nails");
        int index = 0;
        for (Tag nailTag : nailsTag.stream().toList()){
            CompoundTag nailCompoundTag = (CompoundTag) nailTag;
            if (index >= nails.length) break;
            nails[index++] = new Nail(nailCompoundTag.getInt("TicksUntilRegrowth"), nailCompoundTag.getInt("SpinCharge"), nailCompoundTag.getBoolean("IsGoldenRectangle"));
        }
    }

    @Override
    public void syncToPlayer(ServerPlayer entityAsPlayer) {

    }

    @Override
    public void onPlayerClone(Player newPlayer, boolean wasDeath) {

    }

    @Override
    public void syncToTracking(ServerPlayer trackingPlayer) {

    }

    public Nail[] getNails(){
        return nails;
    }

    @Override
    public void tick() {
        boolean hasSpin = TuskPowerType.hasSpin(thisLivingEntity);
        for (Nail nail : nails) {
            if (nail == null) nail = new Nail(0, 0, false);
            nail.tick();
            if (!hasSpin) {
                nail.setSpinCharge(0);
            }
        }
    }

    public boolean hasNailToShoot() {
        for (Nail nail : nails) {
            if (nail.readyToShoot()) {
                return true;
            }
        }
        return false;
    }

    public boolean hasPlainNailToShoot() {
        for (Nail nail : nails) {
            if (nail.readyToShoot() && !nail.isGoldenRectangle()) {
                return true;
            }
        }
        return false;
    }

    public int goldenNails() {
        int goldenOnes = 0;
        for (Nail nail : nails) {
            if (nail.readyToShoot() && nail.isGoldenRectangle())
                goldenOnes++;
        }
        return goldenOnes;
    }

    public int chargeNextWithGoldenRatio(int count) {
        int charged = 0;
        for (Nail nail : nails) {
            if (charged >= count) break;
            if (nail.readyToShoot() && !nail.isGoldenRectangle()) {
                nail.setGoldenRectangle(true);
                charged++;
            }
        }
        return charged;
    }

    public boolean hasNailOnHand(boolean offHand) {
        for (int i = offHand ? 5 : 0; i < (offHand ? 10 : 5); i++) {
            if (nails[i].readyToShoot()) {
                return true;
            }
        }
        return false;
    }

    public NailProjectile nailToShoot() {
        for (int i = 0; i < nails.length; i++) {
            Nail nail = nails[i];
            if (nail != null && nail.readyToShoot() && (goldenNails() == 0 || nail.isGoldenRectangle())) {
                NailProjectile nailProjectile = new NailProjectile(thisLivingEntity, thisLivingEntity.level(), nail);
                int act = Mth.clamp(ActDataStandEffect.currentAct(StandPower.get(thisLivingEntity)), 0, NAIL_RECHARGE_TIME.length - 1);
                nail.setTicksUntilRegrowth(nail.isGoldenRectangle() ? GOLDEN_NAIL_RECHARGE_TIME : NAIL_RECHARGE_TIME[act]);
                lastShotFromOffHand = i >= 5;
                nail.setSpinCharge(0);
                nail.setGoldenRectangle(false);
                if (!thisLivingEntity.level().isClientSide()) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(thisLivingEntity,
                            new NailSyncPacket(thisLivingEntity.getId(), serializeNBT(thisLivingEntity.registryAccess()), lastShotFromOffHand));
                }
                return nailProjectile;
            }
        }
        return null;
    }

    public NailProjectile nailFromHand(boolean offHand) {
        int goldenOnes = 0;
        for (int i = offHand? 5: 0; i < (offHand? 10: 5); i++) {
            if (nails[i].readyToShoot() && nails[i].isGoldenRectangle()) goldenOnes++;
        }

        for (int i = offHand? 5: 0; i < (offHand? 10: 5); i++) {
            Nail nail = nails[i];
            if (nail != null && nail.readyToShoot() && (goldenOnes == 0 || nail.isGoldenRectangle())) {
                NailProjectile nailProjectile = new NailProjectile(thisLivingEntity, thisLivingEntity.level(), nail);
                int act = Mth.clamp(ActDataStandEffect.currentAct(StandPower.get(thisLivingEntity)), 0, NAIL_RECHARGE_TIME.length - 1);
                nail.setTicksUntilRegrowth(nail.isGoldenRectangle()? GOLDEN_NAIL_RECHARGE_TIME: NAIL_RECHARGE_TIME[act]);
                lastShotFromOffHand = offHand;
                nail.setSpinCharge(0);
                nail.setGoldenRectangle(false);
                if (!thisLivingEntity.level().isClientSide()) {
                    PacketDistributor.sendToPlayersTrackingEntityAndSelf(thisLivingEntity,
                            new NailSyncPacket(thisLivingEntity.getId(), serializeNBT(thisLivingEntity.registryAccess()), lastShotFromOffHand));
                }
                return nailProjectile;
            }
        }
        return null;
    }

    public static class Nail {
        private int ticksUntilRegrowth;
        private int spinCharge;
        private float rotationDegrees;
        private float prevRotationDegrees;
        private boolean isGoldenRectangle;

        public Nail(int ticksUntilRegrowth, int spinCharge, boolean isGoldenRectangle){
            this.ticksUntilRegrowth = ticksUntilRegrowth;
            this.spinCharge = spinCharge;
            this.rotationDegrees = 0;
            this.isGoldenRectangle = isGoldenRectangle;
        }

        private void tickRotation() {
            if (!nailIsPresent()) {
                rotationDegrees = 0;
                prevRotationDegrees = 0;
                return;
            }
            float degPerTick = 360 / (0.29167F * 20) / NAIL_MAX_SPIN_CHARGE;
            prevRotationDegrees = rotationDegrees % 360;
            rotationDegrees = prevRotationDegrees + spinCharge * degPerTick;
        }

        public boolean nailIsPresent(){
            return this.getTicksUntilRegrowth() == 0;
        }

        public float getRotationDegrees(float partialTick){
            return Mth.lerp(partialTick, prevRotationDegrees, rotationDegrees);
        }

        public int getSpinCharge() {
            return spinCharge;
        }

        public void setSpinCharge(int spinCharge) {
            this.spinCharge = spinCharge;
        }

        public void consumeSpinCharge(int charge){
            setSpinCharge(Math.max(0, spinCharge - charge));
        }

        public boolean canCharge(){
            return getSpinCharge() <= NAIL_MAX_SPIN_CHARGE;
        }

        public void setTicksUntilRegrowth(int ticksUntilRegrowth){
            this.ticksUntilRegrowth = ticksUntilRegrowth;
        }

        public int getTicksUntilRegrowth() {
            return ticksUntilRegrowth;
        }

        public boolean isGoldenRectangle() {
            return isGoldenRectangle;
        }

        public void setGoldenRectangle(boolean isGoldenRectangle) {
            this.isGoldenRectangle = isGoldenRectangle;
        }

        public void tick() {
            ticksUntilRegrowth = Math.max(0, ticksUntilRegrowth-1);
            tickRotation();
        }

        public boolean readyToShoot() {
            return ticksUntilRegrowth <= 0;
        }

        public CompoundTag toNBT() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("TicksUntilRegrowth", getTicksUntilRegrowth());
            tag.putInt("SpinCharge", getSpinCharge());
            tag.putBoolean("IsGoldenRectangle", isGoldenRectangle());
            return tag;
        }

        public void fromNBT(CompoundTag tag) {
            ticksUntilRegrowth = tag.getInt("TicksUntilRegrowth");
            spinCharge = tag.getInt("SpinCharge");
            isGoldenRectangle = tag.getBoolean("IsGoldenRectangle");
        }
    }
}
