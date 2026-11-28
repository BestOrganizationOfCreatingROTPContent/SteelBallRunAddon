package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity;

import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.ScaryMonstersStandSummon;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

import javax.annotation.Nullable;

public class ScaryMonstersHitboxPart extends PartEntity<Player> {
    public EntityDimensions size;
    public String bone;
    public Vec3 boneOffset;
    public boolean shown;

    public ScaryMonstersHitboxPart(Player parent, String bone, Vec3 boneOffset, float width, float height) {
        super(parent);
        this.size = EntityDimensions.scalable(width, height);
        this.bone = bone;
        this.boneOffset = boneOffset;
        refreshDimensions();
    }

    public boolean isActive() {
        return ScaryMonstersStandSummon.isInFullForm(getParent());
    }

    public void placeAt(Vec3 center) {
        setOldPosAndRot();
        setPos(center.x, center.y - size.height() / 2, center.z);
    }

    @Override
    public EntityType<?> getType() {
        return AddonEntityTypes.SCARY_MONSTERS_HITBOX_PART.get();
    }

    @Override
    public Component getName() {
        return getParent().getName();
    }

    @Override
    public boolean isPickable() {
        return isActive() && !getParent().isLocalPlayer();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return isActive();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!isActive() || isInvulnerableTo(source) || source.getEntity() == getParent()) return false;
        return getParent().hurt(source, amount);
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity || getParent() == entity;
    }

    @Nullable
    @Override
    public ItemStack getPickResult() {
        return getParent().getPickResult();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return shown ? size : EntityDimensions.fixed(0, 0);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {}


    public static ScaryMonstersHitboxPart[] createParts(Player player) {
        return new ScaryMonstersHitboxPart[] {
                new ScaryMonstersHitboxPart(player, "head", new Vec3(0, 0.32, 0.11), 0.45F, 0.8F),
                new ScaryMonstersHitboxPart(player, "bone2", new Vec3(0, -0.07, 0.43), 0.7F, 0.55F),
                new ScaryMonstersHitboxPart(player, "hvost", new Vec3(0, 0.11, -0.16), 0.55F, 0.55F),
                new ScaryMonstersHitboxPart(player, "hvost2", new Vec3(0, 0.02, -0.33), 0.5F, 0.5F),
                new ScaryMonstersHitboxPart(player, "hvost3", new Vec3(0, 0.12, -0.3), 0.45F, 0.45F),
                new ScaryMonstersHitboxPart(player, "hvost4", new Vec3(0, 0.03, -0.21), 0.4F, 0.4F),
                new ScaryMonstersHitboxPart(player, "hvost5", new Vec3(0, 0.03, -0.26), 0.3F, 0.3F),
                new ScaryMonstersHitboxPart(player, "hvost6", new Vec3(0, 0.03, -0.24), 0.25F, 0.25F)
        };
    }

    public static void tickParts(Player player, ScaryMonstersHitboxPart[] parts) {
        StandPower standPower = StandPower.get(player);
        boolean fullForm = standPower != null && standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand && stand.isFullForm();
        for (ScaryMonstersHitboxPart part : parts) {
            if (part.shown == fullForm) continue;
            part.shown = fullForm;
            part.refreshDimensions();
        }
        if (fullForm && standPower.getSummonedStand() instanceof ScaryMonstersStandSummon stand) {
            stand.placeHitboxParts(player, parts);
        }
        else {
            for (ScaryMonstersHitboxPart part : parts) {
                part.placeAt(player.position());
            }
        }
    }
}
