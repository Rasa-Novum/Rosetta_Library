package net.rasanovum.rosetta.client.render;

//? if >=26.3 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextureCompatRegressionTest {
    // Cartography binds the view and sampler from the same handle after configuration.
    private static GpuSampler sampler(AbstractTexture texture) {
        return boundSampler(texture.getTextureView(), texture.getSampler());
    }

    private static GpuSampler boundSampler(GpuTextureView view, GpuSampler sampler) {
        return sampler;
    }

    @Test
    void dynamicTexturesAreAcceptedByBothOverloads() throws Exception {
        assertTrue(AbstractTexture.class.isAssignableFrom(DynamicTexture.class));
        TextureCompat.class.getMethod("configure", AbstractTexture.class, boolean.class, boolean.class);
        TextureCompat.class.getMethod("configure", AbstractTexture.class, boolean.class, boolean.class, boolean.class);
    }

    //? if fabric {
    private static AbstractTexture loadedTexture(GpuSampler original) {
        //? if >=26.4 {
        return new net.minecraft.client.renderer.texture.TextureResources(null, null, original);
        //?} else {
        return new AbstractTexture() {
            { sampler = original; }
            @Override public GpuTextureView getTextureView() { return null; }
        };
        //?}
    }

    @Test
    void configuresLoadedTextureWithoutChangingOtherOrReloadedHandles() throws Exception {
        var thread = RenderSystem.class.getDeclaredField("renderThread");
        thread.setAccessible(true);
        var previous = thread.get(null);
        var cache = RenderSystem.getSamplerCache();
        var field = cache.getClass().getDeclaredField("samplers");
        field.setAccessible(true);
        var samplers = (GpuSampler[]) field.get(cache);
        var saved = samplers.clone();
        try {
            thread.set(null, Thread.currentThread());
            for (int i = 0; i < samplers.length; i++) {
                samplers[i] = (GpuSampler) Proxy.newProxyInstance(getClass().getClassLoader(),
                        new Class<?>[]{GpuSampler.class}, (p, m, args) -> { throw new AssertionError(m); });
            }
            var original = cache.getClampToEdge(FilterMode.NEAREST);
            var texture = loadedTexture(original);
            assertSame(original, sampler(texture));
            TextureCompat.configure(texture, true, true);
            assertSame(cache.getRepeat(FilterMode.LINEAR), sampler(texture));
            TextureCompat.configure(texture, false, false, true);
            assertSame(cache.getSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.REPEAT,
                    FilterMode.NEAREST, FilterMode.NEAREST, false), sampler(texture));
            assertSame(original, sampler(loadedTexture(original)));
        } finally {
            System.arraycopy(saved, 0, samplers, 0, saved.length);
            thread.set(null, previous);
        }
    }
    //?}
}
*///?}
