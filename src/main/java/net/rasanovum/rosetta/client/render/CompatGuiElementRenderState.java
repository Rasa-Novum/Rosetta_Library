package net.rasanovum.rosetta.client.render;

//? if >=26.1 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
//? if >=26.4
import net.minecraft.client.gui.GuiPipeline;

// Keep one Pipeline per material, shared by all its GUI draw records.
public interface CompatGuiElementRenderState extends GuiElementRenderState {
    Pipeline guiPipeline();

    //? if >=26.4 {
    record Pipeline(GuiPipeline value) {
        public Pipeline(RenderPipeline pipeline) {
            this(GuiPipeline.of(() -> pipeline));
        }
    }

    @Override
    default GuiPipeline pipeline() {
    //?} else {
    record Pipeline(RenderPipeline value) {}

    @Override
    default RenderPipeline pipeline() {
    //?}
        return guiPipeline().value();
    }
}
*///?}
