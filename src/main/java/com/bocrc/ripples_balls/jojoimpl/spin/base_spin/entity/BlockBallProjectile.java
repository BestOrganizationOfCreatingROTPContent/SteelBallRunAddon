package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.github.standobyte.jojo.customobjects.entity_projectile.BlockShardEntity;
import com.github.standobyte.jojo.customobjects.entity_projectile.ModdedProjectileEntity;
import com.github.standobyte.jojo.util.functions.DamageUtil;
import com.github.standobyte.jojo.util.functions_network.NetworkUtil;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

public class BlockBallProjectile extends ModdedProjectileEntity {
    public float rotationDegrees = 0;
    public float rotationDegreesO = 0;
    protected Block block;
    protected ResourceLocation blockTex = null;



    public BlockBallProjectile(LivingEntity shooter, Level level) {
        super(AddonEntityTypes.BLOCK_BALL.get(), shooter, level);
    }
    public void updateRotation() {
        if (rotationDegrees > 360 || rotationDegrees < -360){
            rotationDegrees = rotationDegrees % 360;
        }
        rotationDegreesO = rotationDegrees;
        rotationDegrees += 25;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) updateRotation();
    }

    public BlockBallProjectile(EntityType<? extends BlockBallProjectile> type, Level level) {
        super(type, level);
    }

    public void setBlock(Block block) {
        this.block = block;
    }

    public Block getBlock() {
        return block;
    }

    public ResourceLocation getBlockTex() {
        return blockTex;
    }

    public void setBlockTex(ResourceLocation texture) {
        this.blockTex = texture;
    }

    @Override
    protected boolean hurtTarget(Entity target, LivingEntity owner) {
        if (block == Blocks.MAGMA_BLOCK) {
            return DamageUtil.dealDamageAndSetOnFire(target,
                    entity -> super.hurtTarget(target, owner), 80, true);
        }
        boolean hurt = super.hurtTarget(target, owner);

        if (hurt) {
            if (block == Blocks.NOTE_BLOCK) {
                NoteBlockInstrument[] instruments = NoteBlockInstrument.values();
                NoteBlockInstrument instrument = instruments[random.nextInt(instruments.length)];
                target.playSound(instrument.getSoundEvent().value(),
                        5.0F, (float) Math.pow(2.0D, (double) (random.nextInt(24) - 12) / 12.0D));
            }

            else if (target instanceof LivingEntity targetLiving) {
                if (block != null && block.builtInRegistryHolder().is(BlockTags.ICE)) {
                    int duration = 60;
                    int amplifier;
                    if (block == Blocks.BLUE_ICE)			amplifier = 2;
                    else if (block == Blocks.PACKED_ICE)	amplifier = 1;
                    else 									amplifier = 0;
                    // TODO freeze effect
//					targetLiving.addEffect(new MobEffectInstance(ModStatusEffects.FREEZE.get(), duration, amplifier, false, false, true));
                }
            }

        }
        return hurt;
    }

    @Override
    protected boolean hasGravity() {
        return true;
    }

    @Override
    protected boolean constVelocity() {
        return false;
    }

    @Override
    protected double getGravityAcceleration() {
        return 0.015;
    }

    @Override
    public int ticksLifespan() {
        return 6000;
    }
    @Override
    protected float getBaseDamage() {
        return 2;
    }
    @Override
    protected float getMaxHardnessBreakable() {
        return 0;
    }
    @Override
    public boolean standDamage() {
        return false;
    }

    public static final Codec<Block> BLOCK_CODEC = BuiltInRegistries.BLOCK.byNameCodec();
    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        if (block != null) BLOCK_CODEC.encode(block, NbtOps.INSTANCE, nbt);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        block = BLOCK_CODEC.decode(NbtOps.INSTANCE, nbt).mapOrElse(Pair::getFirst, __ -> null);
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        super.writeSpawnData(buffer);
        NetworkUtil.writeOptionally(block, buffer, NetworkUtil.registryCodec(Registries.BLOCK));
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
        super.readSpawnData(additionalData);
        NetworkUtil.readOptional(additionalData, NetworkUtil.registryCodec(Registries.BLOCK)).ifPresent(this::setBlock);
    }
}
