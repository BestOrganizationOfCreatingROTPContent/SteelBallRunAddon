package com.bocrc.ripples_balls.client.ui.screen_jojomenu;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinUnlockableSkill;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class SpinSkillWidget {
    private final ResourceLocation frameTextureLocked = RipplesAddon.resLoc("textures/gui/paper_style/widget/frame_texture_locked.png");
    private final ResourceLocation frameTextureUnlocked = RipplesAddon.resLoc("textures/gui/paper_style/widget/frame_texture_unlocked.png");
    private final int x;
    private final int y;
    private final SpinUnlockableSkill unlockableSkill;

    public SpinSkillWidget(SpinUnlockableSkill skill, int x, int y) {
        this.unlockableSkill = skill;
        this.x = x;
        this.y = y;
    }


    public void draw(GuiGraphics guiGraphics, int x, int y) {
        if (unlockableSkill == null) return;
        Player player = Minecraft.getInstance().player;
        PlayerPower power = PlayerPower.get(player);
        if (power == null || power.getCurTypeData(AddonPlayerPowers.SPIN).isEmpty()) return;
        int unlockedPrerequisiteSkills = unlockableSkill.prerequisiteSkills.stream().filter(skill ->
                power.getCurTypeData(AddonPlayerPowers.SPIN).get().isSkillUnlocked(skill)).toList().size();
        float progress = (float) unlockedPrerequisiteSkills / unlockableSkill.prerequisiteSkills.size();

        ResourceLocation frameTexture;
        if (progress >= 1.0F) {
            frameTexture = frameTextureUnlocked;
        } else {
            frameTexture = frameTextureLocked;
        }

        guiGraphics.blitSprite(frameTexture, x + this.x, y + this.y, 16, 16);
//        guiGraphics.blitSprite(getIconTexture(), x + this.x + 8, y + this.y + 5, 16, 16);


        for (String unlockingSkills : unlockableSkill.unlocksAbilities) {
            SpinSkillWidget child = new SpinSkillWidget((SpinUnlockableSkill) power.getCurTypeData().getAllSkills().get(unlockingSkills), x, y);
            child.draw(guiGraphics, x, y);
        }
    }

    public ResourceLocation getIconTexture() {
        return RipplesAddon.resLoc("textures/gui/spin/" + unlockableSkill.skillName + ".png");
    }
}
