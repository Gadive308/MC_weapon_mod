package com.newarsenal.mixin;

import com.newarsenal.effect.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobStunMixin {
    @Inject(at = @At("HEAD"), method = "doHurtTarget", cancellable = true)
    private void onDoHurtTarget(ServerLevel level, Entity target, CallbackInfoReturnable<Boolean> cir) {
        if (((Mob)(Object)this).hasEffect(ModEffects.STUN)) {
            cir.setReturnValue(false);
        }
    }
}
