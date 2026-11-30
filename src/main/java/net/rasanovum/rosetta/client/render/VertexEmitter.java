package net.rasanovum.rosetta.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Emits textured and line vertices with explicit normals across Minecraft versions. */
public final class VertexEmitter {
    private static final int FULL_BRIGHT = 0xF000F0;

    private VertexEmitter() {}

    public static void fullBright(PoseStack.Pose pose, VertexConsumer consumer,
                                  float x, float y, float z, float red, float green, float blue, float alpha,
                                  float u, float v, float normalX, float normalY, float normalZ) {
        lit(pose, consumer, x, y, z, red, green, blue, alpha, u, v, FULL_BRIGHT, normalX, normalY, normalZ);
    }

    public static void fullBright(VertexConsumer consumer,
                                  float x, float y, float z, float red, float green, float blue, float alpha,
                                  float u, float v, float normalX, float normalY, float normalZ) {
        lit(consumer, x, y, z, red, green, blue, alpha, u, v, FULL_BRIGHT, normalX, normalY, normalZ);
    }

    public static void lit(PoseStack.Pose pose, VertexConsumer consumer,
                           float x, float y, float z, float red, float green, float blue, float alpha,
                           float u, float v, int light, float normalX, float normalY, float normalZ) {
        //? if <1.21 {
        /*consumer.vertex(pose.pose(), x, y, z).color(red, green, blue, alpha).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), normalX, normalY, normalZ).endVertex();
        *///?} else {
        consumer.addVertex(pose, x, y, z).setColor(red, green, blue, alpha).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, normalX, normalY, normalZ);
        //?}
    }

    public static void lit(VertexConsumer consumer,
                           float x, float y, float z, float red, float green, float blue, float alpha,
                           float u, float v, int light, float normalX, float normalY, float normalZ) {
        //? if <1.21 {
        /*consumer.vertex(x, y, z).color(red, green, blue, alpha).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(normalX, normalY, normalZ).endVertex();
        *///?} else {
        consumer.addVertex(x, y, z).setColor(red, green, blue, alpha).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(normalX, normalY, normalZ);
        //?}
    }

    public static void line(PoseStack.Pose pose, VertexConsumer consumer,
                            float x, float y, float z, int red, int green, int blue, int alpha,
                            float normalX, float normalY, float normalZ) {
        //? if <1.21 {
        /*consumer.vertex(pose.pose(), x, y, z).color(red, green, blue, alpha)
                .normal(pose.normal(), normalX, normalY, normalZ).endVertex();
        *///?} else {
        consumer.addVertex(pose, x, y, z).setColor(red, green, blue, alpha)
                .setNormal(pose, normalX, normalY, normalZ);
        //?}
    }

    public static void line(PoseStack.Pose pose, VertexConsumer consumer,
                            float x, float y, float z, float red, float green, float blue, float alpha,
                            float normalX, float normalY, float normalZ) {
        //? if <1.21 {
        /*consumer.vertex(pose.pose(), x, y, z).color(red, green, blue, alpha)
                .normal(pose.normal(), normalX, normalY, normalZ).endVertex();
        *///?} else {
        consumer.addVertex(pose, x, y, z).setColor(red, green, blue, alpha)
                .setNormal(pose, normalX, normalY, normalZ);
        //?}
    }
}
