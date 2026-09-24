package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.Objects;
import java.util.UUID;

// TODO перепись системы для нормальной синхронизации с клиентом через системы моджангов
public class ItemSpinCharge {
    private UUID id;
    private final float maxSpinCharge;
    private float spinCharge;
    private float rotationDegrees;
    private boolean goldenRectangle;
    private boolean isThrowerOnHorse;

    public ItemSpinCharge(UUID id, float maxSpinCharge, float spinCharge, float rotationDegrees, boolean goldenRectangle, boolean isThrowerOnHorse){
        this.id = id;
        this.maxSpinCharge = maxSpinCharge;
        this.spinCharge = spinCharge;
        this.rotationDegrees = rotationDegrees;
        this.goldenRectangle = goldenRectangle;
        this.isThrowerOnHorse = isThrowerOnHorse;
    }

    public ItemSpinCharge() {
        this.id = UUID.randomUUID();
        this.maxSpinCharge = 10;
        this.spinCharge = 0;
        this.rotationDegrees = 0;
        this.goldenRectangle = false;
        this.isThrowerOnHorse = false;
    }

    public float getSpinCharge() {
        return spinCharge;
    }
    public float getRotationDegrees(){
        return rotationDegrees;
    }
    public float getMaxSpinCharge(){
        return maxSpinCharge;
    }

    public void setSpinCharge(float charge){
        this.spinCharge = charge;
    }

    public void consumeSpinCharge(float charge){
        setSpinCharge(Math.max(0, spinCharge - charge));
    }

    public boolean canCharge(){
        return getSpinCharge() < getMaxSpinCharge();
    }

    public void updateRotation() {
        rotationDegrees += spinCharge;
        if (rotationDegrees > 360 || rotationDegrees < -360){
            rotationDegrees = rotationDegrees % 360;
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
        buf.writeFloat(data.rotationDegrees);
        buf.writeBoolean(data.goldenRectangle);
        buf.writeBoolean(data.isThrowerOnHorse);
    }

    private static ItemSpinCharge decode(FriendlyByteBuf buf) {
        UUID id = buf.readUUID();
        float maxSpinCharge = buf.readFloat();
        float spinCharge = buf.readFloat();
        float rotationDegrees = buf.readFloat();
        boolean goldenRectangle = buf.readBoolean();
        boolean isThrowerOnHorse = buf.readBoolean();
        return new ItemSpinCharge(id, maxSpinCharge, spinCharge, rotationDegrees, goldenRectangle, isThrowerOnHorse);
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
                    Codec.BOOL.optionalFieldOf("isThrowerOnHorse", false).forGetter(ItemSpinCharge::isThrowerOnHorse)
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
}
