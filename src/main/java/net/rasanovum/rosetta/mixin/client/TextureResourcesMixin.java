package net.rasanovum.rosetta.mixin.client;

//? if >=26.4 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.renderpearl.api.textures.GpuSampler;
import net.minecraft.client.renderer.texture.TextureResources;
import net.rasanovum.rosetta.client.render.TextureCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TextureResources.class)
abstract class TextureResourcesMixin implements TextureCompat.SamplerOverride {
    // Keep the override on the loaded handle. Reloading the resource naturally discards it.
    @Unique private GpuSampler rosetta$sampler;

    @Override
    public void rosetta$setSampler(GpuSampler sampler) {
        rosetta$sampler = sampler;
    }

    @ModifyReturnValue(method = "sampler", at = @At("RETURN"))
    private GpuSampler rosetta$configuredSampler(GpuSampler original) {
        return rosetta$sampler != null ? rosetta$sampler : original;
    }
}
*///?}
