package com.newarsenal.client.mixin;

import com.newarsenal.client.BackWeaponAccess;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CapeLayer.class)
public class CapeLayerMixin {
    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V", at = @At("HEAD"))
    private void newArsenal$clampCapeRotations(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState renderState, float limbSwing, float limbSwingAmount, CallbackInfo ci) {
        ItemStack backWeapon = ((BackWeaponAccess)(Object)renderState).newArsenal$backWeaponStack();
        if (backWeapon.isEmpty()) return;

        renderState.capeLean = Mth.clamp(renderState.capeLean, 0.0F, 40.0F);
        renderState.capeFlap = Mth.clamp(renderState.capeFlap, -6.0F, 0.0F);
    }
}
