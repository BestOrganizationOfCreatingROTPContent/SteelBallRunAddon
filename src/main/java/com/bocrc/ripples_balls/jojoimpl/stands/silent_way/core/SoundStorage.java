package com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core;

import java.util.Objects;

public class SoundStorage {
    private DaSilentUtil.DaSoundsWae soundsWae;
    private int amount;

    public SoundStorage(DaSilentUtil.DaSoundsWae daSoundsWae, int amount){
        this.soundsWae = daSoundsWae;
        this.amount = amount;
    }

    public SoundStorage(){
        this(DaSilentUtil.DaSoundsWae.NONE,0);
    }

    public DaSilentUtil.DaSoundsWae getSoundsWae() {
        return soundsWae;
    }

    public void setSoundsWae(DaSilentUtil.DaSoundsWae soundsWae) {
        this.soundsWae = soundsWae;
    }
    public int getAmount() {
        return amount;
    }
    public void setAmount(int amount) {
        this.amount = amount;
    }
    public void addAmount(int amount){
        this.amount += amount;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SoundStorage that = (SoundStorage) o;
        return soundsWae == that.soundsWae;
    }

    @Override
    public int hashCode() {
        return Objects.hash(soundsWae);
    }

    @Override
    public String toString() {
        return "SoundStorage{" +
                "soundsWae=" + soundsWae +
                ", amount=" + amount +
                '}';
    }
}