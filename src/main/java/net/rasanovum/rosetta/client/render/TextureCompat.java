package net.rasanovum.rosetta.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.texture.AbstractTexture;
//? if >=26.1 {
/*import com.mojang.blaze3d.textures.GpuSampler;
//? if >=26.3 {
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
//?} else {
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
//?}
*///?} else {
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
//?}

public final class TextureCompat {
    private TextureCompat() {}

    //? if >=26.1 {
    /*public interface SamplerOverride {
        void rosetta$setSampler(GpuSampler sampler);
    }
    *///?}

    public static void configure(AbstractTexture texture, boolean linear, boolean repeat) {
        configure(texture, linear, repeat, repeat);
    }

    public static void configure(AbstractTexture texture, boolean linear, boolean repeatS, boolean repeatT) {
        RenderSystem.assertOnRenderThread();
        //? if >=26.1 {
        /*FilterMode filter = linear ? FilterMode.LINEAR : FilterMode.NEAREST;
        AddressMode wrapS = repeatS ? AddressMode.REPEAT : AddressMode.CLAMP_TO_EDGE;
        AddressMode wrapT = repeatT ? AddressMode.REPEAT : AddressMode.CLAMP_TO_EDGE;
        var sampler = RenderSystem.getSamplerCache().getSampler(wrapS, wrapT, filter, filter, false);
        ((SamplerOverride) texture).rosetta$setSampler(sampler);
        *///?} else {
        RenderSystem.bindTexture(texture.getId());
        int filter = linear ? GL11.GL_LINEAR : GL11.GL_NEAREST;
        int wrapS = repeatS ? GL11.GL_REPEAT : GL12.GL_CLAMP_TO_EDGE;
        int wrapT = repeatT ? GL11.GL_REPEAT : GL12.GL_CLAMP_TO_EDGE;
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, wrapS);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, wrapT);
        //?}
    }
}
