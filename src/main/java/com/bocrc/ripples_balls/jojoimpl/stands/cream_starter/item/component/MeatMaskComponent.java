package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.Objects;

public class MeatMaskComponent {
    protected String  entity;
    boolean isHostile;

    public MeatMaskComponent(String location, boolean isHostile){
        this.entity = location;
        this.isHostile = isHostile;
    }



    public MeatMaskComponent(){
        this("", false);
    }

    public void setEntity(String entity) {
        this.entity = entity;
    }

    public String getEntity() {
        return entity;
    }

    public void setHostile(boolean hostile) {
        isHostile = hostile;
    }

    public boolean isHostile() {
        return isHostile;
    }

    public static final Codec<MeatMaskComponent> CODEC =  RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("entity","").forGetter(MeatMaskComponent::getEntity),
                    Codec.BOOL.optionalFieldOf("isHostile", false).forGetter(MeatMaskComponent::isHostile)
            ).apply(instance,MeatMaskComponent::new)
    );


    public static final StreamCodec<RegistryFriendlyByteBuf, MeatMaskComponent> STREAM_CODEC = StreamCodec.of(
            MeatMaskComponent::encode,
            MeatMaskComponent::decode
    );

    @Override
    public String toString() {
        return "MeatMaskComponent{" +
                "entity=" + entity +
                ", isHostile=" + isHostile +
                '}';
    }

    private static void encode(RegistryFriendlyByteBuf buf, MeatMaskComponent data){
        buf.writeUtf(data.getEntity());
        buf.writeBoolean(data.isHostile());
    }

    private static MeatMaskComponent decode(RegistryFriendlyByteBuf buf){
        return new MeatMaskComponent(buf.readUtf(),buf.readBoolean());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MeatMaskComponent that = (MeatMaskComponent) o;
        return isHostile == that.isHostile && Objects.equals(entity, that.entity);
    }



    @Override
    public int hashCode() {
        return Objects.hash(entity, isHostile);
    }
}
