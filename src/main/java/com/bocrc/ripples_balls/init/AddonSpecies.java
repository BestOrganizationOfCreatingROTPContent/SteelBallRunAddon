package com.bocrc.ripples_balls.init;

import com.bocrc.ripples_balls.RipplesAddon;
import com.github.standobyte.jojo.adventure.character.CharacterSpecies;
import com.github.standobyte.jojo.command.commands.SpeciesCommand;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class AddonSpecies {
    public static final CharacterSpecies DINOSAUR = CharacterSpecies.fromName("dinosaur");

    public static void load() {}

    // todo remove this when Stando will fix that
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void registerCommands(RegisterCommandsEvent event) {
        if (!SpeciesCommand.SPECIES_IN_COMMAND.contains("dinosaur")) {
            SpeciesCommand.SPECIES_IN_COMMAND.add("dinosaur");
        }
    }
}