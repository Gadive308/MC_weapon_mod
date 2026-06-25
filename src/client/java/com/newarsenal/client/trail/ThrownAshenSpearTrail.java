package com.newarsenal.client.trail;

import com.newarsenal.entity.ThrownAshenSpear;
import net.minecraft.world.phys.Vec3;

public class ThrownAshenSpearTrail extends TrailProvider {
    private static final int FADE_IN_COLOR = 0xFFCC88FF;
    private static final int FADE_OUT_COLOR = 0x00CC88FF;
    private static final int MAX_LENGTH = 12;
    private static final double SCALE = 0.25;

    public ThrownAshenSpearTrail(ThrownAshenSpear entity) {
        super(entity);
    }

    @Override
    public Vec3 getTrailPosition(float partialTick) {
        var offset = entity.getDeltaMovement().normalize().scale(-0.25);
        return entity.getPosition(partialTick).add(offset);
    }

    @Override
    public boolean isTrailAlive() {
        return entity.isAlive();
    }

    @Override
    public boolean isTrailGrowing() {
        return isTrailAlive() && entity.getDeltaMovement().lengthSqr() > 0.001;
    }

    @Override
    public int getTrailMaxLength() {
        return MAX_LENGTH;
    }

    @Override
    public int getTrailFadeInColor() {
        return FADE_IN_COLOR;
    }

    @Override
    public int getTrailFadeOutColor() {
        return FADE_OUT_COLOR;
    }

    @Override
    public double getTrailScale() {
        return SCALE;
    }
}
