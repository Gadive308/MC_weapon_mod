package com.newarsenal.legendary;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class FearmongerParticleManager {
    private static final DustParticleOptions CURSED_DUST = new DustParticleOptions(FearmongerConfig.CURSED_PURPLE, 0.65F);
    private static final DustParticleOptions BRIGHT_DUST = new DustParticleOptions(FearmongerConfig.BRIGHT_PURPLE, 1.15F);

    private FearmongerParticleManager() {}

    public static void ambient(ServerLevel level, LivingEntity entity) {
        if (level.getGameTime() % 10 != 0) {
            return;
        }
        level.sendParticles(
            CURSED_DUST,
            entity.getX() + (level.getRandom().nextDouble() - 0.5) * 0.45,
            entity.getY() + entity.getBbHeight() * 0.45 + level.getRandom().nextDouble() * 0.25,
            entity.getZ() + (level.getRandom().nextDouble() - 0.5) * 0.45,
            1,
            0.0, 0.0, 0.0, 0.0
        );
    }

    public static void shadowstepBurst(ServerLevel level, Vec3 pos) {
        level.sendParticles(BRIGHT_DUST, pos.x, pos.y + 0.2, pos.z, 45, 0.8, 0.35, 0.8, 0.02);
        level.sendParticles(CURSED_DUST, pos.x, pos.y + 0.1, pos.z, 80, 1.8, 0.15, 1.8, 0.0);
    }

    public static void darknessField(ServerLevel level, Vec3 pos) {
        level.sendParticles(CURSED_DUST, pos.x, pos.y + 0.15, pos.z, 100, 3.0, 0.2, 3.0, 0.0);
    }

    public static DustParticleOptions phantomTrail() {
        return BRIGHT_DUST;
    }
}
