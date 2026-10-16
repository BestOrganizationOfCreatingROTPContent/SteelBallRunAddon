package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.github.standobyte.jojo.util.objects_java.Lerp;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.UUID;

public class ItemSpinCharge {
    private UUID id;
    private final float maxSpinCharge;
    private float spinCharge;
    private final Lerp.FloatValue rotationDegrees = new Lerp.FloatValue();
    private boolean goldenRectangle;
    private boolean isThrowerOnHorse;

    private int ticksUntilSlowdown;

    public ItemSpinCharge(UUID id, float maxSpinCharge, float spinCharge, float rotationDegrees, boolean goldenRectangle, boolean isThrowerOnHorse, int ticksUntilSlowdown){
        this.id = id;
        this.maxSpinCharge = maxSpinCharge;
        this.spinCharge = spinCharge;
        this.rotationDegrees.set(rotationDegrees, false);
        this.goldenRectangle = goldenRectangle;
        this.isThrowerOnHorse = isThrowerOnHorse;
        this.ticksUntilSlowdown = ticksUntilSlowdown;
    }

    public ItemSpinCharge() {
        this.id = UUID.randomUUID();
        this.maxSpinCharge = 10;
        this.spinCharge = 0;
        this.rotationDegrees.set(0, false);
        this.goldenRectangle = false;
        this.isThrowerOnHorse = false;
        this.ticksUntilSlowdown = 100;
    }

    public float getSpinCharge() {
        return spinCharge;
    }

    public float getRotationDegrees() {
        return rotationDegrees.get();
    }

    public float getRotationDegrees(float partialTick) {
        return rotationDegrees.lerp(partialTick);
    }

    public float getMaxSpinCharge(){
        return maxSpinCharge;
    }

    public void setSpinCharge(float charge){
        this.spinCharge = Math.min(getMaxSpinCharge(), charge);
    }

    public void consumeSpinCharge(float charge) {
        if (charge < 0) {
            if (!canCharge()) return;
            ticksUntilSlowdown = 100;
        }
        setSpinCharge(Math.max(0, spinCharge - charge));
    }

    public boolean canCharge() {
        return getSpinCharge() < getMaxSpinCharge();
    }

    public void updateRotation() {
        rotationDegrees.set((rotationDegrees.get() + spinCharge * 2), true);
        if (spinCharge == 0) {
            rotationDegrees.set(0, false);
        }
    }

    public static void tick(ItemStack stack) {
        ItemSpinCharge spinCharge = stack.get(AddonItemComponents.SPIN_CHARGE.get());
        if (spinCharge != null) {
            spinCharge.updateRotation();
            spinCharge.ticksUntilSlowdown = Math.max(0, spinCharge.ticksUntilSlowdown - 1);
            if (spinCharge.ticksUntilSlowdown == 0) {
                spinCharge.consumeSpinCharge(0.5f);
                if (spinCharge.getSpinCharge() == 0 && !(stack.getItem() instanceof SteelBallItem)) stack.remove(AddonItemComponents.SPIN_CHARGE.get());
            }
        }
    }


    public void setId(UUID id){
        this.id = id;
    }
    public UUID getId(){
        return id;
    }

    private static void encode(FriendlyByteBuf buf, ItemSpinCharge data) {
        buf.writeUUID(data.id);
        buf.writeFloat(data.maxSpinCharge);
        buf.writeFloat(data.spinCharge);
        buf.writeFloat(data.rotationDegrees.get());
        buf.writeBoolean(data.goldenRectangle);
        buf.writeBoolean(data.isThrowerOnHorse);
        buf.writeInt(data.ticksUntilSlowdown);
    }

    private static ItemSpinCharge decode(FriendlyByteBuf buf) {
        UUID id = buf.readUUID();
        float maxSpinCharge = buf.readFloat();
        float spinCharge = buf.readFloat();
        float rotationDegrees = buf.readFloat();
        boolean goldenRectangle = buf.readBoolean();
        boolean isThrowerOnHorse = buf.readBoolean();
        int ticksUntilSlowdown = buf.readInt();
        return new ItemSpinCharge(id, maxSpinCharge, spinCharge, rotationDegrees, goldenRectangle, isThrowerOnHorse, ticksUntilSlowdown);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ItemSpinCharge that = (ItemSpinCharge) obj;
        if (that.getId().equals(this.getId())) that.setId(UUID.randomUUID());
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static final Codec<ItemSpinCharge> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    UUIDUtil.CODEC.optionalFieldOf("id", UUID.randomUUID()).forGetter(ItemSpinCharge::getId),
                    Codec.FLOAT.optionalFieldOf("maxSpinCharge", 10.0F).forGetter(ItemSpinCharge::getMaxSpinCharge),
                    Codec.FLOAT.optionalFieldOf("spinCharge", 0.0F).forGetter(ItemSpinCharge::getSpinCharge),
                    Codec.FLOAT.optionalFieldOf("rotationDegrees", 0.0F).forGetter(ItemSpinCharge::getRotationDegrees),
                    Codec.BOOL.optionalFieldOf("goldenRectangle", false).forGetter(ItemSpinCharge::isGoldenRectangle),
                    Codec.BOOL.optionalFieldOf("isThrowerOnHorse", false).forGetter(ItemSpinCharge::isThrowerOnHorse),
                    Codec.INT.optionalFieldOf("ticksUntilSlowdown", 100).forGetter(ItemSpinCharge::getTicksUntilSlowdown)
            ).apply(instance, ItemSpinCharge::new)
    );

    public static final StreamCodec<FriendlyByteBuf, ItemSpinCharge> STREAM_CODEC = StreamCodec.of(
            ItemSpinCharge::encode,
            ItemSpinCharge::decode
    );

    public boolean isGoldenRectangle() {
        return goldenRectangle;
    }
    public void setGoldenRectangle(boolean goldenRectangle) {
        this.goldenRectangle = goldenRectangle;
    }
    public boolean isThrowerOnHorse() {
        return isThrowerOnHorse;
    }
    public void setThrowerOnHorse(boolean throwerOnHorse) {
        isThrowerOnHorse = throwerOnHorse;
    }
    public int getTicksUntilSlowdown() {return ticksUntilSlowdown;}
}
