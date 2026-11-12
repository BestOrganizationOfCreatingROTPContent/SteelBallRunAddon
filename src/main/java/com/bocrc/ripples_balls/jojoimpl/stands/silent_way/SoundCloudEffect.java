package com.bocrc.ripples_balls.jojoimpl.stands.silent_way;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.DaSilentUtil;
import com.bocrc.ripples_balls.jojoimpl.stands.silent_way.core.SoundInfo;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.standpower.effect.StandEffectInstance;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracker;
import com.github.standobyte.jojo.subsystems.itemtracking.ItemTracking;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static com.github.standobyte.jojo.client.ui.marker.MarkerRenderer.blockMarkerPos;
import static com.github.standobyte.jojo.client.ui.marker.MarkerRenderer.entityMarkerPos;

public class SoundCloudEffect extends StandEffectInstance {
    public static final String TRACKER_CONTEXT = "silent_wae";
    private TargetType targetType= TargetType.NONE;
    private BlockPos pos;
    private UUID itemTracker;
    private DaSilentUtil.DaSoundsWae soundsWae;
    int coolDown = 0;
    public SoundCloudEffect(@NotNull EntityCustomEffectType<?> effectType) {
        super(effectType);
    }

    @Override
    protected void start() {
        if(targetType != null && getStandUser() != null){
            LivingEntity user = getStandUser();
            if (Objects.requireNonNull(targetType) == TargetType.ENTITY) {
                if (getTargetLiving() != null) {
                    getTargetLiving().setData(AddonDataAttachmentTypes.SOUNDS_WAE,new SoundInfo(true,user.getUUID(),soundsWae));
                }
            }
        }
    }

    @Override
    protected void tick() {
        if(coolDown > 0){
            coolDown--;
        }else {
            coolDown = 0;
        }
        if(targetType == null){
            this.remove();
        }
        LivingEntity user = getStandUser();
        if(user != null && userPower != null){
            switch (targetType){
                case ITEM -> {
                    ItemTracking allTrackers = ItemTracking.getItemTracking(level);
                    for (ItemTracker tracker : new ArrayList<ItemTracker>(allTrackers.values())){
                        if ("silent_wae".equals(tracker.context) && tracker.trackerId.equals(itemTracker)) {
                            if(tracker.getItem() == null || tracker.getPos(level,1)==null){
                                this.remove();
                            }
                        }
                    }
                }
                case BLOCK -> {
                    if(level.getBlockState(pos).isAir()){
                        this.remove();
                    }
                    AABB aabb = new AABB(pos).inflate(.3);
                    List<Entity> entities = level.getEntities(null,aabb).stream().filter(Entity::isAlive)
                            .filter(entity1 -> entity1 instanceof LivingEntity && entity1 != getStandUser() && entity1 != getStandUser().getVehicle()).toList();
                    for(Entity entity1: entities){
                        if(!level.isClientSide){
                            boolean first = entity1.mainSupportingBlockPos.map(pos1 -> {
                                if(pos1.equals(pos) && coolDown == 0){
                                    coolDown = 20;
                                    DaSilentUtil.doDaSound(entity1,soundsWae,user.getUUID(),user,pos.above().getBottomCenter());
                                    userPower.addExp(.02f);
                                    DaSilentUtil.consumeStamina(userPower,soundsWae);
                                }
                                return pos1.equals(pos);
                            }).orElse(false);
                            if(first){
                                continue;
                            }


                        }

                    }
                }
                case ENTITY -> {
                    Entity target = getTarget();
                    if(target == null || !entity.isAlive()){
                        this.remove();
                        return;
                    }
                    if(userPower != null){
                        userPower.consumeStamina(.1f,false);
                    }
                }
            }
        }
    }

    @Override
    protected void stop() {

    }

    @Override
    public void remove() {
        super.remove();
        if(targetType != null){
            switch (targetType){
                case ITEM -> {
                    stopOwnTracker(itemTracker,level);
                }
                case ENTITY -> {
                    Entity target = getTarget();
                    if(target != null){
                        target.setData(AddonDataAttachmentTypes.SOUNDS_WAE,new SoundInfo());
                    }
                }

            }
        }
    }

    public SoundCloudEffect setTarget(TargetType type){
        this.targetType = type;
        return this;
    }

    public SoundCloudEffect withBlock(BlockPos pos){
        this.pos = pos;
        return setTarget(TargetType.BLOCK);
    }

    @Override
    public StandEffectInstance withTarget(Entity target) {
        this.targetType = TargetType.ENTITY;
        return super.withTarget(target);
    }

    public SoundCloudEffect withTracker(UUID itemTracker){
        this.itemTracker = itemTracker;
        return this.setTarget(TargetType.ITEM);
    }

    public SoundCloudEffect withSound(DaSilentUtil.DaSoundsWae soundsWae){
        this.soundsWae = soundsWae;
        return this;
    }

    public DaSilentUtil.DaSoundsWae getSoundsWae() {
        return soundsWae;
    }

    public static void stopOwnTracker(UUID trackerId, Level level){
        ItemTracker tracker = ItemTracking.getItemTracker(trackerId, level);
        if(tracker == null || !TRACKER_CONTEXT.equals(tracker.context)) return;
        ItemTracking.getItemTracking(level).stopTracking(trackerId,level.isClientSide?null:(ServerLevel) level);
    }

    public UUID getItemTracker(){
        return this.itemTracker;
    }

    public TargetType getTargetType(){
        return this.targetType;
    }

    public BlockPos getBlockPos(){
        return this.pos;
    }

    @Nullable
    public Vec3 getPos(){
        switch (targetType){
            case ENTITY -> {
                return getTarget() != null? getTarget().position().add(0,getTarget().getBbHeight(),0):null;
            }
            case BLOCK -> {
                return Vec3.upFromBottomCenterOf(pos, 1.0);
            }
            case ITEM -> {
                ItemTracking allTrackers = ItemTracking.getItemTracking(level);
                for (ItemTracker tracker : allTrackers.values()){
                    if ("silent_wae".equals(tracker.context) && tracker.trackerId.equals(itemTracker)) {
                        Vec3 pos = null;
                        Entity entity = tracker.getAtEntity(level);
                        if (entity != null) {
                            pos = entityMarkerPos(entity, 1);
                        }
                        if (pos == null) {
                            BlockPos blockPos = tracker.getAtBlockPos();
                            if (blockPos != null) {
                                pos = blockMarkerPos(blockPos);
                            }
                        }
                        if (pos != null) {
                            return pos;
                        }
                    }
                }
            }
        }
        return null;
    }

    public enum TargetType {
        ENTITY,
        BLOCK,
        ITEM,
        NONE
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("sound")) {
            this.soundsWae = DaSilentUtil.DaSoundsWae.valueOf(nbt.getString("sound"));
        }
        if (nbt.hasUUID("tracker")) {
            this.itemTracker = nbt.getUUID("tracker");
        }
        if (nbt.contains("x") && nbt.contains("y") && nbt.contains("z")) {
            this.pos = new BlockPos(nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z"));
        }
    }

    @Override
    protected void writeAdditionalSaveData(CompoundTag nbt) {
        super.writeAdditionalSaveData(nbt);
        nbt.putString("sound",this.soundsWae.name());
        if(this.pos != null){
            nbt.putInt("x",this.pos.getX());
            nbt.putInt("y",this.pos.getY());
            nbt.putInt("z",this.pos.getZ());
        }
        if(itemTracker != null){
            nbt.putUUID("tracker",this.itemTracker);
        }

    }

    @Override
    public void readAdditionalPacketData(FriendlyByteBuf buf, boolean clientIsUser) {
        super.readAdditionalPacketData(buf, clientIsUser);
        this.soundsWae = buf.readEnum(DaSilentUtil.DaSoundsWae.class);
        this.targetType = buf.readEnum(TargetType.class);
        switch (targetType){
            case BLOCK -> {
                this.pos = buf.readBlockPos();
            }
            case ITEM -> {
                this.itemTracker = buf.readUUID();
            }
        }


    }

    @Override
    public void writeAdditionalPacketData(FriendlyByteBuf buf, boolean sendingToUser) {
        super.writeAdditionalPacketData(buf, sendingToUser);
        buf.writeEnum(this.soundsWae);
        if(this.targetType != null){
            buf.writeEnum(this.targetType);
            if(this.pos != null){
                buf.writeBlockPos(this.pos);
            }
            if(this.itemTracker != null){
                buf.writeUUID(this.itemTracker);
            }

        }

    }
}