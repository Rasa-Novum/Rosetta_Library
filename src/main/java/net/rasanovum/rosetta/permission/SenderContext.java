package net.rasanovum.rosetta.permission;

//? if >=26.4 {
/*import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.ValidationWrapper;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.storage.loot.Validatable;

// Keep the sender only for this parse. A PermissionSet alone cannot identify a player.
public class SenderContext implements ParseContext {
    private final ParseContext delegate;
    private final CommandSourceStack source;

    private SenderContext(ParseContext delegate, CommandSourceStack source) {
        this.delegate = delegate;
        this.source = source;
    }

    public static ParseContext wrap(ParseContext context, CommandSourceStack source) {
        //? if fabric {
        if (net.rasanovum.rosetta.loaders.Platform.INSTANCE.isModLoaded("fabric-permission-api-v1")) {
            return new FabricContext(context, source);
        }
        //?}
        return new SenderContext(context, source);
    }

    CommandSourceStack source() {
        return source;
    }

    // Also implements NeoForge 26.4.1's PermissionSetSupplier extension.
    public ServerPlayer player() {
        return source.getEntity() instanceof ServerPlayer player ? player : null;
    }

    @Override public boolean allowsSelectors() { return delegate.allowsSelectors(); }
    @Override public HolderGetter.Provider holderGetters() { return delegate.holderGetters(); }
    @Override public FeatureFlagSet enabledFeatures() { return delegate.enabledFeatures(); }
    @Override public PermissionSet permissions() { return delegate.permissions(); }

    @Override
    public <T extends Validatable> ValidationWrapper<T> getOrCreateValidationWrapper(Holder<T> element, ContextKeySet keys)
            throws CommandSyntaxException {
        return delegate.getOrCreateValidationWrapper(element, keys);
    }

    //? if fabric {
    // Preserve Fabric's permission context for predicates registered by other mods.
    private static final class FabricContext extends SenderContext implements net.fabricmc.fabric.api.permission.v1.PermissionContextOwner {
        private FabricContext(ParseContext delegate, CommandSourceStack source) {
            super(delegate, source);
        }

        @Override
        public net.fabricmc.fabric.api.permission.v1.PermissionContext getPermissionContext() {
            return ((net.fabricmc.fabric.api.permission.v1.PermissionContextOwner) super.delegate).getPermissionContext();
        }
    }
    //?}
}
*///?}
