package com.newarsenal.client.mixin;

import com.newarsenal.client.trail.TrailManager;
import com.newarsenal.entity.ThrownAshenSpear;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    @Inject(method = "addEntity", at = @At("TAIL"))
    private void newArsenal$onAddEntity(Entity entity, CallbackInfo ci) {
        if (entity instanceof ThrownAshenSpear spear) {
            TrailManager.addTrail(spear);
        }
    }
}
