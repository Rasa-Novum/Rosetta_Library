package net.rasanovum.rosetta.mixin.client;

//? if <=1.20.1 && forge {
/*import org.spongepowered.asm.mixin.Mixin;
import com.mojang.blaze3d.shaders.BlendMode;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlendMode.class)
public interface BlendModeAccessor {
    @Accessor("lastApplied")
    static BlendMode rosetta$getLastApplied() {
        throw new AssertionError();
    }

    @Accessor("lastApplied")
    static void rosetta$setLastApplied(BlendMode blendMode) {
        throw new AssertionError();
    }
}
*///?}
