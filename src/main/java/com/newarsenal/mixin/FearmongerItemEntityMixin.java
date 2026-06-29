package com.newarsenal.mixin;

import com.newarsenal.item.ModItems;
import com.newarsenal.legendary.LegendaryWeaponManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public class FearmongerItemEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void newArsenal$returnDroppedFearmonger(CallbackInfo ci) {
        ItemEntity itemEntity = (ItemEntity) (Object) this;
        ItemStack stack = itemEntity.getItem();
        if (!stack.is(ModItems.FEARMONGER) || !(itemEntity.level() instanceof ServerLevel level)) {
            return;
        }

        if (LegendaryWeaponManager.handleDroppedStack(level, stack)) {
            itemEntity.discard();
            ci.cancel();
        }
    }

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void newArsenal$preventFearmongerPickup(Player player, CallbackInfo ci) {
        ItemEntity itemEntity = (ItemEntity) (Object) this;
        ItemStack stack = itemEntity.getItem();
        if (!stack.is(ModItems.FEARMONGER) || !(itemEntity.level() instanceof ServerLevel level)) {
            return;
        }

        if (LegendaryWeaponManager.handleDroppedStack(level, stack)) {
            itemEntity.discard();
            ci.cancel();
        }
    }
}
