package com.newarsenal.mixin;

import com.newarsenal.attachment.BackWeaponData;
import com.newarsenal.attachment.ModAttachments;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Inventory.class)
public class InventoryMixin {
    @Shadow @Final public Player player;

    @Inject(method = "getSelectedItem", at = @At("HEAD"), cancellable = true)
    private void newArsenal$getSelectedItem(CallbackInfoReturnable<ItemStack> cir) {
        BackWeaponData data = player.getAttached(ModAttachments.BACK_WEAPON);
        if (data != null && data.holdingBackWeapon() && !data.backWeapon().isEmpty()) {
            cir.setReturnValue(data.backWeapon());
        }
    }

    @Inject(method = "setSelectedSlot", at = @At("HEAD"))
    private void newArsenal$setSelectedSlot(int slot, CallbackInfo ci) {
    }

    @Inject(method = "pickSlot", at = @At("HEAD"))
    private void newArsenal$pickSlot(int slot, CallbackInfo ci) {
    }

    @Inject(method = "addAndPickItem", at = @At("HEAD"))
    private void newArsenal$addAndPickItem(ItemStack stack, CallbackInfo ci) {
    }
}
