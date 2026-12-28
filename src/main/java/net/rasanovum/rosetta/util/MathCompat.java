package net.rasanovum.rosetta.util;

/** Matches the removed Mth overloads, including reversed bounds and floating-point edge cases. */
public final class MathCompat {
    private MathCompat() {}

    public static int clamp(int value, int min, int max) {
        return Math.min(Math.max(value, min), max);
    }

    public static long clamp(long value, long min, long max) {
        return Math.min(Math.max(value, min), max);
    }

    public static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }

    public static double clamp(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }
}
