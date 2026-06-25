package com.newarsenal.client.trail;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.OutputTarget;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public abstract class TrailProvider {
    private static final double EPSILON = 1.0E-8;
    private static final Vec3 X_VEC = new Vec3(1, 0, 0);
    private static final Vec3 Y_VEC = new Vec3(0, 1, 0);
    private static final Vec3 Z_VEC = new Vec3(0, 0, 1);

    private static final Identifier TRAIL_TEXTURE = Identifier.fromNamespaceAndPath("new-arsenal", "textures/trail.png");
    private static RenderType trailRenderType;

    public final Entity entity;
    public final TrailBuffer buffer;

    protected TrailProvider(Entity entity) {
        this.entity = entity;
        this.buffer = new TrailBuffer(getTrailMaxLength());
    }

    public static RenderType getRenderType() {
        if (trailRenderType == null) {
            trailRenderType = RenderType.create("ashen_spear_trail",
                    RenderSetup.builder(RenderPipelines.ENERGY_SWIRL)
                            .withTexture("Sampler0", TRAIL_TEXTURE)
                            .sortOnUpload()
                            .setOutputTarget(OutputTarget.MAIN_TARGET)
                            .createRenderSetup());
        }
        return trailRenderType;
    }

    public abstract Vec3 getTrailPosition(float partialTick);

    public abstract boolean isTrailAlive();

    public boolean isTrailGrowing() {
        return entity.tickCount > 0 && entity.getDeltaMovement().lengthSqr() > 0;
    }

    public abstract int getTrailMaxLength();

    public abstract int getTrailFadeInColor();

    public abstract int getTrailFadeOutColor();

    public abstract double getTrailScale();

    public int getTrailInterpolationPoints() {
        return 1;
    }

    public double getTrailSampleMinDistance() {
        return Math.max(0.01, getTrailScale() * 0.25);
    }

    public double getTrailLifetimeTicks() {
        return Math.max(1.0, getTrailMaxLength() * 1.0);
    }

    public int getTrailMaxPointCount() {
        return Math.max(8, getTrailMaxLength() * 8);
    }

    public List<Vec3> getTrailRenderPositions(List<Vec3> points, float pTicks) {
        return points;
    }

    public void tick(float partialTick) {
        if (!entity.isAlive()) return;
        buffer.tick(this, partialTick);
    }

    public void render(PoseStack.Pose pose, VertexConsumer consumer) {
        var partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var origin = getTrailPosition(partialTick);
        var cameraLocal = Minecraft.getInstance().gameRenderer.mainCamera().position().subtract(origin);

        var points = collectRenderPoints(origin, partialTick);
        if (points.size() < 2) return;

        var smoothPoints = buildSmoothedPoints(points);
        if (smoothPoints.size() < 2) return;

        var ribbon = buildRibbonFrames(smoothPoints, cameraLocal);
        if (ribbon.size() < 2) return;

        drawRibbon(ribbon, pose.pose(), consumer);
    }

    private List<Vec3> collectRenderPoints(Vec3 origin, float partialTick) {
        var points = new ArrayList<Vec3>(buffer.size() + 1);

        if (isTrailAlive()) {
            points.add(Vec3.ZERO);
        }

        for (var point : buffer) {
            if (point != null) {
                points.add(point.subtract(origin));
            }
        }

        return compactPoints(getTrailRenderPositions(points, partialTick));
    }

    private List<Vec3> buildSmoothedPoints(List<Vec3> points) {
        if (points.size() < 3) return points;

        var smooth = new ArrayList<Vec3>();

        for (int i = 0; i < points.size() - 1; i++) {
            var p0 = points.get(Math.max(0, i - 1));
            var p1 = points.get(i);
            var p2 = points.get(i + 1);
            var p3 = points.get(Math.min(points.size() - 1, i + 2));

            if (smooth.isEmpty()) {
                smooth.add(p1);
            }

            int subdivisions = getSegmentSubdivisions(p1, p2);
            for (int j = 1; j <= subdivisions; j++) {
                float t = j / (float) (subdivisions + 1);
                smooth.add(catmullromVec(t, p0, p1, p2, p3));
            }

            smooth.add(p2);
        }

        return compactPoints(smooth);
    }

    private int getSegmentSubdivisions(Vec3 p1, Vec3 p2) {
        int base = Math.max(0, getTrailInterpolationPoints());
        var segmentLength = p1.distanceTo(p2);
        var width = Math.max(0.02, getTrailScale());
        var adaptive = Mth.clamp((int) Math.floor(segmentLength / (width * 0.75)), 0, 8);
        return Math.max(base, adaptive);
    }

    private List<RibbonFrame> buildRibbonFrames(List<Vec3> points, Vec3 cameraLocal) {
        var frames = new ArrayList<RibbonFrame>(points.size());
        var fallbackTangent = Z_VEC;

        for (int i = 0; i < points.size(); i++) {
            var current = points.get(i);
            var previous = points.get(Math.max(0, i - 1));
            var next = points.get(Math.min(points.size() - 1, i + 1));

            var tangent = safeNormalize(next.subtract(previous), fallbackTangent);
            if (tangent.lengthSqr() > EPSILON) {
                fallbackTangent = tangent;
            }

            var view = cameraLocal.subtract(current);
            var side = tangent.cross(view);

            if (side.lengthSqr() < EPSILON) {
                side = tangent.cross(Y_VEC);
            }
            if (side.lengthSqr() < EPSILON) {
                side = tangent.cross(X_VEC);
            }

            side = safeNormalize(side, X_VEC);
            if (side.lengthSqr() < EPSILON) {
                continue;
            }

            var progress = i / (double) Math.max(1, points.size() - 1);
            var taper = 1.0 - progress * progress;
            var halfWidth = Math.max(0.0015, getTrailScale() * taper);
            var offset = side.scale(halfWidth);

            frames.add(new RibbonFrame(current.add(offset), current.subtract(offset)));
        }

        return frames;
    }

    private void drawRibbon(List<RibbonFrame> ribbon, org.joml.Matrix4f matrix4f, VertexConsumer consumer) {
        var startColor = new Color(getTrailFadeInColor(), true);
        var endColor = new Color(getTrailFadeOutColor(), true);

        for (int i = 0; i < ribbon.size() - 1; i++) {
            var current = ribbon.get(i);
            var next = ribbon.get(i + 1);

            var t0 = i / (float) (ribbon.size() - 1);
            var t1 = (i + 1) / (float) (ribbon.size() - 1);

            var c0 = blend(startColor, endColor, t0);
            var c1 = blend(startColor, endColor, t1);

            drawQuadGradient(consumer, matrix4f,
                    next.left, current.left, current.right, next.right,
                    c1, c0);
        }
    }

    private List<Vec3> compactPoints(List<Vec3> points) {
        var compacted = new ArrayList<Vec3>(points.size());

        for (var point : points) {
            if (point == null || !Double.isFinite(point.x) || !Double.isFinite(point.y) || !Double.isFinite(point.z)) {
                continue;
            }

            if (compacted.isEmpty() || compacted.get(compacted.size() - 1).distanceToSqr(point) > EPSILON) {
                compacted.add(point);
            }
        }

        return compacted;
    }

    private Vec3 safeNormalize(Vec3 vector, Vec3 fallback) {
        if (vector.lengthSqr() > EPSILON) {
            return vector.normalize();
        }
        if (fallback.lengthSqr() > EPSILON) {
            return fallback.normalize();
        }
        return Z_VEC;
    }

    private static Vec3 catmullromVec(float f, Vec3 v1, Vec3 v2, Vec3 v3, Vec3 v4) {
        return new Vec3(
                Mth.catmullrom(f, (float) v1.x, (float) v2.x, (float) v3.x, (float) v4.x),
                Mth.catmullrom(f, (float) v1.y, (float) v2.y, (float) v3.y, (float) v4.y),
                Mth.catmullrom(f, (float) v1.z, (float) v2.z, (float) v3.z, (float) v4.z)
        );
    }

    private static Color blend(Color a, Color b, double t) {
        t = Mth.clamp(t, 0, 1);
        int blendedRed = Mth.lerpInt((float) t, a.getRed(), b.getRed());
        int blendedGreen = Mth.lerpInt((float) t, a.getGreen(), b.getGreen());
        int blendedBlue = Mth.lerpInt((float) t, a.getBlue(), b.getBlue());
        int blendedAlpha = Mth.lerpInt((float) t, a.getAlpha(), b.getAlpha());
        return new Color(blendedRed, blendedGreen, blendedBlue, blendedAlpha);
    }

    private static void drawQuadGradient(VertexConsumer consumer, org.joml.Matrix4f mat,
                                          Vec3 p1, Vec3 p2, Vec3 p3, Vec3 p4,
                                          Color c1, Color c2) {
        int light = 0xF000F0;

        float dx = (float) (p3.x + p4.x - p1.x - p2.x);
        float dy = (float) (p3.y + p4.y - p1.y - p2.y);
        float dz = (float) (p3.z + p4.z - p1.z - p2.z);
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float nx = len > 0 ? dx / len : 0;
        float ny = len > 0 ? dy / len : 1;
        float nz = len > 0 ? dz / len : 0;

        vertex(consumer, mat, (float) p1.x, (float) p1.y, (float) p1.z, c1, 0, 0, light, nx, ny, nz);
        vertex(consumer, mat, (float) p2.x, (float) p2.y, (float) p2.z, c1, 1, 0, light, nx, ny, nz);
        vertex(consumer, mat, (float) p3.x, (float) p3.y, (float) p3.z, c2, 1, 1, light, nx, ny, nz);
        vertex(consumer, mat, (float) p4.x, (float) p4.y, (float) p4.z, c2, 0, 1, light, nx, ny, nz);
    }

    private static void vertex(VertexConsumer consumer, org.joml.Matrix4f mat,
                                float x, float y, float z,
                                Color c,
                                float u, float v,
                                int light,
                                float nx, float ny, float nz) {
        consumer.addVertex(mat, x, y, z)
                .setColor(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha())
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(nx, ny, nz);
    }

    private record RibbonFrame(Vec3 left, Vec3 right) {
    }
}
