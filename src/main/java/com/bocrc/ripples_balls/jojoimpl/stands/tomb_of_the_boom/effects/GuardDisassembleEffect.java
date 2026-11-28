package com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.effects;

import com.bocrc.ripples_balls.init.AddonDataAttachmentTypes;
import com.bocrc.ripples_balls.jojoimpl.stands.tomb_of_the_boom.TotBUtil;
import com.github.standobyte.jojo.entityattachment.custom_effect.EntityCustomEffectType;
import com.github.standobyte.jojo.powersystem.ability.Ability;
import com.github.standobyte.jojo.powersystem.standpower.StandUtil;
import com.github.standobyte.jojo.powersystem.standpower.entity.StandEntity;
import com.github.standobyte.jojoimpl.stands._entitybase.StandEntityGuardAbility;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class GuardDisassembleEffect extends StandEntityGuardAbility.GuardToggle {
    public static final int DISASSEMBLE_TIME = 10;

    public GuardDisassembleEffect(EntityCustomEffectType<?> effectType) {
        super(effectType);
    }

    @Override
    protected void tick() {
        super.tick();
        //if (!level.isClientSide()) {
            LivingEntity entity = getStandUser();
            StandEntity standEntity = StandUtil.getSummonedStand(entity);
            if (standEntity != null) {
                double inflate = standEntity.getEffectiveRange() / 2;
                List<Projectile> projectiles = level.getEntitiesOfClass(Projectile.class, standEntity.getBoundingBox().inflate(inflate));
                for (Projectile p: projectiles) {
                    ItemStack stack = ItemStack.EMPTY;
                    if (p instanceof AbstractArrow arrow) stack = arrow.getPickupItemStackOrigin();
                    if (p instanceof ItemSupplier supplier) stack = supplier.getItem();
                    if (TotBUtil.itemContainsIron(stack)) {
                        Vec3 userPos = getStandUser().position().add(getStandUser().getEyePosition().scale(0.5));
                        Vec3 toUser = userPos.subtract(p.position()).normalize();
                        if (p.getDeltaMovement().dot(toUser) > 0.2) {
                            double length = Math.max(1, p.getDeltaMovement().length());
                            p.setDeltaMovement(p.getDeltaMovement().scale(0.31 / length));
                            //p.addDeltaMovement(toUser.reverse().scale(0.5));
                        }
                        int ticks = p.getData(AddonDataAttachmentTypes.DISASSEMBLE_TICKS);
                        if (ticks >= DISASSEMBLE_TIME) {
                            p.remove(Entity.RemovalReason.KILLED);
                        } else {
                            if (level.isClientSide()) {
                                Vec3 pos = p.position();
                                float[] mov = new float[3];
                                for (int i = 0; i < 3; i++) {
                                    mov[i] = (p.getRandom().nextFloat() - 0.5f) * 0.5f;
                                }
                                Minecraft.getInstance().particleEngine.createParticle(
                                        new ItemParticleOption(ParticleTypes.ITEM, stack), pos.x, pos.y, pos.z, mov[0], mov[1], mov[2]);
                            }
                            userPower.addStamina(3f, true);
                            p.setData(AddonDataAttachmentTypes.DISASSEMBLE_TICKS, ++ticks);
                        }
                    }
                }
            }
        //}
        if (getUserPower() != null)
            userPower.consumeStamina(2f, true);
    }

    Optional<StandEntityGuardAbility> guardAbilityQueried = null;

    @Override
    public StandEntityGuardAbility getGuardAbility() {
        if (guardAbilityQueried == null) {
            if (userPower != null) {
                Ability ability = userPower.getAbility("guard_disassemble");
                if (ability instanceof StandEntityGuardAbility guardAbility) {
                    this.guardAbilityQueried = Optional.of(guardAbility);
                }
                else {
                    this.guardAbilityQueried = Optional.empty();
                }
            }
        }

        return guardAbilityQueried != null ? guardAbilityQueried.orElse(null) : null;
    }
}
