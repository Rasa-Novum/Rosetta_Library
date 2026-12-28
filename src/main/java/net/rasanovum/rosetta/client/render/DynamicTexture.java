package net.rasanovum.rosetta.client.render;

//? if >=26.4 {
/*import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

// Owns the image and GPU resources. ClientCompat.registerTexture transfers ownership to the texture manager.
public final class DynamicTexture implements TextureHandle, TextureCompat.SamplerOverride, AutoCloseable,
        TextureProvider<TextureProvider.IntermediaryResources, DynamicTexture> {
    private final TextureResources resources;
    private final AtomicInteger references = new AtomicInteger();
    private NativeImage pixels;
    private GpuSampler sampler;

    public DynamicTexture(Supplier<String> label, NativeImage image) {
        resources = TextureResources.from2dImage(label, image);
        pixels = image;
        sampler = resources.sampler();
    }

    public NativeImage getPixels() { return pixels; }

    public void setPixels(NativeImage image) {
        java.util.Objects.requireNonNull(image, "image");
        if (pixels != image) pixels.close();
        pixels = image;
    }

    public void upload() {
        var encoder = RenderSystem.getDevice().createCommandEncoder();
        GpuCompat.writeTexture(encoder, getTexture(), pixels, 0, 0);
        GpuCompat.submit(encoder);
    }

    public GpuTexture getTexture() { return resources.texture(); }
    public GpuTextureView getTextureView() { return textureView(); }
    public GpuSampler getSampler() { return sampler(); }
    @Override public void rosetta$setSampler(GpuSampler sampler) { this.sampler = sampler; }

    @Override public GpuTextureView textureView() { return resources.textureView(); }
    @Override public GpuSampler sampler() { return sampler; }

    // A reload releases the current handle before creating its replacement. Keep the texture
    // alive through that gap until the manager applies or discards the prepared state.
    @Override
    public IntermediaryResources prepareState(ResourceManager manager, Identifier id) {
        references.incrementAndGet();
        return this::release;
    }

    @Override
    public IntermediaryResources missingState() {
        throw new IllegalStateException("Dynamic textures have no missing state");
    }

    @Override
    public DynamicTexture createTexture(IntermediaryResources state, Identifier id) {
        references.incrementAndGet();
        return this;
    }

    @Override
    public void dumpContents(Identifier id, Path output, DynamicTexture texture) {
        resources.dumpContents(id, output);
    }

    @Override
    public void releaseTexture(DynamicTexture texture) {
        release();
    }

    private void release() {
        if (references.decrementAndGet() != 0) return;
        // A discarded reload may complete on the resource worker.
        if (RenderSystem.isOnRenderThread()) close();
        else Minecraft.getInstance().execute(this::close);
    }

    @Override
    public void close() {
        if (pixels == null) return;
        pixels.close();
        pixels = null;
        resources.close();
    }
}
*///?}
