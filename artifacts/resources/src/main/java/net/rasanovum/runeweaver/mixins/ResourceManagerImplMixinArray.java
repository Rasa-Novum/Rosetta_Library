package net.rasanovum.runeweaver.mixins;

//? if >=1.19 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.Resource;
import net.rasanovum.runeweaver.Runeweaver;
import net.rasanovum.runeweaver.hooks.ListHook;
import net.rasanovum.runeweaver.hooks.StandardHook;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;
import java.util.Map;
//? if >=26.3 {
/*import net.minecraft.server.packs.resources.ResourceManager.Selector;
*///?} else {
import java.util.function.Predicate;
//?}

@Mixin(MultiPackResourceManager.class)
public class ResourceManagerImplMixinArray {

    @WrapMethod(method = "listResources")
    private Map<Identifier, Resource> runRuneweaverEvents(String path,
            //? if >=26.3 {
            /*Selector filter,
            *///?} else {
            Predicate<Identifier> filter,
            //?}
            Operation<Map<Identifier, Resource>> operation) {
        Map<Identifier, Resource> original = operation.call(path, filter);
        return Runeweaver.hasHandlers() ? Runeweaver.processHook(new StandardHook(original)) : original;
    }

    @WrapMethod(method = "listResourceStacks")
    private Map<Identifier, List<Resource>> runListRuneweaverEvents(String path,
            //? if >=26.3 {
            /*Selector filter,
            *///?} else {
            Predicate<Identifier> filter,
            //?}
            Operation<Map<Identifier, List<Resource>>> operation) {
        Map<Identifier, List<Resource>> original = operation.call(path, filter);
        return Runeweaver.hasHandlers() ? Runeweaver.processHook(new ListHook(original)) : original;
    }
}
//?}
