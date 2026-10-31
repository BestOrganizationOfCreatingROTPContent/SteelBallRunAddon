package com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core;

import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.DaSilentUtil;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class SoundInfo {
    private boolean active;
    private Optional<UUID> ownerUuid;
    private DaSilentUtil.DaSoundsWae soundStored;

    public SoundInfo(){
        this(false,null, DaSilentUtil.DaSoundsWae.NONE);
    }

    public SoundInfo(boolean active, UUID uuid, DaSilentUtil.DaSoundsWae soundStored){
        this.active = active;
        if(uuid == null){
            ownerUuid = Optional.empty();
        }else {
            this.ownerUuid = Optional.of(uuid);
        }
        this.soundStored = soundStored;
    }

    public SoundInfo(Boolean aBoolean, Optional<UUID> uuid, DaSilentUtil.DaSoundsWae daSoundsWae) {
        this.active = aBoolean;
        this.ownerUuid = uuid;
        this.soundStored = daSoundsWae;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Optional<UUID> getOptionalOwnerUuid() {
        return ownerUuid;
    }

    public void setOwnerUuid(@Nullable UUID uuid) {
        if(uuid == null){
            this.ownerUuid = Optional.empty();
        }else {
            this.ownerUuid = Optional.of(uuid);
        }
    }

    public DaSilentUtil.DaSoundsWae getSoundStored() {
        return soundStored;
    }
    public void setSoundStored(DaSilentUtil.DaSoundsWae soundStored) {
        this.soundStored = soundStored;
    }


    public static final Codec<SoundInfo> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.BOOL.optionalFieldOf("active",false).forGetter(SoundInfo::isActive),
                    UUIDUtil.CODEC.optionalFieldOf("owner").forGetter(SoundInfo::getOptionalOwnerUuid),
                    DaSilentUtil.DaSoundsWae.CODEC.optionalFieldOf("sound", DaSilentUtil.DaSoundsWae.NONE).forGetter(SoundInfo::getSoundStored)
            ).apply(instance, SoundInfo::new)

    );

    @Override
    public String toString() {
        return "SoundInfo{" +
                "active=" + active +
                ", ownerUuid=" + ownerUuid +
                ", soundStored=" + soundStored +
                '}';
    }
}