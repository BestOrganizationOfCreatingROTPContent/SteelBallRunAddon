package com.bocrc.ripples_balls.command;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.init.power.AddonPlayerPowers;
import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.SpinData;
import com.github.standobyte.jojo.command.MultipleTargetsCommandResult;
import com.github.standobyte.jojo.powersystem.PowerData;
import com.github.standobyte.jojo.powersystem.playerpower.PlayerPower;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Collection;

// TODO Remove when Spin Masters will be added

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class SpinSkillsCommand {

    public static final MultipleTargetsCommandResult UNLOCK_MSG = new MultipleTargetsCommandResult(
            "ripples_balls.commands.spinskills.unlock");

    public static final MultipleTargetsCommandResult UNLOCK_ALL_MSG = new MultipleTargetsCommandResult(
            "ripples_balls.commands.spinskills.unlock_all");

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal(RipplesAddon.MOD_ID).then(
                        Commands.literal("spinskills")
                                .requires(src -> src.hasPermission(2))

//                                .then(
//                                        Commands.literal("unlock").then(
//                                                Commands.argument("targets", EntityArgument.entities()).then(
//                                                        Commands.argument("act", IntegerArgumentType.integer(1))
//                                                                .executes(
//                                                                        ctx -> unlockSkill(
//                                                                                ctx.getSource(),
//                                                                                EntityArgument.getEntities(ctx, "targets"),
//                                                                                IntegerArgumentType.getInteger(ctx, "act")
//                                                                        )
//                                                                )
//                                                )))

                                .then(
                                        Commands.literal("unlock_all").then(
                                                Commands.argument("targets", EntityArgument.entities())
                                                        .executes(
                                                                ctx -> unlockAllSkills(
                                                                        ctx.getSource(),
                                                                        EntityArgument.getEntities(ctx, "targets")
                                                                )
                                                        )
                                        ))
                ));


    }

    private static int unlockSkill(CommandSourceStack source, Collection<? extends Entity> targets, String skill) throws CommandSyntaxException {
        int i = 0;
        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity livingEntity)) continue;

            PlayerPower power = PlayerPower.get(livingEntity);
            if (power == null || power.getPowerType() == AddonPlayerPowers.SPIN.get()) continue;

            PowerData spinData = power.getCurTypeData();
            if (spinData == null) continue;

            spinData.unlockSkill(power, skill);

            i++;
        }

        return UNLOCK_MSG.trySend(source, true, targets, i, skill);
    }

    private static int unlockAllSkills(CommandSourceStack source, Collection<? extends Entity> targets) throws CommandSyntaxException {
        int i = 0;
        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity livingEntity)) continue;

            PlayerPower power = PlayerPower.get(livingEntity);
            if (power == null
                    || power.getPowerType() != AddonPlayerPowers.SPIN.get()) continue;

            PowerData spinData = power.getCurTypeData();
            if (spinData == null) continue;
            spinData.getAllSkills().keySet().forEach(skill -> spinData._setSkillUnlocked(skill, true, true));
            spinData.syncUnlockedSkills(livingEntity);
            i++;
        }

        return UNLOCK_ALL_MSG.trySend(source, true, targets, i);
    }

    private static int setSpinMastery(CommandSourceStack source, Collection<? extends Entity> targets, int mastery) throws CommandSyntaxException {
        int i = 0;
        for (Entity entity : targets) {
            if (!(entity instanceof LivingEntity livingEntity)) continue;

            PlayerPower power = PlayerPower.get(livingEntity);
            if (power == null
                    || power.getPowerType() != AddonPlayerPowers.SPIN.get()) continue;

            SpinData spinData = power.getCurTypeData(AddonPlayerPowers.SPIN).orElse(null);
            if (spinData == null) continue;
            spinData.setSpinMastery(mastery);
            i++;
        }

        return UNLOCK_ALL_MSG.trySend(source, true, targets, i);
    }
}
