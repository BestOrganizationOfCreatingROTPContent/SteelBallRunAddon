package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.entity.npc.SpinMaster;
import com.github.standobyte.jojo.powersystem.Power;
import com.github.standobyte.jojo.powersystem.PowerData;
import com.github.standobyte.jojo.powersystem.ability.condition.ConditionCheck;
import com.github.standobyte.jojo.powersystem.unlockableskill.UnlockableSkill;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class SpinUnlockableSkill extends UnlockableSkill {
    public SpinUnlockableSkill(String name) {
        super(name);
    }

    public ResourceLocation getIcon() {
        return RipplesAddon.resLoc("textures/gui/spin/skills/" + skillName + ".png");
    }

    public int spinMasteryToUnlock;

    public boolean passive;

    public SpinUnlockableSkill setSpinMasteryToUnlock(int mastery) {
        this.spinMasteryToUnlock = mastery;
        return this;
    }

    public SpinUnlockableSkill setPassive() {
        this.passive = true;
        return this;
    }

    @Override
    public SpinUnlockableSkill setIsStartingSkill() {
        super.setIsStartingSkill();
        setSpinMasteryToUnlock(0);
        return this;
    }

    @Override
    public SpinUnlockableSkill prerequisiteSkill(String name, String... other) {
        super.prerequisiteSkill(name, other);
        return this;
    }

    public static final ConditionCheck NOT_ENOUGH_MASTERY = ConditionCheck.createNegative(Component.translatable("ripples_balls.spin.menu.not_enough_mastery"));
    public static final ConditionCheck NOT_TAUGHT = ConditionCheck.createNegative(Component.translatable("ripples_balls.spin.menu.not_taught"));

    @Override
    public ConditionCheck canUnlockFromMenu(Power<?> userPower, PowerData data) {
        return canUnlockFromMenu(userPower, data, true);
    }

    public ConditionCheck canUnlockFromMenu(Power<?> userPower, PowerData data, boolean needsTeacher) {
        ConditionCheck check = super.canUnlockFromMenu(userPower, data);
        if (!check.positive()) return check;
        if (needsTeacher && !SpinMaster.canTeachASkill(userPower.getUser(), skillName)) return NOT_TAUGHT;
        if (!(data instanceof SpinData spinData) || spinData.getSpinMastery() < spinMasteryToUnlock) return NOT_ENOUGH_MASTERY;
        return ConditionCheck.POSITIVE;
    }

    public Component getDescription() {
        return Component.translatable("jojo_ripples.skill." + skillName + ".desc");
    }

}
