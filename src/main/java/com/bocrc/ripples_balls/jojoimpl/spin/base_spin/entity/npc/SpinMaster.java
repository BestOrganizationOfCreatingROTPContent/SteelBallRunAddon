package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonEntityTypes;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.ItemSpinCharge;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import com.bocrc.ripples_balls.network.toClient.SpinMasterInteractionPacket;
import com.github.standobyte.jojo.adventure.npc.PowerUserMobEntity;
import com.github.standobyte.jojo.adventure.npc.debug.NpcFlags;
import com.github.standobyte.jojo.init.ModItems;
import com.github.standobyte.jojo.init.power.ModPlayerPowers;
import com.github.standobyte.jojo.powersystem.PowerClass;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.github.standobyte.jojo.util.functions.JojoModUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

public class SpinMaster extends PowerUserMobEntity {

    public SpinMaster(EntityType<? extends PowerUserMobEntity> entityType, Level level) {
        super(entityType, level);
        PowerClass.PLAYER_POWER.attachPower(this);
    }

    public SpinMaster(Level level) {
        super(AddonEntityTypes.SPIN_MASTER.get(), level);
        PowerClass.PLAYER_POWER.attachPower(this);
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        PlayerPower.get(this).setPowerType(AddonPlayerPowers.SPIN.get());
        if (!level().isClientSide()) {
            setFlag(NpcFlags.SHOW_HP, false);
            setFlag(NpcFlags.SHOW_HUNGER, false);
            setFlag(NpcFlags.SHOW_POWER_VARIABLES, false);
            PlayerPower.get(this).getCurTypeData(AddonPlayerPowers.SPIN).ifPresent(spinData -> {
                spinData.getAllSkills().keySet().forEach(skill -> spinData._setSkillUnlocked(skill, knows(skill)));
                spinData.syncUnlockedSkills(this);
            });
        }
        if (!level().isClientSide() && !gotStartingBalls) {
            gotStartingBalls = true;
            giveStartingItems();
        }
    }

    protected boolean knows(String skill) {
        return teaches(skill) || skill.equals("charge_spin") || skill.equals("projectile_spin");
    }

    protected void giveStartingItems() {
        setMainHand(SteelBallItem.withSpinChargeAndColor(50, 0x74E400));
        this.setItemInHand(InteractionHand.OFF_HAND, SteelBallItem.withSpinChargeAndColor(50, 0x74E400));
    }

    protected void giveSwordAndBall() {
        setMainHand(new ItemStack(Items.IRON_SWORD));
        this.setItemInHand(InteractionHand.OFF_HAND, SteelBallItem.withSpinChargeAndColor(50, 0x74E400));
    }

    protected void setMainHand(ItemStack stack) {
        Inventory inventory = playerWrapper.asPlayer().getInventory();
        inventory.setItem(inventory.selected, stack);
        this.setItemInHand(InteractionHand.MAIN_HAND, stack);
    }

    public String pickThrow(LivingEntity target) {
        return "throw_ball";
    }

    public boolean shouldTightenSkin(SpinRangedCombatAI ai, LivingEntity target) {
        return SpinRangedCombatAI.hasBall(this) && SpinRangedCombatAI.isUnderRangedThreat(this, target);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            ItemSpinCharge.tick(getMainHandItem(), level());
            ItemSpinCharge.tick(getOffhandItem(), level());
        } else {
            if (getTarget() == null) {
                setTarget(this.getLastHurtByMob());
            }
        }
    }

    private boolean gotStartingBalls = false;
    public long lastThrowTick = 0;
    protected SpinRangedCombatAI srcai;
    protected SpinItemManageAI ballManager = new SpinItemManageAI();

    @Override
    protected void customServerAiStep() {
        if (srcai == null) {
            srcai = new SpinRangedCombatAI(this, PlayerPower.get(this).getCurTypeData(AddonPlayerPowers.SPIN).orElse(null));
            return;
        }
        if (isDeadOrDying()) return;
        if (playerWrapper != null) {
            Player asPlayer = playerWrapper.asPlayer();
            ballManager.customServerAiStep(this, asPlayer);
        }
        srcai.tick();
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof SpinMaster) return false;
        return super.canAttack(target);
    }

    public boolean teaches(String skill) {
        return true;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer && !player.isHolding(ModItems.CHARACTER_TEST.get())) {
            PlayerPower power = PlayerPower.get(player);
            if (power == null || getTarget() == player) return InteractionResult.PASS;

            if (!power.hasPower()) {
                power.setPowerType(AddonPlayerPowers.SPIN.get());
                JojoModUtil.sendOverlayMsg(player, Component.translatable("ripples_balls.message.spin_master.taught"));
            } else if (SpinRangedCombatAI.isVampireOrZombie(player)) {
                if (!player.isCreative()) setTarget(player);
            }
            else if (power.getPowerType() != AddonPlayerPowers.SPIN.get()) {
                JojoModUtil.sendOverlayMsg(player, Component.translatable("ripples_balls.message.spin_master.other_power"));
            } else {
                PacketDistributor.sendToPlayer(serverPlayer, new SpinMasterInteractionPacket(getId()));
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    public static boolean canTeachASkill(LivingEntity student, String skill) {
        return !student.level().getEntitiesOfClass(SpinMaster.class, student.getBoundingBox().inflate(8),
                master -> master.isAlive() && master.getTarget() != student && master.teaches(skill)).isEmpty();
    }

    public ResourceLocation getModelLocation() {
        return RipplesAddon.resLoc("executioner_model");
    }
    public ResourceLocation getTextureLocation() {
        return RipplesAddon.resLoc("textures/entity/executioner_master.png");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean("GotStartingBalls", gotStartingBalls);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        gotStartingBalls = nbt.getBoolean("GotStartingBalls");
    }
}
