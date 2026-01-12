package com.bocrc.ripples_balls.jojoimpl.stands.cream_starter.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class CreamStarterData {
    protected Optional<UUID> user;
    protected int meat;
    protected boolean healing;
    protected ItemStack effect;
    protected int meatEffect;
    protected int healingTicks;

    public CreamStarterData(){
        this(Optional.empty(),0,false,new ItemStack( Items.STRUCTURE_VOID),0,0);
    }

    public CreamStarterData(Optional<UUID> user, int meat, boolean healing, ItemStack effect, int meatEffect, int healingTicks){
        this.user = user;
        this.meat = meat;
        this.healing = healing;
        this.effect = effect;
        this.meatEffect = meatEffect;
        this.healingTicks = healingTicks;
    }

    public Optional<UUID> getUser() {
        return user;
    }

    public void setUser(Optional<UUID> user) {
        this.user = user;
    }

    public int getMeat() {
        return meat;
    }

    public void setMeat(int meat) {
        this.meat = meat;
    }

    public void setHealing(boolean healing) {
        this.healing = healing;
    }

    public boolean isHealing() {
        return healing;
    }

    public void setEffect(ItemStack effect) {
        this.effect = effect;
    }

    public ItemStack getEffect() {
        return effect;
    }

    public int getMeatEffect() {
        return meatEffect;
    }

    public void setMeatEffect(int meatEffect) {
        this.meatEffect = meatEffect;
    }
    public void setHealingTicks(int healingTicks) {
        this.healingTicks = healingTicks;
    }
    public int getHealingTicks() {
        return healingTicks;
    }

    public static final Codec<CreamStarterData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.optionalFieldOf("owner").xmap(
                            strOpt -> strOpt.flatMap(s -> {
                                try {
                                    return Optional.of(UUID.fromString(s));
                                } catch (IllegalArgumentException e) {
                                    return Optional.empty();
                                }
                            }),
                            uuidOpt -> uuidOpt.map(UUID::toString)
                    ).forGetter(CreamStarterData::getUser),
                    Codec.INT.optionalFieldOf("meat", 0).forGetter(CreamStarterData::getMeat),
                    Codec.BOOL.optionalFieldOf("healing",false).forGetter(CreamStarterData::isHealing),
                    ItemStack.CODEC.optionalFieldOf("effect",new ItemStack( Items.STRUCTURE_VOID)).forGetter(CreamStarterData::getEffect),
                    Codec.INT.optionalFieldOf("meatEffect",0).forGetter(CreamStarterData::getMeatEffect),
                    Codec.INT.optionalFieldOf("healingTicks",0).forGetter(CreamStarterData::getMeatEffect)
            ).apply(instance,CreamStarterData::new)
    );


    public static final StreamCodec<RegistryFriendlyByteBuf, CreamStarterData> STREAM_CODEC = StreamCodec.of(
            CreamStarterData::encode,
            CreamStarterData::decode
    );


    @Override
    public String toString() {
        return "CreamData{user="+user+", meat="+meat+", healing="+healing+" effect ("+effect.toString()+") meatEffect "+meatEffect+" healigT "+healingTicks+ "}";
    }

    @Override
    public boolean equals(Object obj){
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CreamStarterData that = (CreamStarterData) obj;
        return that.user == this.user && that.meat == this.meat && that.healing == this.healing && that.effect == this.effect && that.meatEffect == this.meatEffect && this.healingTicks == that.healingTicks;
    }

    @Override
    public int hashCode(){
        return Objects.hash(user,meat,healing,effect,meatEffect,healingTicks);
    }

    private static void encode(RegistryFriendlyByteBuf buf, CreamStarterData data){
        buf.writeBoolean(data.getUser().isPresent());
        if(data.getUser().isPresent()){
            buf.writeUUID(data.getUser().get());
        }
        buf.writeInt(data.getMeat());
        buf.writeBoolean(data.isHealing());
        buf.writeBoolean(!data.getEffect().isEmpty());
        if(!data.getEffect().isEmpty()){
            ItemStack.STREAM_CODEC.encode(buf,data.getEffect());
        }
        buf.writeInt(data.getMeatEffect());
        buf.writeInt(data.getHealingTicks());

    }

    private static CreamStarterData decode(RegistryFriendlyByteBuf buf){
        Optional<UUID> user = Optional.empty();
        if(buf.readBoolean()){
            user = Optional.of(buf.readUUID());
        }
        int meat = buf.readInt();
        boolean heal = buf.readBoolean();
        ItemStack effect = ItemStack.EMPTY;
        if(buf.readBoolean()){
            effect = ItemStack.STREAM_CODEC.decode(buf);
        }
        return new CreamStarterData(user,meat,heal,effect,buf.readInt(), buf.readInt());
    }
}
