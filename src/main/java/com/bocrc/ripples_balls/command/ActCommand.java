package com.bocrc.ripples_balls.command;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActDataStandEffect;
import com.bocrc.ripples_balls.powersystem.standpower.act.ActedStandType;
import com.github.standobyte.jojo.command.MultipleTargetsCommandResult;
import com.github.standobyte.jojo.powersystem.standpower.StandPower;
import com.github.standobyte.jojo.powersystem.standpower.type.StandTypePersistentData;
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
public class ActCommand {
    public static final MultipleTargetsCommandResult UNLOCK_MSG = new MultipleTargetsCommandResult(
            "ripples_balls.commands.act.unlock");
    public static final MultipleTargetsCommandResult SET_MSG = new MultipleTargetsCommandResult(
            "ripples_balls.commands.act.set");

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal(RipplesAddon.MOD_ID).then(
                        Commands.literal("act")
                                .requires(src -> src.hasPermission(2))

                                .then(
                                        Commands.literal("unlock").then(
                                                Commands.argument("targets", EntityArgument.entities()).then(
                                                        Commands.argument("act", IntegerArgumentType.integer(1))
                                                                .executes(
                                                                        ctx -> unlockAct(
                                                                                ctx.getSource(),
                                                                                EntityArgument.getEntities(ctx, "targets"),
                                                                                IntegerArgumentType.getInteger(ctx, "act")
                                                                        )
                                                                )
                                                )))

                                .then(
                                        Commands.literal("unlock_all").then(
                                                Commands.argument("targets", EntityArgument.entities())
                                                        .executes(
                                                                ctx -> unlockAct(
                                                                        ctx.getSource(),
                                                                        EntityArgument.getEntities(ctx, "targets"),
                                                                        1337
                                                                )
                                                        )
                                        ))

                                .then(
                                        Commands.literal("set").then(
                                                Commands.argument("targets", EntityArgument.entities()).then(
                                                        Commands.argument("act", IntegerArgumentType.integer(1))
                                                                .executes(
                                                                        ctx -> setAct(
                                                                                ctx.getSource(),
                                                                                EntityArgument.getEntities(ctx, "targets"),
                                                                                IntegerArgumentType.getInteger(ctx, "act")
                                                                        )
                                                                )
                                                )))

                                .then(
                                        Commands.literal("query").then(
                                                Commands.argument("targets", EntityArgument.entities())
                                                        .executes(
                                                                ctx -> queryAct(
                                                                        ctx.getSource(),
                                                                        EntityArgument.getEntities(ctx, "targets")
                                                                )
                                                        )
                                        ))
                ));
    }

    private static int unlockAct(CommandSourceStack source, Collection<? extends Entity> targets, int act) throws CommandSyntaxException {
        int i = 0;
        int lastUnlocked = 1;
        for (Entity entity : targets) {
            StandPower power = actedStandPower(entity);
            if (power == null) continue;

            ActDataStandEffect actData = ActDataStandEffect.get(power);
            if (actData == null) continue;

            int maxAct = actData.getMaxAct();
            int unlocked = act != 1337 ? Mth.clamp(act - 1, 0, maxAct) : maxAct;
            StandTypePersistentData skills = power.getCurTypeData();
            if (skills == null) continue;
            for (int skillAct = 1; skillAct <= maxAct; skillAct++) {
                skills._setSkillUnlocked("act_" + (skillAct + 1), skillAct <= unlocked);
            }
            skills.syncUnlockedSkills(power.getUser());
            if (actData.getCurrentAct() > unlocked) {
                actData.setCurrentAct(unlocked);
            }
            actData.resync();

            lastUnlocked = unlocked + 1;
            i++;
        }

        return UNLOCK_MSG.trySend(source, true, targets, i, lastUnlocked);
    }

    private static int setAct(CommandSourceStack source, Collection<? extends Entity> targets, int act) throws CommandSyntaxException {
        int i = 0;
        int lastSet = 1;
        for (Entity entity : targets) {
            StandPower power = actedStandPower(entity);
            if (power == null) continue;

            ActDataStandEffect actData = ActDataStandEffect.get(power);
            if (actData == null) continue;

            int newAct = Mth.clamp(act - 1, 0, actData.getMaxUnlockedAct());
            actData.setCurrentAct(newAct);
            actData.resync();

            lastSet = newAct + 1;
            i++;
        }

        return SET_MSG.trySend(source, true, targets, i, lastSet);
    }

    private static int queryAct(CommandSourceStack source, Collection<? extends Entity> targets) {
        int i = 0;
        for (Entity entity : targets) {
            StandPower power = actedStandPower(entity);
            if (power == null) continue;

            ActDataStandEffect actData = ActDataStandEffect.get(power);
            if (actData == null) continue;

            source.sendSuccess(() -> Component.translatable("ripples_balls.commands.act.query",
                    entity.getDisplayName(), actData.getCurrentAct() + 1,
                    actData.getMaxUnlockedAct() + 1, actData.getMaxAct() + 1), false);
            i++;
        }

        return i;
    }

    @Nullable
    private static StandPower actedStandPower(Entity entity) {
        if (!(entity instanceof LivingEntity living)) return null;

        StandPower power = StandPower.get(living);
        return power != null && power.getPowerType() instanceof ActedStandType ? power : null;
    }
}
