package com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.powersystem.unlockableskill.UnlockableSkill;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.Collections;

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

    public Component getDescription() {
        return Component.translatable("jojo_ripples.skill." + skillName + ".desc");
    }

}
