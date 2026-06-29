package com.newarsenal.legendary;

public final class FearmongerConfig {
    public static final double BASE_DAMAGE = 6.0;
    public static final double ATTACK_SPEED = -2.4;
    public static final int DURABILITY = 4096;

    public static final double BACKSTAB_DOT_THRESHOLD = -0.55;
    public static final float BACKSTAB_DAMAGE_MULTIPLIER = 2.0F;

    public static final String SHADOWSTEP_ABILITY_ID = "fearmonger_shadowstep";
    public static final int SHADOWSTEP_COOLDOWN_TICKS = 15 * 20;
    public static final double SHADOWSTEP_RANGE = 20.0;
    public static final double DARKNESS_FIELD_RADIUS = 3.0;
    public static final int DARKNESS_DURATION_TICKS = 7 * 20;
    public static final int INVISIBILITY_DURATION_TICKS = 3 * 20;

    public static final String PHANTOM_KNIFE_ABILITY_ID = "fearmonger_phantom_knife";
    public static final int PHANTOM_KNIFE_COOLDOWN_TICKS = 8 * 20;
    public static final float PHANTOM_KNIFE_DAMAGE = 6.0F;
    public static final int PHANTOM_KNIFE_POISON_TICKS = 4 * 20;
    public static final int PHANTOM_KNIFE_SLOWNESS_TICKS = 4 * 20;
    public static final int PHANTOM_KNIFE_LIFETIME_TICKS = 35;
    public static final float PHANTOM_KNIFE_SPEED = 3.2F;
    public static final float PHANTOM_KNIFE_INACCURACY = 0.0F;

    public static final int CURSED_PURPLE = 0x3A0B5B;
    public static final int BRIGHT_PURPLE = 0x9D4DFF;

    private FearmongerConfig() {}
}
