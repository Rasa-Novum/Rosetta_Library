package net.rasanovum.rosetta.client;

import net.minecraft.client.player.LocalPlayer;
//? if >=26.1 {
/*import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import net.rasanovum.rosetta.mixin.client.ClientInputAccessor;
*///?}

/** Movement axes after vanilla input processing. Positive values mean forward and left. */
public final class ClientInputCompat {
    private ClientInputCompat() {}

    public static float forward(LocalPlayer player) {
        //? if >=26.1 {
        /*return player.input.getMoveVector().y;
        *///?} else {
        return player.input.forwardImpulse;
        //?}
    }

    public static float left(LocalPlayer player) {
        //? if >=26.1 {
        /*return player.input.getMoveVector().x;
        *///?} else {
        return player.input.leftImpulse;
        //?}
    }

    public static boolean jumping(LocalPlayer player) {
        //? if >=26.1 {
        /*return player.input.keyPresses.jump();
        *///?} else {
        return player.input.jumping;
        //?}
    }

    /** Replace the axes and buttons. Legacy input has no sprint button, so set the player state directly. */
    public static void set(LocalPlayer player, float forward, float left, boolean jump, boolean crouch, boolean sprint) {
        var input = player.input;
        //? if >=26.1 {
        /*input.keyPresses = new Input(forward > 0, forward < 0, left > 0, left < 0, jump, crouch, sprint);
        *///?} else {
        input.up = forward > 0;
        input.down = forward < 0;
        input.left = left > 0;
        input.right = left < 0;
        input.jumping = jump;
        input.shiftKeyDown = crouch;
        player.setSprinting(sprint);
        //?}
        setAxes(player, forward, left);
    }

    /** Scale existing impulses without changing button state or normalizing a second time. */
    public static void scale(LocalPlayer player, float forwardScale, float leftScale) {
        setAxes(player, forward(player) * forwardScale, left(player) * leftScale);
    }

    private static void setAxes(LocalPlayer player, float forward, float left) {
        //? if >=26.1 {
        /*((ClientInputAccessor) player.input).rosetta$setMoveVector(new Vec2(left, forward));
        *///?} else {
        player.input.forwardImpulse = forward;
        player.input.leftImpulse = left;
        //?}
    }
}
