package com.newarsenal.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public class ArmorInvisibilityMixin {
    @Inject(
        method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/EntityRenderState;FF)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void newArsenal$cancelArmorWhenInvisible(
        PoseStack poseStack,
        SubmitNodeCollector collector,
        int light,
        EntityRenderState renderState,
        float limbSwing,
        float limbSwingAmount,
        CallbackInfo ci
    ) {
        if (renderState.isInvisible) {
            ci.cancel();
        }
    }
}
