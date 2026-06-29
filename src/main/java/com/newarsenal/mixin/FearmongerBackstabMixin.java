package com.newarsenal.mixin;

import com.newarsenal.item.ModItems;
import com.newarsenal.legendary.BackstabUtil;
import com.newarsenal.legendary.FearmongerConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class FearmongerBackstabMixin {
    @Unique
    private boolean newArsenal$fearmongerBackstab;

    @Inject(method = "attack", at = @At("HEAD"))
    private void newArsenal$detectFearmongerBackstab(Entity target, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        ItemStack stack = player.getMainHandItem();
        this.newArsenal$fearmongerBackstab = stack.is(ModItems.FEARMONGER)
            && target instanceof LivingEntity living
            && BackstabUtil.isBehindTarget(player, living);
    }

    @ModifyArg(
        method = "attack",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
        index = 1
    )
    private float newArsenal$doubleFearmongerBackstab(float damage) {
        return this.newArsenal$fearmongerBackstab ? damage * FearmongerConfig.BACKSTAB_DAMAGE_MULTIPLIER : damage;
    }

    @Inject(method = "attack", at = @At("RETURN"))
    private void newArsenal$clearFearmongerBackstab(Entity target, CallbackInfo ci) {
        this.newArsenal$fearmongerBackstab = false;
    }
}
