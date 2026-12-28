package net.rasanovum.rosetta.client.render;

//? if >=26.1 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.rasanovum.rosetta.util.RegistryCompat;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

class GuiPipelineRegressionTest {
    private record Draw(CompatGuiElementRenderState.Pipeline guiPipeline) implements CompatGuiElementRenderState {
        @Override public void buildVertices(VertexConsumer vertices) {}
        @Override public ScreenRectangle bounds() { return null; }
        @Override public ScreenRectangle scissorArea() { return null; }
        @Override public TextureSetup textureSetup() { return TextureSetup.noTexture(); }
    }

    @Test
    void drawsShareOneGuiPipelineAndKeepTheOriginalGpuPipeline() {
        var id = RegistryCompat.getLocation("rosetta:test");
        var gpu = GpuCompat.quads(RenderPipeline.builder(), DefaultVertexFormat.POSITION_TEX_COLOR)
                .withLocation(id).withVertexShader(id).withFragmentShader(id).build();
        var material = new CompatGuiElementRenderState.Pipeline(gpu);
        var first = new Draw(material).pipeline();
        assertSame(first, new Draw(material).pipeline());
        //? if >=26.4 {
        assertSame(gpu, first.pipeline());
        //?} else {
        assertSame(gpu, first);
        //?}
    }
}
*///?}
