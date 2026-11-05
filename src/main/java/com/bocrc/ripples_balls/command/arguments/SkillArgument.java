package com.bocrc.ripples_balls.command.arguments;

import com.bocrc.ripples_balls.jojoimpl.spin.base_spin.skilltree.SpinUnlockableSkill;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.network.chat.Component;

public class SkillArgument implements ArgumentType<SpinUnlockableSkill> {

    public static final DynamicCommandExceptionType ERROR_UNKNOWN_SKILL = new DynamicCommandExceptionType(
            arg -> Component.translatableEscape("spin_skill.unknown", arg));

    @Override
    public SpinUnlockableSkill parse(StringReader reader) throws CommandSyntaxException {
        return null;
    }

//    @Override
//    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
//        return ModArgumentUtils.suggestModResource(PlayerPowerType.getAllEnabledPlayerPowers().map(PlayerPowerType::getId), builder, JojoMod.MOD_ID);
//    }
}
