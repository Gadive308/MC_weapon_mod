package com.newarsenal.client;

public final class ClientFearmongerCooldownData {
    private static int shadowstepRemaining;
    private static int shadowstepMax;
    private static int phantomKnifeRemaining;
    private static int phantomKnifeMax;

    private ClientFearmongerCooldownData() {}

    public static void set(int shadowstepRemaining, int shadowstepMax, int phantomKnifeRemaining, int phantomKnifeMax) {
        ClientFearmongerCooldownData.shadowstepRemaining = clampCooldown(shadowstepRemaining);
        ClientFearmongerCooldownData.shadowstepMax = clampCooldown(shadowstepMax);
        ClientFearmongerCooldownData.phantomKnifeRemaining = clampCooldown(phantomKnifeRemaining);
        ClientFearmongerCooldownData.phantomKnifeMax = clampCooldown(phantomKnifeMax);
    }

    public static void tick() {
        if (shadowstepRemaining > 0) {
            shadowstepRemaining--;
        }
        if (phantomKnifeRemaining > 0) {
            phantomKnifeRemaining--;
        }
    }

    public static void reset() {
        set(0, 0, 0, 0);
    }

    public static boolean hasCooldown() {
        return shadowstepRemaining > 0 || phantomKnifeRemaining > 0;
    }

    public static int shadowstepRemaining() {
        return shadowstepRemaining;
    }

    public static int shadowstepMax() {
        return shadowstepMax;
    }

    public static int phantomKnifeRemaining() {
        return phantomKnifeRemaining;
    }

    public static int phantomKnifeMax() {
        return phantomKnifeMax;
    }

    private static int clampCooldown(int ticks) {
        return Math.max(0, ticks);
    }
}
