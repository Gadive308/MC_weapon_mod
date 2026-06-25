package com.newarsenal.mixin;

import com.newarsenal.effect.ModEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class StunMixin {
    @Inject(at = @At("HEAD"), method = "attack", cancellable = true)
    private void onPlayerAttack(Entity target, CallbackInfo ci) {
        if (((Player)(Object)this).hasEffect(ModEffects.STUN)) {
            ci.cancel();
        }
    }
}
