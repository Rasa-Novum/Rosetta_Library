package net.rasanovum.rosetta.event;

import com.mojang.blaze3d.vertex.PoseStack;
//? if >=26.1
/*import net.minecraft.client.Minecraft;*/
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ClientRenderHooks {
    private static final List<Callbacks> CALLBACKS = new CopyOnWriteArrayList<>();

    private static volatile HudWrapper hud = (graphics, partialTick, render) -> render.run();

    private ClientRenderHooks() {}

    public static void register(Callbacks callbacks) {
        if (callbacks == null) throw new IllegalArgumentException("callbacks cannot be null");
        CALLBACKS.add(callbacks);
    }

    /** The first wrapper runs outermost. Call render before returning. */
    public static synchronized void wrapHud(HudWrapper wrapper) {
        Objects.requireNonNull(wrapper);
        HudWrapper previous = hud;
        hud = (graphics, tick, render) -> previous.wrap(graphics, tick, () -> wrapper.wrap(graphics, tick, render));
    }

    public static void renderHud(GuiGraphics graphics, float partialTick, Runnable render) {
        hud.wrap(graphics, partialTick, render);
    }

    @FunctionalInterface
    public interface HudWrapper {
        void wrap(GuiGraphics graphics, float partialTick, Runnable render);
    }

    //? if >=26.4 {
    /*public static void renderHud(GuiGraphics graphics) {
        renderHud(graphics, graphics.deltaTracker().getGameTimeDeltaPartialTick(false));
    }
    *///?}

    public static void renderHud(GuiGraphics graphics, float tickDelta) {
        CALLBACKS.forEach(c -> c.renderHud(graphics, tickDelta));
    }

    //? if >=26.1 {
    /*public static void renderWorld(PoseStack poseStack) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.player != null) {
            renderWorld(poseStack, minecraft.level, minecraft.player,
                    minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false), null);
        }
    }
    *///?}

    public static void renderWorld(PoseStack poseStack, ClientLevel level, Player player, float tickDelta, Frustum frustum) {
        CALLBACKS.forEach(c -> c.renderWorld(poseStack, level, player, tickDelta, frustum));
    }

    public interface Callbacks {
        default void renderHud(GuiGraphics graphics, float tickDelta) {}
        default void renderWorld(PoseStack poseStack, ClientLevel level, Player player, float tickDelta, Frustum frustum) {}
    }
}
