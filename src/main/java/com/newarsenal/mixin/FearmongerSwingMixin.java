package com.newarsenal.mixin;

import com.newarsenal.item.ModItems;
import com.newarsenal.legendary.ability.PhantomKnifeAbility;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class FearmongerSwingMixin {
    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Z)V", at = @At("RETURN"))
    private void newArsenal$phantomKnifeOnCrouchSwing(InteractionHand hand, boolean updateSelf, CallbackInfo ci) {
        if (hand != InteractionHand.MAIN_HAND) {
            return;
        }

        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof ServerPlayer player) || !player.isCrouching()) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        if (stack.is(ModItems.FEARMONGER)) {
            PhantomKnifeAbility.INSTANCE.tryUse(player, stack);
        }
    }
}
