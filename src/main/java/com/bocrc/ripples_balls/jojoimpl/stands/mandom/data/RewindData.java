package com.bocrc.ripples_balls.jojoimpl.stands.mandom.data;

import com.github.standobyte.jojo.util.entitycomponent.TickingEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.attachment.IAttachmentHolder;

import java.util.LinkedList;

public class RewindData implements TickingEntityData {
    private final Entity entity;
    private final LinkedList<CompoundTag> tags = new LinkedList<>();

    public RewindData(Entity entity) {
        this.entity = entity;
        addTicking(entity);
    }

    public static RewindData _tryAttach(IAttachmentHolder entity) {
        if (entity instanceof LivingEntity) {
            return new RewindData((LivingEntity) entity);
        }

        if (entity instanceof Projectile) {
            return new RewindData((Projectile) entity);
        }

        if (entity instanceof ItemEntity) {
            return new RewindData((ItemEntity) entity);
        }
        return null;
    }

    public void rewind() {
        if (tags.isEmpty()) {
            return;
        }

//        if (tags.size() < 6) {
//            if (!(entity instanceof Player)) {
//                RipplesAddon.LOGGER.info("entity: {}", entity.getName().getString());
//                entity.remove(Entity.RemovalReason.DISCARDED);
//                return;
//            }
//        }

        var firstTag = tags.getFirst();
        if (firstTag == null) return;

        if (firstTag.contains("neoforge:attachments")) {
            firstTag.remove("neoforge:attachments");
        }
        entity.load(firstTag);
        tags.clear();
    }

    @Override
    public void tick() {
        if (entity.tickCount % 20 == 0) {
            if (tags.size() > 6) {
                tags.removeFirst();
            }

            tags.addLast(entity.saveWithoutId(new CompoundTag()));
        }
    }
}