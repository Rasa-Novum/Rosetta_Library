package net.rasanovum.rosetta.client.render;

//? if <26.1 {
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.ShaderInstance;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.system.MemoryStack;
//? if <=1.20.1 {
/*import com.mojang.blaze3d.shaders.BlendMode;
import net.rasanovum.rosetta.mixin.client.BlendModeAccessor;
*///?}

/** Explicit state scopes for immediate legacy rendering. Callers own their buffers and targets. */
public final class LegacyRenderState {
    private LegacyRenderState() {}

    public static ShaderBindings saveShaderBindings(int slots) {
        int[] textures = new int[slots];
        for (int i = 0; i < slots; i++) {
            textures[i] = RenderSystem.getShaderTexture(i);
        }
        //? if <=1.20.1 {
        /*return new SavedShaderBindings(textures, RenderSystem.getShader(), BlendState.capture());
        *///?} else {
        return new SavedShaderBindings(textures, RenderSystem.getShader());
        //?}
    }

    public interface ShaderBindings extends AutoCloseable {
        @Override
        void close();
    }

    //? if <=1.20.1 {
    /*private record SavedShaderBindings(int[] textures, ShaderInstance shader, BlendState blendState) implements ShaderBindings {
    *///?} else {
    private record SavedShaderBindings(int[] textures, ShaderInstance shader) implements ShaderBindings {
    //?}
        @Override
        public void close() {
            for (int i = 0; i < textures.length; i++) {
                RenderSystem.setShaderTexture(i, textures[i]);
            }
            RenderSystem.setShader(() -> shader);
            //? if <=1.20.1 {
            /*blendState.restore();
            *///?}
        }
    }

    /** Set a shader texture, including slots not populated by 1.18.2's immediate uploader. */
    public static void setShaderTexture(int slot, int texture) {
        RenderSystem.setShaderTexture(slot, texture);
        //? if <1.19 {
        /*if (slot >= 8) {
            RenderSystem.getShader().setSampler("Sampler" + slot, texture);
        }
        *///?}
    }

    private record BlendState(boolean enabled, int rgbEquation, int alphaEquation,
                              int srcRGB, int dstRGB, int srcAlpha, int dstAlpha
                              //? if <=1.20.1 {
                              /*, BlendMode mode
                              *///?}
    ) {
        static BlendState capture() {
            return new BlendState(GL11.glIsEnabled(GL11.GL_BLEND),
                    GL11.glGetInteger(GL20.GL_BLEND_EQUATION_RGB), GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA),
                    GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB), GL11.glGetInteger(GL14.GL_BLEND_DST_RGB),
                    GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA), GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA)
                    //? if <=1.20.1 {
                    /*, BlendModeAccessor.rosetta$getLastApplied()
                    *///?}
            );
        }

        void restore() {
            if (rgbEquation == alphaEquation) {
                GlStateManager._blendEquation(rgbEquation);
            } else {
                GL20.glBlendEquationSeparate(rgbEquation, alphaEquation);
            }
            GlStateManager._blendFuncSeparate(srcRGB, dstRGB, srcAlpha, dstAlpha);
            if (enabled) {
                RenderSystem.enableBlend();
            } else {
                RenderSystem.disableBlend();
            }
            //? if <=1.20.1 {
            /*// The legacy shader cache must agree with the restored caller state, or
            // position_tex can overwrite the next multiplicative vignette blend.
            BlendModeAccessor.rosetta$setLastApplied(mode);
            *///?}
        }
    }

    public static void drawOffscreen(Runnable draw) {
        int drawFramebuffer = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int readFramebuffer = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        BlendState blend = BlendState.capture();
        boolean depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            var viewport = stack.mallocInt(4);
            var clip = stack.mallocInt(4);
            GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
            GL11.glGetIntegerv(GL11.GL_SCISSOR_BOX, clip);
            RenderSystem.disableScissor();
            RenderSystem.disableDepthTest();
            RenderSystem.disableCull();
            try {
                draw.run();
            } finally {
                GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, drawFramebuffer);
                GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readFramebuffer);
                RenderSystem.viewport(viewport.get(0), viewport.get(1), viewport.get(2), viewport.get(3));
                blend.restore();
                if (depth) {
                    RenderSystem.enableDepthTest();
                } else {
                    RenderSystem.disableDepthTest();
                }
                if (cull) {
                    RenderSystem.enableCull();
                } else {
                    RenderSystem.disableCull();
                }
                RenderSystem.enableScissor(clip.get(0), clip.get(1), clip.get(2), clip.get(3));
                if (!scissor) {
                    RenderSystem.disableScissor();
                }
            }
        }
    }
}
//?}
