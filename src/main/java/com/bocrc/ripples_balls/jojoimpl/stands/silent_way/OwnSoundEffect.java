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
            if (value != DaSilentUtil.DaSoundsWae.NONE) {
                storages.add(new SoundStorage(value, 0));
            }
        }
    }

    @Override
    protected void tick() {
        if(userPower != null){
            if(!(userPower.getPowerType() instanceof DaWaeEntityStandType)){
                this.remove();
            }
        }
    }

    public Set<SoundStorage> getStorages() {
        return storages;
    }

    public SoundStorage getSoundOfType(DaSilentUtil.DaSoundsWae soundsWae) {
        for (SoundStorage soundStorage : storages) {
            if (soundStorage.getSoundsWae() == soundsWae) {
                return soundStorage;
            }
        }
        SoundStorage soundStorage = new SoundStorage(soundsWae, 0);
        if (soundsWae != DaSilentUtil.DaSoundsWae.NONE) {
            storages.add(soundStorage);
        }
        return soundStorage;
    }

    public int getAmount(DaSilentUtil.DaSoundsWae soundsWae) {
        if (soundsWae == DaSilentUtil.DaSoundsWae.NONE) {
            return 0;
        }
        return getSoundOfType(soundsWae).getAmount();
    }

    public void addAmount(DaSilentUtil.DaSoundsWae soundsWae, int amount) {
        if (soundsWae == DaSilentUtil.DaSoundsWae.NONE) {
            return;
        }
        getSoundOfType(soundsWae).addAmount(amount);
    }

    public void setAmount(DaSilentUtil.DaSoundsWae soundsWae, int amount) {
        if (soundsWae == DaSilentUtil.DaSoundsWae.NONE) {
            return;
        }
        getSoundOfType(soundsWae).setAmount(amount);
    }

    public int getCurrAmount() {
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
        if (nbt.contains("sound")) {
            this.innerSound = DaSilentUtil.DaSoundsWae.valueOf(nbt.getString("sound"));
        }
        for (DaSilentUtil.DaSoundsWae soundsWae : DaSilentUtil.DaSoundsWae.values()) {
            if (soundsWae != DaSilentUtil.DaSoundsWae.NONE && nbt.contains(soundsWae.name())) {
                setAmount(soundsWae, nbt.getInt(soundsWae.name()));
            }
        }
    }

    @Override
    protected void writeAdditionalSaveData(CompoundTag nbt) {
        super.writeAdditionalSaveData(nbt);
        nbt.putString("sound", innerSound.name());
        for (SoundStorage soundStorage : storages) {
            if (soundStorage.getSoundsWae() != DaSilentUtil.DaSoundsWae.NONE) {
                nbt.putInt(soundStorage.getSoundsWae().name(), soundStorage.getAmount());
            }
        }
    }

    @Override
    public void readAdditionalPacketData(FriendlyByteBuf buf, boolean clientIsUser) {
        super.readAdditionalPacketData(buf, clientIsUser);
        this.innerSound = buf.readEnum(DaSilentUtil.DaSoundsWae.class);
        int count = buf.readInt();
        for (int i = 0; i < count; i++) {
            DaSilentUtil.DaSoundsWae sound = buf.readEnum(DaSilentUtil.DaSoundsWae.class);
            int amount = buf.readInt();
            setAmount(sound, amount);
        }
    }

    @Override
    public void writeAdditionalPacketData(FriendlyByteBuf buf, boolean sendingToUser) {
        super.writeAdditionalPacketData(buf, sendingToUser);
        buf.writeEnum(this.innerSound);
        buf.writeInt(storages.size());
        for (SoundStorage storage : storages) {
            buf.writeEnum(storage.getSoundsWae());
            buf.writeInt(storage.getAmount());
        }
    }
}