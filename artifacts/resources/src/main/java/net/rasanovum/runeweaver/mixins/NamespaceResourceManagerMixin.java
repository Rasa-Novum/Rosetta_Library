package net.rasanovum.runeweaver.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import net.minecraft.server.packs.resources.Resource;
import net.rasanovum.runeweaver.Runeweaver;
import net.rasanovum.runeweaver.hooks.NamespaceHook;
import org.spongepowered.asm.mixin.Mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mixin(FallbackResourceManager.class)
public class NamespaceResourceManagerMixin {

    //? if <1.19 {
    /*@WrapMethod(method = "getResources")
    *///?} else {
    @WrapMethod(method = "getResourceStack")
    //?}
    private List<Resource> runStackRuneweaverEvents(Identifier id, Operation<List<Resource>> operation) {
        List<Resource> original = operation.call(id);
        if (!Runeweaver.hasHandlers(id)) return original;
        return Runeweaver.processHook(new NamespaceHook(new ArrayList<>(original), id));
    }

    //? if <1.19 {
    /*@WrapMethod(method = "getResource")
    private Resource runLegacyRuneweaverEvents(Identifier id, Operation<Resource> operation) throws java.io.IOException {
        Resource original = operation.call(id);
        if (!Runeweaver.hasHandlers(id)) return original;
        List<Resource> result = Runeweaver.processHook(new NamespaceHook(new ArrayList<>(List.of(original)), id));
        if (result.isEmpty()) {
            original.close();
            throw new java.io.FileNotFoundException(id.toString());
        }
        return result.get(0);
    }
    *///?} else {
    @WrapMethod(method = "getResource")
    private Optional<Resource> runRuneweaverEvents(Identifier id, Operation<Optional<Resource>> operation) {
        Optional<Resource> original = operation.call(id);
        if (original.isEmpty() || !Runeweaver.hasHandlers(id)) return original;
        List<Resource> result = Runeweaver.processHook(new NamespaceHook(new ArrayList<>(List.of(original.get())), id));
        if (result.isEmpty()) return Optional.empty();
        return result.get(0) == original.get() ? original : Optional.of(result.get(0));
    }
    //?}
}
