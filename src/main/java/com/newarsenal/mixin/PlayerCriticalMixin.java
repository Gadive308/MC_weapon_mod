package com.newarsenal.mixin;

import com.newarsenal.item.ModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerCriticalMixin {
    private boolean newArsenal$stabCrit;

    @Shadow
    private boolean canCriticalAttack(Entity target) { return false; }

    @Inject(method = "stabAttack", at = @At("HEAD"))
    private void newArsenal$calcStabCrit(EquipmentSlot slot, Entity target, float damage, boolean hasDamage, boolean isPiercing, boolean isRiding, CallbackInfoReturnable<Boolean> cir) {
        ItemStack weapon = ((Player) (Object) this).getItemBySlot(slot);
        this.newArsenal$stabCrit = weapon.is(ModItems.ASHEN_SPEAR) && this.canCriticalAttack(target);
    }

    @ModifyArg(
        method = "stabAttack",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
        index = 1
    )
    private float newArsenal$stabCritDamage(float damage) {
        if (this.newArsenal$stabCrit) {
            return damage * 1.5F;
        }
        return damage;
    }

}
