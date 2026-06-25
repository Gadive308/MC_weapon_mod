package com.newarsenal.mixin;

import com.newarsenal.util.PlayerAttackStrengthAccess;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerAttackStrengthMixin implements PlayerAttackStrengthAccess {
    @Unique
    private float newArsenal$lastAttackStrength;

    @Inject(method = "resetOnlyAttackStrengthTicker", at = @At("HEAD"))
    private void newArsenal$captureAttackStrength(CallbackInfo ci) {
        this.newArsenal$lastAttackStrength = ((Player)(Object)this).getAttackStrengthScale(0.5F);
    }

    @Override
    public float newArsenal$getLastAttackStrength() {
        return this.newArsenal$lastAttackStrength;
    }
}
