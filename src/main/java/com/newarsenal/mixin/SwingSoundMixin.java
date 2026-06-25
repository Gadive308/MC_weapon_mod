package com.newarsenal.mixin;

import com.newarsenal.index.ModSounds;
import com.newarsenal.item.AshenSpearItem;
import com.newarsenal.util.PlayerAttackStrengthAccess;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class SwingSoundMixin {
    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("RETURN"))
    private void newArsenal$onSwing(InteractionHand hand, boolean bl, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof Player player)) return;

        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof AshenSpearItem)) return;

        float strength = ((PlayerAttackStrengthAccess) player).newArsenal$getLastAttackStrength();
        boolean isFullyCharged = strength > 0.9F;
        boolean isCritical = isFullyCharged && player.fallDistance > 0.0F && !player.onGround()
            && !player.isInWater() && !player.hasEffect(MobEffects.BLINDNESS) && !player.isPassenger();

        player.playSound(
            isCritical ? ModSounds.ITEM_ASHEN_SPEAR_CRITICAL_HIT : ModSounds.ITEM_ASHEN_SPEAR_HIT
        );
    }
}
