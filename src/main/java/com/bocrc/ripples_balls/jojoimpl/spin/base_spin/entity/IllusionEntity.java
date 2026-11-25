package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public class IllusionEntity extends LivingEntity implements IEntityWithComplexSpawn {

    private UUID originalID = UUID.fromString("681a5650-b715-4b39-b1b5-86b399dbba69");

    public Vec3 offsetFromOriginal = Vec3.ZERO;

    public IllusionEntity(EntityType<? extends IllusionEntity> entityType, Level level) {
        super(entityType, level);
    }

    public IllusionEntity(LivingEntity original, Level level) {
        super(AddonEntityTypes.ILLUSION.get(), level);
        if (original == null) {
            this.remove(RemovalReason.DISCARDED);
            return;
        }
        this.originalID = original.getUUID();
        original.setData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_ID, this.getUUID());
        if (!level.isClientSide()) calculateNewOffset(4);

    }

    public void calculateNewOffset(int radius) {
        setOffsetFromOriginal(getOriginal(), new Vec3(
                (double)(-radius + (float)random.nextInt(radius + 1)) * (double)0.5F,
                Math.max(0, random.nextInt(radius + 1) - radius),
                (double)(-radius + (float)random.nextInt(radius + 1)) * (double)0.5F)); ;
    }

    public Entity getOriginal() {
        return originalID == null ? null : level().getEntities().get(originalID);
    }

    public void setOffsetFromOriginal(Entity original, Vec3 offset) {
        this.offsetFromOriginal = offset;
        if (original != null) {
            original.setData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_OFFSET, offsetFromOriginal);
        }
    }

    @Override
    public void tick() {
        noPhysics = true;
        if (getOriginal() == null) {
            this.remove(RemovalReason.DISCARDED);
            return;
        }
        super.tick();
        Vec3 pos = getOriginal().position().add(offsetFromOriginal);
        setPos(pos.x, pos.y, pos.z);

        //RipplesAddon.getLogger().info("{}  {} ", getOriginal().getData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_ID), getOriginal().getData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_OFFSET));
        refreshDimensions();
    }

    @Override
    public HumanoidArm getMainArm() {
        return HumanoidArm.RIGHT;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.fixed(0, 0);
//        if (getOriginal() == null) return super.getDimensions(pose);
//        return getOriginal().getDimensions(pose);
    }

    @Nullable
    public static IllusionEntity getOpticalIllusion(Level level, LivingEntity original) {
        if (original == null) return null;
        UUID illusionId = original.getData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_ID);
        Entity entity = level.getEntities().get(illusionId);
        if (entity instanceof IllusionEntity illusion) return illusion;
        return null;
    }

    @Override
    public void onRemovedFromLevel() {
        super.onRemovedFromLevel();
        if (getOriginal() != null) {
            getOriginal().setData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_ID,  UUID.fromString("681a5650-b715-4b39-b1b5-86b399dbba69"));
            if (getOriginal() instanceof Mob mob) mob.setTarget(null);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        if (compoundTag.hasUUID("OriginalID")) {
            originalID = compoundTag.getUUID("OriginalID");
        }
        if (getOriginal() != null) {
            getOriginal().setData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_ID, this.getUUID());
        }
        Vec3 offsetFromOriginal = new Vec3(
                compoundTag.getDouble("OffsetX"),
                compoundTag.getDouble("OffsetY"),
                compoundTag.getDouble("OffsetZ"));
        setOffsetFromOriginal(getOriginal(), offsetFromOriginal);

    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return List.of();
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlot equipmentSlot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItemSlot(EquipmentSlot equipmentSlot, ItemStack itemStack) {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putUUID("OriginalID", originalID);
        compoundTag.putDouble("OffsetX", offsetFromOriginal.x());
        compoundTag.putDouble("OffsetY", offsetFromOriginal.y);
        compoundTag.putDouble("OffsetZ", offsetFromOriginal.z());
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
        registryFriendlyByteBuf.writeUUID(originalID);
        registryFriendlyByteBuf.writeVec3(offsetFromOriginal);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf registryFriendlyByteBuf) {
        this.originalID = registryFriendlyByteBuf.readUUID();
        if (getOriginal() != null) {
            getOriginal().setData(AddonDataAttachmentTypes.OPTICAL_ILLUSION_ID, this.getUUID());
        }
        Vec3 offsetFromOriginal = registryFriendlyByteBuf.readVec3();
        setOffsetFromOriginal(getOriginal(), offsetFromOriginal);
    }
}
