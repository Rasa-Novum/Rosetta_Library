package net.rasanovum.rosetta.permission;

//? if >=26.4 {
/*import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ServerPlayerSuggestionContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSetSupplier;
import net.rasanovum.rosetta.util.EntityCompat;

import java.util.function.Predicate;

// CommandBox copies the same requirement into the parse and suggestion trees.
public record CommandPermission<T extends PermissionSetSupplier>(PermissionNode node) implements Predicate<T> {
    // The check accepts every PermissionSetSupplier, including both converted tree types.
    @SuppressWarnings("unchecked")
    public CommandPermission<PermissionSetSupplier> forAnySource() {
        return (CommandPermission<PermissionSetSupplier>) this;
    }

    @Override
    public boolean test(T context) {
        if (context instanceof CommandSourceStack source) return node.test(source);
        if (context instanceof SenderContext sender) return node.test(sender.source());
        if (context instanceof ServerPlayerSuggestionContext suggestions && suggestions.entity() instanceof ServerPlayer player) {
            return node.test(player.createCommandSourceStack());
        }
        // Function compilation and the packet's restricted-command probe have no sender.
        return EntityCompat.hasPermission(context.permissions(), node.defaultLevel());
    }
}
*///?}
