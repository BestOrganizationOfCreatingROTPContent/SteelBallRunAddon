package com.bocrc.ripples_balls.jojoimpl.spin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.Objects;

public class ItemSpinCharge {

    private final float maxSpinCharge;
    private float spinCharge;
    private float rotationDegrees;

    public ItemSpinCharge(float maxSpinCharge, float spinCharge, float rotationDegrees){
        this.maxSpinCharge = maxSpinCharge;
        this.spinCharge = spinCharge;
        this.rotationDegrees = rotationDegrees;
    }

    public ItemSpinCharge(){
        this.maxSpinCharge = 50;
        this.spinCharge = 0;
        this.rotationDegrees = 0;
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
        this.spinCharge -= charge;
    }

    public boolean canCharge(){
        return getSpinCharge() < getMaxSpinCharge();
    }

    public void updateRotation(){
        rotationDegrees += spinCharge;
        if (rotationDegrees > 360 || rotationDegrees < -360){
            rotationDegrees = rotationDegrees % 360;
        }
    }

    private static void encode(FriendlyByteBuf buf, ItemSpinCharge data) {
        buf.writeFloat(data.maxSpinCharge);
        buf.writeFloat(data.spinCharge);
        buf.writeFloat(data.rotationDegrees);
    }

    private static ItemSpinCharge decode(FriendlyByteBuf buf) {
        float maxSpinCharge = buf.readFloat();
        float spinCharge = buf.readFloat();
        float rotationDegrees = buf.readFloat();
        return new ItemSpinCharge(maxSpinCharge, spinCharge, rotationDegrees);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ItemSpinCharge that = (ItemSpinCharge) obj;
        return spinCharge == that.spinCharge && rotationDegrees == that.rotationDegrees;
    }

    @Override
    public int hashCode() {
        return Objects.hash(spinCharge, rotationDegrees);
    }

    public static final Codec<ItemSpinCharge> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.FLOAT.optionalFieldOf("maxSpinCharge", 50.0F).forGetter(ItemSpinCharge::getMaxSpinCharge),
                    Codec.FLOAT.optionalFieldOf("spinCharge", 0.0F).forGetter(ItemSpinCharge::getSpinCharge),
                    Codec.FLOAT.optionalFieldOf("rotationDegrees", 0.0F).forGetter(ItemSpinCharge::getRotationDegrees)
            ).apply(instance, ItemSpinCharge::new)
    );

    public static final StreamCodec<FriendlyByteBuf, ItemSpinCharge> STREAM_CODEC = StreamCodec.of(
            ItemSpinCharge::encode,
            ItemSpinCharge::decode
    );

}
