package net.rasanovum.rosetta.util;

//? if >=26.1 {
/*import net.minecraft.server.players.NameAndId;
*///?} else {
import com.mojang.authlib.GameProfile;
//?}
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import java.util.UUID;
import java.util.function.Supplier;

public final class CommandCompat {
    private CommandCompat() {}

    //? if >=26.1 {
    /*public static UUID profileId(NameAndId profile) { return profile.id(); }
    public static String profileName(NameAndId profile) { return profile.name(); }
    *///?} else {
    public static UUID profileId(GameProfile profile) { return profile.getId(); }
    public static String profileName(GameProfile profile) { return profile.getName(); }
    //?}

    public static void sendSuccess(CommandSourceStack source, Supplier<Component> message, boolean broadcastToAdmins) {
        //? if <1.20 {
        /*source.sendSuccess(message.get(), broadcastToAdmins);
        *///?} else {
        source.sendSuccess(message, broadcastToAdmins);
        //?}
    }
}
