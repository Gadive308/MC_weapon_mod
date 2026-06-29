package com.newarsenal.legendary;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class BackstabUtil {
    private BackstabUtil() {}

    public static boolean isBehindTarget(LivingEntity attacker, LivingEntity target) {
        Vec3 targetFacing = flatten(target.getLookAngle());
        Vec3 targetToAttacker = flatten(attacker.position().subtract(target.position()));
        if (targetFacing.lengthSqr() < 1.0E-4 || targetToAttacker.lengthSqr() < 1.0E-4) {
            return false;
        }

        // Negative dot product means the attacker is behind the direction the target is facing.
        return targetFacing.normalize().dot(targetToAttacker.normalize()) <= FearmongerConfig.BACKSTAB_DOT_THRESHOLD;
    }

    private static Vec3 flatten(Vec3 vector) {
        return new Vec3(vector.x, 0.0, vector.z);
    }
}
