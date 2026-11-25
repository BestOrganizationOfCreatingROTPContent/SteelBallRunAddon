package com.bocrc.ripples_balls.command;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import javax.annotation.Nullable;
import java.util.Collection;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class StaminaCommand {
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal(RipplesAddon.MOD_ID).then(
                        Commands.literal("stamina")
                                .requires(src -> src.hasPermission(2))
                                .then(
                                        Commands.literal("set").then(
                                                Commands.argument("targets", EntityArgument.entities()).then(
                                                        Commands.argument("stamina", FloatArgumentType.floatArg(0))
                                                                .executes(
                                                                        ctx -> setStamina(
                                                                                ctx.getSource(),
                                                                                EntityArgument.getEntities(ctx, "targets"),
                                                                                FloatArgumentType.getFloat(ctx, "stamina")
                                                                        )
                                                                )
                                                )))

                                .then(
                                        Commands.literal("query").then(
                                                Commands.argument("targets", EntityArgument.entities())
                                                        .executes(
                                                                ctx -> queryStamina(
                                                                        ctx.getSource(),
                                                                        EntityArgument.getEntities(ctx, "targets")
                                                                )
                                                        )
                                        ))
                ));
    }

    private static int setStamina(CommandSourceStack source, Collection<? extends Entity> targets, float stamina) throws CommandSyntaxException {
        int i = 0;
        for (Entity entity : targets) {
            StandPower power = getStandPower(entity);
            if (power == null) continue;

            power.setStamina(stamina);
            i++;
        }

        return i;
    }

    private static int queryStamina(CommandSourceStack source, Collection<? extends Entity> targets) {
        int i = 0;
        for (Entity entity : targets) {
            StandPower power = getStandPower(entity);
            if (power == null) continue;

            source.sendSuccess(() -> Component.literal("Stamina: " + power.getStamina()), false);
            i++;
        }

        return i;
    }

    @Nullable
    private static StandPower getStandPower(Entity entity) {
        if (!(entity instanceof LivingEntity living)) return null;

        return StandPower.get(living);
    }
}
