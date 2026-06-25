package com.newarsenal.client.trail;

import com.newarsenal.entity.ThrownAshenSpear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

public class TrailManager {
    private static final Map<Integer, TrailProvider> activeTrails = new HashMap<>();

    public static void addTrail(ThrownAshenSpear spear) {
        int id = spear.getId();
        if (!activeTrails.containsKey(id)) {
            activeTrails.put(id, new ThrownAshenSpearTrail(spear));
        }
    }

    public static void onLevelTick(ClientLevel level) {
        var partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);

        activeTrails.entrySet().removeIf(entry -> {
            var trail = entry.getValue();
            if (!trail.entity.isAlive()) {
                return true;
            }
            trail.tick(partialTick);
            return false;
        });
    }

    public static void onWorldRender(com.mojang.blaze3d.vertex.PoseStack poseStack,
                                      Vec3 cameraPos,
                                      SubmitNodeCollector collector) {
        if (activeTrails.isEmpty()) return;

        var renderType = TrailProvider.getRenderType();

        for (var trail : activeTrails.values()) {
            if (trail.buffer.isEmpty()) continue;

            var partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
            var trailPos = trail.getTrailPosition(partialTick);
            var dist = trailPos.distanceToSqr(cameraPos);
            if (dist > 4096) continue;

            poseStack.pushPose();
            poseStack.translate(trailPos.x - cameraPos.x, trailPos.y - cameraPos.y, trailPos.z - cameraPos.z);
            collector.order(0).submitCustomGeometry(poseStack, renderType, (pose, consumer) -> {
                trail.render(pose, consumer);
            });
            poseStack.popPose();
        }
    }

    public static void onWorldUnload() {
        activeTrails.clear();
    }
}
