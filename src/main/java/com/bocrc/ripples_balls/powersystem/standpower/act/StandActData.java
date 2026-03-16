package com.bocrc.ripples_balls.powersystem.standpower.act;

import com.github.standobyte.jojo.powersystem.standpower.type.StandTypePersistentData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;

public class StandActData extends StandTypePersistentData {
    private int act = 0;

    public int getAct() {
        return act;
    }

    public void setAct(LivingEntity standUser, int act) {
        this.act = act;
        syncOnUpdate(standUser);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag nbt = new CompoundTag();
        nbt.putInt("act", act);
        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        this.act = nbt.getInt("act");
    }

    public void toBuf(FriendlyByteBuf buf, boolean isSentToTracking) {
        if (!isSentToTracking) {
            buf.writeVarInt(act);
        }
    }

    public void fromBuf(FriendlyByteBuf buf, boolean isSentToTracking) {
        if (!isSentToTracking) {
            act = buf.readVarInt();
        }
    }
}
