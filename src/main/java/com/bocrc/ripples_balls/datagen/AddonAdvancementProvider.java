package com.bocrc.ripples_balls.datagen;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.AddonItemComponents;
import com.bocrc.ripples_balls.init.AddonItems;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.item.component.AchievementIconComponent;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.item.SteelBallItem;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class AddonAdvancementProvider extends AdvancementProvider {
    public AddonAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, List.of(new Achievements()));
    }

    private static class Achievements implements AdvancementSubProvider {
        @Override
        public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver) {
            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(icon(AchievementIconComponent.texture(RipplesAddon.resLoc("gui/addon_icon"))), title("root"), desc("root"),
                            RipplesAddon.resLoc("textures/gui/advancements/backgrounds/sandstone.png"),
                            AdvancementType.TASK, false, false, false)
                    .addCriterion("done", PlayerTrigger.TriggerInstance.tick())
                    .save(saver, RipplesAddon.resLoc("root").toString());

            // <=== Stands ===>
            achievement(saver, root, "first_rewind", icon(AchievementIconComponent.stand(AddonStands.MANDOM.getId())), AdvancementType.TASK, true);

            // <=== Spin ===>
            achievement(saver, root, "spin", SteelBallItem.withDefaultUUID(20f, 0x74E400), AdvancementType.TASK);

            // <=== Other ====>
            achievement(saver, root, "break_disguise", new ItemStack(Items.IRON_SWORD), AdvancementType.CHALLENGE, true);
        }

        private static void achievement(Consumer<AdvancementHolder> saver, AdvancementHolder parent, String id, ItemStack icon, AdvancementType frame) {
            Advancement.Builder.advancement().parent(parent)
                    .display(icon, title(id), desc(id), null, frame, true, true, false)
                    .addCriterion("done", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, RipplesAddon.resLoc(id).toString());
        }

        private static void achievement(Consumer<AdvancementHolder> saver, AdvancementHolder parent, String id, ItemStack icon, AdvancementType frame, boolean hidden) {
            Advancement.Builder.advancement().parent(parent)
                    .display(icon, title(id), desc(id), null, frame, true, true, hidden)
                    .addCriterion("done", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, RipplesAddon.resLoc(id).toString());
        }

        private static ItemStack icon(AchievementIconComponent component) {
            ItemStack stack = AddonItems.ACHIEVEMENT_ICON.toStack();
            stack.set(AddonItemComponents.ACHIEVEMENT_ICON.get(), component);
            return stack;
        }

        private static Component title(String id) {
            return Component.translatable("advancements.ripples_balls." + id + ".title");
        }

        private static Component desc(String id) {
            return Component.translatable("advancements.ripples_balls." + id + ".description");
        }
    }
}
