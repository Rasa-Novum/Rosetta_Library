package net.rasanovum.rosetta.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
//? if >=1.19.3 {
import net.minecraft.world.item.CreativeModeTabs;
import net.rasanovum.rosetta.mixin.client.CreativeModeTabsAccessor;
//?}
//? if >=1.21 {
import java.util.List;
//?} else if >=1.19.3 {
/*import net.minecraft.world.item.CreativeModeTab;
*///?}

public final class ClientCompat {
    private ClientCompat() {}

    public static SimpleSoundInstance uiSound(SoundEvent sound, float pitch) {
        //? if >=26.4 {
        /*return uiSound(Holder.direct(sound), pitch);
        *///?} else {
        return SimpleSoundInstance.forUI(sound, pitch);
        //?}
    }

    public static SimpleSoundInstance uiSound(Holder<SoundEvent> sound, float pitch) {
        //? if >=26.4 {
        /*return SimpleSoundInstance.forUI(sound, pitch, 0.25f);
        *///?} else {
        return uiSound(sound.value(), pitch);
        //?}
    }

    /** Before 1.19.3 tabs populate on demand, so there is no cache to refresh. */
    public static boolean refreshCreativeTabs(Minecraft minecraft) {
        //? if <1.19.3 {
        /*return false;
        *///?} else {
        var connection = minecraft.getConnection();
        if (connection == null || minecraft.level == null) return false;

        var registries = minecraft.level.registryAccess();
        boolean operatorItems = minecraft.player != null && minecraft.player.canUseGameMasterBlocks()
                && minecraft.options.operatorItemsTab().get();
        CreativeModeTabsAccessor.rosetta$setCachedParameters(null);
        if (!CreativeModeTabs.tryRebuildTabContents(connection.enabledFeatures(), operatorItems, registries)) return false;

        //? if <1.21 {
        /*CreativeModeTabs.allTabs().forEach(CreativeModeTab::rebuildSearchTree);
        *///?} else {
        var items = List.copyOf(CreativeModeTabs.searchTab().getSearchTabDisplayItems());
        var searchTrees = connection.searchTrees();
        searchTrees.updateCreativeTooltips(registries, items);
        searchTrees.updateCreativeTags(items);
        //?}
        return true;
        //?}
    }

    public static boolean autoJump(Options options) {
        //? if <1.19 {
        /*return options.autoJump;
        *///?} else {
        return options.autoJump().get();
        //?}
    }

    public static void setAutoJump(Options options, boolean enabled) {
        //? if <1.19 {
        /*options.autoJump = enabled;
        *///?} else {
        options.autoJump().set(enabled);
        //?}
    }

    public static float fovEffectScale(Options options) {
        //? if <1.19 {
        /*return (float) options.fovEffectScale;
        *///?} else {
        return options.fovEffectScale().get().floatValue();
        //?}
    }

    public static Screen screen(Minecraft minecraft) {
        //? if >=26.2 {
        /*return minecraft.gui.screen();
        *///?} else {
        return minecraft.screen;
        //?}
    }

    public static void setScreen(Minecraft minecraft, Screen screen) {
        //? if >=26.2 {
        /*minecraft.gui.setScreen(screen);
        *///?} else {
        minecraft.setScreen(screen);
        //?}
    }

    public static Camera mainCamera(Minecraft minecraft) {
        //? if >=26.2 {
        /*return minecraft.gameRenderer.mainCamera();
        *///?} else {
        return minecraft.gameRenderer.getMainCamera();
        //?}
    }

    public static boolean isHudHidden(Minecraft minecraft) {
        //? if >=26.2 {
        /*return minecraft.gameRenderer.gameRenderState().guiRenderState.isHudHidden;
        *///?} else {
        return minecraft.options.hideGui;
        //?}
    }

    public static boolean showDebugScreen(Minecraft minecraft) {
        //? if <1.21 {
        /*return minecraft.options.renderDebug;
        *///?} else {
        return minecraft.getDebugOverlay().showDebugScreen();
        //?}
    }

    public static ResourceLocation getPlayerSkin(Minecraft minecraft, Player player) {
        //? if <1.19 {
        /*return player instanceof AbstractClientPlayer clientPlayer
                ? clientPlayer.getSkinTextureLocation()
                : net.minecraft.client.resources.DefaultPlayerSkin.getDefaultSkin(player.getUUID());
        *///?} else if <1.21 {
        /*return minecraft.getSkinManager().getInsecureSkinLocation(player.getGameProfile());
        *///?} else {
        //? if >=26.1 {
        /*return ((AbstractClientPlayer) player).getSkin().body().texturePath();
        *///?} else {
        return minecraft.getSkinManager().getInsecureSkin(player.getGameProfile()).texture();
        //?}
        //?}
    }

    public static DynamicTexture dynamicTexture(String label, com.mojang.blaze3d.platform.NativeImage image) {
        //? if >=26.1 {
        /*return new DynamicTexture(() -> label, image);
        *///?} else {
        return new DynamicTexture(image);
        //?}
    }

    public static void releaseTexture(TextureManager manager, ResourceLocation id) {
        //? if <1.20 {
        /*var texture = manager.getTexture(id, null);
        // Forge 1.18.2 and 1.19.2 release only the GL ID. setPixels(null) also closes the image.
        if (texture instanceof DynamicTexture dynamic) dynamic.setPixels(null);
        *///?}
        manager.release(id);
    }

    public static ResourceLocation registerTexture(TextureManager textureManager, String namespace, String label, DynamicTexture texture) {
        //? if >=26.1 {
        /*return registerTexture(textureManager, RegistryCompat.getLocation(namespace, label), texture);
        *///?} else {
        return textureManager.register(label, texture);
        //?}
    }

    /** Register under the exact ID supplied by the caller on every loader. */
    public static ResourceLocation registerTexture(TextureManager manager, ResourceLocation id, DynamicTexture texture) {
        //? if >=26.4 {
        /*manager.registerProvider(id, texture);
        // Realize the lazy entry so release and replacement close it even before first draw.
        manager.getTexture(id);
        *///?} else {
        manager.register(id, texture);
        //?}
        return id;
    }

    public static int nativeImageGetPixel(com.mojang.blaze3d.platform.NativeImage image, int x, int y) {
        //? if >=26.1 {
        /*return image.getPixel(x, y);
        *///?} else {
        return image.getPixelRGBA(x, y);
        //?}
    }

    public static void nativeImageSetPixel(com.mojang.blaze3d.platform.NativeImage image, int x, int y, int color) {
        //? if >=26.1 {
        /*image.setPixel(x, y, color);
        *///?} else {
        image.setPixelRGBA(x, y, color);
        //?}
    }

    /** Mouse buttons use 0 for left, 1 for right and 2 for middle. */
    public static int mouseButtonIndex(int nativeButton) {
        //? if >=26.3 {
        /*return switch (nativeButton) {
            case 1 -> 0;
            case 2 -> 2;
            case 3 -> 1;
            default -> nativeButton - 1;
        };
        *///?} else {
        return nativeButton;
        //?}
    }

    public static long windowHandle(com.mojang.blaze3d.platform.Window window) {
        //? if >=26.1 {
        /*return window.handle();
        *///?} else {
        return window.getWindow();
        //?}
    }

    public static net.minecraft.world.phys.Vec3 cameraPosition(net.minecraft.client.Camera camera) {
        //? if >=26.1 {
        /*return camera.position();
        *///?} else {
        return camera.getPosition();
        //?}
    }

    public static void putVertex(PoseStack.Pose pose, VertexConsumer consumer, float x, float y, float z, int red, int green, int blue, int alpha) {
        //? if <1.21 {
        /*consumer.vertex(pose.pose(), x, y, z).color(red, green, blue, alpha).endVertex();
        *///?} else {
        consumer.addVertex(pose, x, y, z).setColor(red, green, blue, alpha);
        //?}
    }
}
