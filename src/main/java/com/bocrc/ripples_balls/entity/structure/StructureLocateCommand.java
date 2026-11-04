package com.bocrc.ripples_balls.entity.structure;

import com.bocrc.ripples_balls.RipplesAddon;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = RipplesAddon.MOD_ID)
public class StructureLocateCommand {
    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("locate").requires(source -> source.hasPermission(2))
                .then(Commands.literal("structure_entity")
                        .then(Commands.argument("type", ResourceArgument.resource(event.getBuildContext(), Registries.ENTITY_TYPE)).executes(ctx -> {
                            EntityType<?> type = ResourceArgument.getEntityType(ctx, "type").value();
                            BlockPos from = BlockPos.containing(ctx.getSource().getPosition());
                            BlockPos found = null;
                            for (StructureEntity structure : StructureEntity.getAll(ctx.getSource().getLevel())) {
                                if (structure.getType() == type && (found == null || structure.blockPosition().distSqr(from) < found.distSqr(from))) found = structure.blockPosition();
                            }
                            if (found == null) {
                                ctx.getSource().sendFailure(Component.literal("there is no loaded ").append(type.getDescription()).append(" in this dimension"));
                                return 0;
                            }

                            String tp = "/tp @s " + found.getX() + " ~ " + found.getZ();
                            Component coords = ComponentUtils.wrapInSquareBrackets(Component.translatable("chat.coordinates", found.getX(), "~", found.getZ()))
                                    .withStyle(style -> style.withColor(ChatFormatting.GREEN)
                                            .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, tp))
                                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.coordinates.tooltip"))));
                            int dist = (int) Math.sqrt(from.distSqr(found));
                            ctx.getSource().sendSuccess(() -> type.getDescription().copy().append(" is at ").append(coords).append(" (" + dist + " blocks away)"), false);
                            return dist;
                        })))
        );
    }
}
