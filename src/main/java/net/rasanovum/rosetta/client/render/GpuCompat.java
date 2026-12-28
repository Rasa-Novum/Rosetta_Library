package net.rasanovum.rosetta.client.render;

import com.mojang.blaze3d.pipeline.TextureTarget;
//? if <26.1 {
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
//?} else {
/*import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.platform.NativeImage;
//? if >=26.4 {
import net.minecraft.client.renderer.RenderPassLayouts;
//?}
//? if >=26.3 {
import com.mojang.renderpearl.api.textures.GpuTexture;
//?} else {
import com.mojang.blaze3d.textures.GpuTexture;
//?}
//? if >=26.2 {
import com.mojang.blaze3d.GpuFormat;
import org.joml.Vector4f;
//?} else {
import com.mojang.blaze3d.textures.TextureFormat;
//?}
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.OptionalDouble;
import java.util.function.Consumer;
import java.util.function.Supplier;

*///?}

public final class GpuCompat {
    private GpuCompat() {}

    public static int maxTextureSize() {
        //? if >=26.2 {
        /*return RenderSystem.getDevice().getDeviceInfo().limits().maxTextureSize();
        *///?} else if >=26.1 {
        /*return RenderSystem.getDevice().getMaxTextureSize();
        *///?} else {
        return GL11.glGetInteger(GL11.GL_MAX_TEXTURE_SIZE);
        //?}
    }

    public static TextureTarget createTextureTarget(String label, int width, int height, boolean depth) {
        //? if <26.1 {
        return new TextureTarget(width, height, depth, Minecraft.ON_OSX);
        //?} else if >=26.3 {
        /*return new TextureTarget(label, width, height,
                com.mojang.renderpearl.api.GpuFormat.RGBA8_UNORM, depth ? com.mojang.renderpearl.api.GpuFormat.D32_FLOAT : null);
        *///?} else if >=26.2 {
        /*return new TextureTarget(label, width, height, depth, com.mojang.blaze3d.GpuFormat.RGBA8_UNORM);
        *///?} else {
        /*return new TextureTarget(label, width, height, depth);
        *///?}
    }

    public static void resizeTextureTarget(TextureTarget target, int width, int height) {
        //? if <26.1 {
        target.resize(width, height, Minecraft.ON_OSX);
        //?} else {
        /*target.resize(width, height);
        *///?}
    }

    //? if >=26.1 {
    /*//? if >=26.2 {
    static Vector4f clearValue(int argb) {
        return new Vector4f((argb >> 16 & 255) / 255f, (argb >> 8 & 255) / 255f,
                (argb & 255) / 255f, (argb >>> 24) / 255f);
    }
    //?} else {
    private static int clearValue(int argb) { return argb; }
    //?}

    public static void clearColor(CommandEncoder encoder, GpuTexture texture, int argb) {
        encoder.clearColorTexture(texture, clearValue(argb));
    }

    public static void clearColorAndDepth(CommandEncoder encoder, GpuTexture color, int argb, GpuTexture depth, double depthValue) {
        encoder.clearColorAndDepthTextures(color, clearValue(argb), depth, depthValue);
    }

    public static GpuTexture createRgbaTexture(String label, int width, int height, int usage) {
        //? if >=26.2 {
        var format = GpuFormat.RGBA8_UNORM;
        //?} else {
        var format = TextureFormat.RGBA8;
        //?}
        return RenderSystem.getDevice().createTexture(label, usage, format, width, height, 1, 1);
    }

    public static void writeTexture(CommandEncoder encoder, GpuTexture texture, NativeImage image, int x, int y) {
        //? if >=26.4 {
        image.writeToGpuTexture(encoder, texture, 0, 0, x, y);
        //?} else if >=26.2 {
        encoder.writeToTexture(texture, image, 0, 0, x, y);
        //?} else {
        encoder.writeToTexture(texture, image, 0, 0, x, y, image.getWidth(), image.getHeight(), 0, 0);
        //?}
    }

    public static void writeBuffer(CommandEncoder encoder, GpuBufferSlice buffer, Consumer<ByteBuffer> writer) {
        //? if >=26.2 {
        try (var mapped = buffer.map(false, true)) {
        //?} else {
        try (var mapped = encoder.mapBuffer(buffer, false, true)) {
        //?}
            writer.accept(mapped.data());
        }
    }

    public static RenderPass renderPass(CommandEncoder encoder, Supplier<String> label,
            GpuTextureView color, GpuTextureView depth) {
        //? if >=26.4 {
        return encoder.createRenderPass(label, depth == null ? RenderPassLayouts.COLOR_ONLY : RenderPassLayouts.COLOR_DEPTH,
                color, Optional.empty(), depth, OptionalDouble.empty());
        //?} else if >=26.2 {
        return encoder.createRenderPass(label, color, Optional.empty(), depth, OptionalDouble.empty());
        //?} else {
        return encoder.createRenderPass(label, color, OptionalInt.empty(), depth, OptionalDouble.empty());
        //?}
    }

    public static void setPipeline(RenderPass pass, RenderPipeline pipeline) {
        //? if >=26.4 {
        pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, pass.activeSubpass()));
        //?} else if >=26.3 {
        pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
        //?} else {
        pass.setPipeline(pipeline);
        //?}
    }

    public static void bindTexture(RenderPass pass, String name, GpuTextureView texture, GpuSampler sampler) {
        //? if >=26.3 {
        pass.setUniform(name, texture, sampler);
        //?} else {
        pass.bindTexture(name, texture, sampler);
        //?}
    }

    public static void submit(CommandEncoder encoder) {
        //? if >=26.3 {
        encoder.submit();
        //?}
    }

    public static void vertexBuffer(RenderPass pass, GpuBuffer buffer) {
        //? if >=26.2 {
        pass.setVertexBuffer(0, buffer.slice());
        //?} else {
        pass.setVertexBuffer(0, buffer);
        //?}
    }

    public static void drawIndexed(RenderPass pass, int indexCount) {
        //? if >=26.2 {
        pass.drawIndexed(indexCount, 1, 0, 0, 0);
        //?} else {
        pass.drawIndexed(0, 0, indexCount, 1);
        //?}
    }

    public static RenderPipeline.Builder bindings(RenderPipeline.Builder builder, String[] samplers, String... uniforms) {
        //? if >=26.2 {
        var layout = com.mojang.blaze3d.pipeline.BindGroupLayout.builder();
        //? if >=26.3 {
        for (String sampler : samplers) layout.withUniform(sampler, UniformType.COMBINED_IMAGE_SAMPLER);
        //?} else {
        for (String sampler : samplers) layout.withSampler(sampler);
        //?}
        for (String uniform : uniforms) layout.withUniform(uniform, UniformType.UNIFORM_BUFFER);
        return builder.withBindGroupLayout(layout.build());
        //?} else {
        for (String sampler : samplers) builder.withSampler(sampler);
        for (String uniform : uniforms) builder.withUniform(uniform, UniformType.UNIFORM_BUFFER);
        return builder;
        //?}
    }

    public static RenderPipeline.Builder quads(RenderPipeline.Builder builder, VertexFormat format) {
        //? if >=26.2 {
        return builder.withVertexBinding(0, format).withPrimitiveTopology(com.mojang.blaze3d.PrimitiveTopology.QUADS);
        //?} else {
        return builder.withVertexFormat(format, VertexFormat.Mode.QUADS);
        //?}
    }
    *///?}
}
