package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item;

import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.github.standobyte.jojo.util.objects_java.Lerp;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class ItemSpinCharge {
    private UUID id;
    private final float maxSpinCharge;
    private float spinCharge;
    private boolean goldenRectangle;
    private boolean isThrowerOnHorse;

    private int ticksUntilSlowdown;

    public ItemSpinCharge(UUID id, float maxSpinCharge, float spinCharge, boolean goldenRectangle, boolean isThrowerOnHorse, int ticksUntilSlowdown){
        this.id = id;
        this.maxSpinCharge = maxSpinCharge;
        this.spinCharge = spinCharge;
        this.goldenRectangle = goldenRectangle;
        this.isThrowerOnHorse = isThrowerOnHorse;
        this.ticksUntilSlowdown = ticksUntilSlowdown;
    }

    public ItemSpinCharge() {
        this.id = UUID.randomUUID();
        this.maxSpinCharge = 10;
        this.spinCharge = 0;
        this.goldenRectangle = false;
        this.isThrowerOnHorse = false;
        this.ticksUntilSlowdown = 300;
    }

    public float getSpinCharge() {
        return spinCharge;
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
            ticksUntilSlowdown = 300;
        }
        setSpinCharge(Math.max(0, spinCharge - charge));
    }

    public boolean canCharge() {
        return getSpinCharge() < getMaxSpinCharge();
    }

    public ItemSpinCharge copy() {
        return new ItemSpinCharge(id, maxSpinCharge, spinCharge, goldenRectangle, isThrowerOnHorse, ticksUntilSlowdown);
    }

    private static final Map<UUID, Lerp.FloatValue> CL_ROTATIONS = new HashMap<>();
    private static final Map<UUID, Long> CL_ROTATION_TICKS = new HashMap<>();

    public void cl_updateRotation(long gameTime) {
        if (id.toString().equals("00000000-0000-0000-0000-000000000000")) return;
        Long lastTick = CL_ROTATION_TICKS.put(id, gameTime);
        if (lastTick != null && lastTick == gameTime) return;
        Lerp.FloatValue rotationDegrees = CL_ROTATIONS.computeIfAbsent(id, __ -> new Lerp.FloatValue());
        rotationDegrees.set((rotationDegrees.get() + spinCharge * 2), true);
        if (rotationDegrees.value >= 360) {
            rotationDegrees.value -= 360;
            rotationDegrees.prevValue -= 360;
        }
    }

    public float getRotationDegrees(float partialTick) {
        Lerp.FloatValue rotationDegrees = CL_ROTATIONS.get(id);
        return rotationDegrees != null ? rotationDegrees.lerp(partialTick) : 0;
    }

    public static boolean tick(ItemStack stack, Level level) {
        ItemSpinCharge spinCharge = stack.get(AddonItemComponents.SPIN_CHARGE.get());
        if (spinCharge == null) return false;
        if (!level.isClientSide() && spinCharge.getId().toString().equals("00000000-0000-0000-0000-000000000000")) {
            ItemSpinCharge withId = spinCharge.copy();
            withId.setId(UUID.randomUUID());
            stack.set(AddonItemComponents.SPIN_CHARGE.get(), withId);
            return true;
        }
        if (level.isClientSide()) {
            spinCharge.cl_updateRotation(level.getGameTime());
            return false;
        }
        spinCharge.ticksUntilSlowdown = Math.max(0, spinCharge.ticksUntilSlowdown - 1);
        if (spinCharge.ticksUntilSlowdown > 0 || spinCharge.getSpinCharge() == 0) return false;
        ItemSpinCharge slowedDown = spinCharge.copy();
        slowedDown.consumeSpinCharge(0.25f);
        stack.set(AddonItemComponents.SPIN_CHARGE.get(), slowedDown);
        if (slowedDown.getSpinCharge() == 0 && !(stack.getItem() instanceof SteelBallItem)) stack.remove(AddonItemComponents.SPIN_CHARGE.get());
        return true;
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
        buf.writeBoolean(data.goldenRectangle);
        buf.writeBoolean(data.isThrowerOnHorse);
        buf.writeInt(data.ticksUntilSlowdown);
    }

    private static ItemSpinCharge decode(FriendlyByteBuf buf) {
        UUID id = buf.readUUID();
        float maxSpinCharge = buf.readFloat();
        float spinCharge = buf.readFloat();
        boolean goldenRectangle = buf.readBoolean();
        boolean isThrowerOnHorse = buf.readBoolean();
        int ticksUntilSlowdown = buf.readInt();
        return new ItemSpinCharge(id, maxSpinCharge, spinCharge, goldenRectangle, isThrowerOnHorse, ticksUntilSlowdown);
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static final Codec<ItemSpinCharge> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    UUIDUtil.CODEC.optionalFieldOf("id", UUID.fromString("00000000-0000-0000-0000-000000000000")).forGetter(ItemSpinCharge::getId),
                    Codec.FLOAT.optionalFieldOf("maxSpinCharge", 10.0F).forGetter(ItemSpinCharge::getMaxSpinCharge),
                    Codec.FLOAT.optionalFieldOf("spinCharge", 0.0F).forGetter(ItemSpinCharge::getSpinCharge),
                    Codec.BOOL.optionalFieldOf("goldenRectangle", false).forGetter(ItemSpinCharge::isGoldenRectangle),
                    Codec.BOOL.optionalFieldOf("isThrowerOnHorse", false).forGetter(ItemSpinCharge::isThrowerOnHorse),
                    Codec.INT.optionalFieldOf("ticksUntilSlowdown", 300).forGetter(ItemSpinCharge::getTicksUntilSlowdown)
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
