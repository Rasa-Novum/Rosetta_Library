package net.rasanovum.rosetta.client.render;

//? if >=26.1 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
//? if >=26.2 {
import net.minecraft.client.renderer.SubmitNodeCollector;
//?} else {
import net.minecraft.client.renderer.MultiBufferSource;
//?}

public abstract class CompatPictureInPictureRenderer<S extends PictureInPictureRenderState> extends PictureInPictureRenderer<S> {
    //? if >=26.2 {
    protected CompatPictureInPictureRenderer() {}

    @Override
    protected final void renderToTexture(S state, PoseStack poseStack, SubmitNodeCollector collector) {
    //?} else {
    protected CompatPictureInPictureRenderer(MultiBufferSource.BufferSource bufferSource) {
        super(bufferSource);
    }

    @Override
    protected final void renderToTexture(S state, PoseStack poseStack) {
    //?}
        render(state, poseStack, PictureInPictureCompat.targets(this));
    }

    protected abstract void render(S state, PoseStack poseStack, PictureInPictureCompat.Targets targets);
}
*///?}
