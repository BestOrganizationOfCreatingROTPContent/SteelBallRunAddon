package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.SoundStorage;
import com.bocrc.ripples_balls.powersystem.standpower.type.DaWaeEntityStandType;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;

public class OwnSoundEffect extends StandEffectInstance {
    private DaSilentUtil.DaSoundsWae innerSound;
    Set<SoundStorage> storages = new HashSet<>();
    public OwnSoundEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
    }

    @Override
    protected void start() {
        this.innerSound = DaSilentUtil.DaSoundsWae.NONE;
        for (DaSilentUtil.DaSoundsWae value : DaSilentUtil.DaSoundsWae.values()) {
            storages.add(new SoundStorage(value,0));
        }

    }

    @Override
    protected void tick() {
        if(userPower != null){
            if(!(userPower.getPowerType() instanceof DaWaeEntityStandType)){
                this.remove();
            }
        }
        storages.forEach(soundStorage -> {
            if(soundStorage.getSoundsWae() == DaSilentUtil.DaSoundsWae.NONE){
                soundStorage.setAmount(0);
            }
            if(soundStorage.getAmount() > 0){
                RipplesAddon.getLogger().debug("SOUNDSTORAGE {}",soundStorage);
            }
        });
    }

    public Set<SoundStorage> getStorages() {
        return storages;
    }

    public SoundStorage getSoundOfType(DaSilentUtil.DaSoundsWae soundsWae){
        for (SoundStorage soundStorage: storages){
            if(soundStorage.getSoundsWae() == soundsWae){
                return soundStorage;
            }
        }
        return new SoundStorage(soundsWae,0);
    }

    public int getAmount(DaSilentUtil.DaSoundsWae soundsWae){
        return getSoundOfType(soundsWae).getAmount();
    }

    public void addAmount(DaSilentUtil.DaSoundsWae soundsWae, int amount){
        getSoundOfType(soundsWae).addAmount(amount);
    }

    public void setAmount(DaSilentUtil.DaSoundsWae soundsWae, int amount){
        getSoundOfType(soundsWae).setAmount(amount);
    }

    public int getCurrAmount(){
        return getAmount(innerSound);
    }

    @Override
    protected void stop() {
    }

    public void setInnerSound(DaSilentUtil.DaSoundsWae innerSound) {
        this.innerSound = innerSound;
    }

    public DaSilentUtil.DaSoundsWae getInnerSound() {
        return innerSound;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        this.innerSound = DaSilentUtil.DaSoundsWae.valueOf(nbt.getString("sound"));
        for (DaSilentUtil.DaSoundsWae soundsWae: DaSilentUtil.DaSoundsWae.values()){
            if(nbt.contains(soundsWae.name())){
                storages.add(new SoundStorage(soundsWae,nbt.getInt(soundsWae.name())));
            }
        }
    }

    @Override
    protected void writeAdditionalSaveData(CompoundTag nbt) {
        super.writeAdditionalSaveData(nbt);
        nbt.putString("sound",innerSound.name());
    }

    @Override
    public void readAdditionalPacketData(FriendlyByteBuf buf, boolean clientIsUser) {
        super.readAdditionalPacketData(buf, clientIsUser);
        this.innerSound = buf.readEnum(DaSilentUtil.DaSoundsWae.class);
        for(int i =0;i<buf.readInt();i++){
            storages.add(new SoundStorage(buf.readEnum(DaSilentUtil.DaSoundsWae.class),buf.readInt()));
        }
    }

    @Override
    public void writeAdditionalPacketData(FriendlyByteBuf buf, boolean sendingToUser) {
        super.writeAdditionalPacketData(buf, sendingToUser);
        buf.writeEnum(this.innerSound);
        buf.writeInt(storages.size());
        for (SoundStorage storage:storages) {
            buf.writeEnum(storage.getSoundsWae());
            buf.writeInt(storage.getAmount());
        }
    }
}