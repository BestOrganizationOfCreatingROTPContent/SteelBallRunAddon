package com.bocrc.ripples_balls.jojoimpl.stands.mandom.abilities;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.MandomEvents;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.BlockData;
import com.bocrc.ripples_balls.jojoimpl.stands.mandom.data.RewindData;
import com.github.standobyte.jojo.powersystem.ability.AbilityId;
import com.github.standobyte.jojo.powersystem.ability.AbilityType;
import com.github.standobyte.jojo.powersystem.ability.AbilityUsageGroup;
import com.github.standobyte.jojo.powersystem.ability.EntityActionAbility;
import com.github.standobyte.jojo.powersystem.entityaction.ActionPhase;
import com.github.standobyte.jojo.powersystem.entityaction.EntityActionInstance;
import com.github.standobyte.jojo.powersystem.entityaction.type.EntityActionType;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntityAbility;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class TimeRewindAbility extends EntityActionAbility {
    public TimeRewindAbility(AbilityType<?> abilityType, AbilityId abilityId) {
        super(abilityType, abilityId);
        this.usageGroup = AbilityUsageGroup.UTILITY;
        this.setDefaultPhaseLength(ActionPhase.PERFORM,Float.MAX_VALUE);
        this.setDefaultPhaseLength(ActionPhase.RECOVERY, 10);
    }

    @Override
    public EntityActionInstance createActionObj() {
        return new TimeRewindAction(this);
    }

    public static class TimeRewindAction extends EntityActionInstance {
        public TimeRewindAction(EntityActionType ability) {
            super(ability);
        }

        @Override
        public void actionTick() {
            final double rangeSquared = (16 * 16) * (16 * 16); // todo: make configurable
            final Entity powerUser = this.getPowerUser();

            List<Entity> activeEntities = this.level().getEntitiesOfClass(Entity.class,
                    powerUser.getBoundingBox().inflate(16 * 16),
                    EntitySelector.NO_CREATIVE_OR_SPECTATOR);

            Set<Entity> removedEntitiesInRange = MandomEvents.TEMP_ENTITY_DATA.keySet().stream()
                    .filter(e -> e.distanceToSqr(powerUser) < rangeSquared)
                    .collect(Collectors.toSet());

            System.out.println(removedEntitiesInRange);

            for (Entity entity : removedEntitiesInRange) {
                if (entity.isRemoved() && !this.level().isClientSide) {
                    entity.revive();
                    this.level().addFreshEntity(entity);
                }
                MandomEvents.TEMP_ENTITY_DATA.remove(entity);
            }

            Set<Entity> allEntities = new HashSet<>(activeEntities);
            allEntities.addAll(removedEntitiesInRange);
            allEntities.add(powerUser);

            for (Entity entity : allEntities) {
                if (RewindData._tryAttach(entity) != null) {
                    entity.getData(AddonDataAttachmentTypes.REWIND.get()).rewind();
                }
            }

            Set<BlockData> removedBlocksInRange = MandomEvents.TEMP_BLOCK_DATA.keySet().stream()
                    .filter(e -> e.pos().distToCenterSqr(powerUser.position()) < rangeSquared)
                    .collect(Collectors.toSet());

            for (BlockData block : removedBlocksInRange) {
                level().setBlock(block.pos(), block.blockState(), 3);
                MandomEvents.TEMP_BLOCK_DATA.remove(block);
            }
        }
    }
}