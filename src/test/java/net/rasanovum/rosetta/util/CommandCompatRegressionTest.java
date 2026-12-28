package net.rasanovum.rosetta.util;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
//? if >=26.1 {
/*import net.minecraft.server.players.NameAndId;
*///?} else {
import com.mojang.authlib.GameProfile;
//?}
//? if >=26.4 {
/*import net.minecraft.commands.arguments.SerializableArgument;
*///?}
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.mojang.brigadier.arguments.BoolArgumentType.bool;
import static com.mojang.brigadier.arguments.BoolArgumentType.getBool;
import static com.mojang.brigadier.builder.LiteralArgumentBuilder.literal;
import static com.mojang.brigadier.builder.RequiredArgumentBuilder.argument;
import static org.junit.jupiter.api.Assertions.*;

class CommandCompatRegressionTest {
    @Test
    void readsProfileIdentity() {
        var id = UUID.randomUUID();
        //? if >=26.1 {
        /*var profile = new NameAndId(id, "Player");
        *///?} else {
        var profile = new GameProfile(id, "Player");
        //?}
        assertEquals(id, CommandCompat.profileId(profile));
        assertEquals("Player", CommandCompat.profileName(profile));
    }

    @Test
    void primitiveArgumentsParseAndSerialize() throws CommandSyntaxException {
        var dispatcher = new CommandDispatcher<>();
        var root = dispatcher.register(literal("probe")
                .then(argument("enabled", bool()).executes(ctx -> getBool(ctx, "enabled") ? 1 : 0))
                .then(argument("radius", IntegerArgumentType.integer(1, 32))
                        .executes(ctx -> IntegerArgumentType.getInteger(ctx, "radius")))
                .then(argument("ticks", com.mojang.brigadier.arguments.LongArgumentType.longArg(0)))
                .then(argument("pitch", FloatArgumentType.floatArg()))
                .then(argument("distance", DoubleArgumentType.doubleArg()))
                .then(argument("word", StringArgumentType.word()))
                .then(argument("name", StringArgumentType.string()))
                .then(argument("message", StringArgumentType.greedyString())));
        //? if >=26.4 {
        /*for (var child : root.getChildren()) {
            var arg = (com.mojang.brigadier.tree.ArgumentCommandNode<?, ?>) child;
            SerializableArgument.castOrThrow(arg.getType());
        }
        *///?}
        var source = new Object();
        assertEquals(1, dispatcher.execute("probe true", source));
        assertEquals(0, dispatcher.execute("probe false", source));
        assertEquals(32, dispatcher.execute("probe 32", source));
        assertThrows(CommandSyntaxException.class, () -> dispatcher.execute("probe 33", source));
        assertEquals("\"two words\"", StringArgumentType.escapeIfRequired("two words"));
    }
}
