package com.newarsenal.client.mixin;

import com.newarsenal.item.AshenSpearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public class ArmPoseMixin {

    @Inject(method = "setupAnim", at = @At("HEAD"))
    private void newArsenal$setSpearArmPose(HumanoidRenderState state, CallbackInfo ci) {
        ItemStack rightHand = state.rightHandItemStack;
        if (rightHand.getItem() instanceof AshenSpearItem) {
            boolean isCharging = state.isUsingItem
                && state.useItemHand == InteractionHand.MAIN_HAND
                && state.mainArm == HumanoidArm.RIGHT
                || state.useItemHand == InteractionHand.OFF_HAND
                && state.mainArm == HumanoidArm.LEFT;
            isCharging = isCharging && useTimeAtLeast(10);
            state.rightArmPose = isCharging ? ArmPose.THROW_TRIDENT : ArmPose.SPEAR;
        }

        ItemStack leftHand = state.leftHandItemStack;
        if (leftHand.getItem() instanceof AshenSpearItem) {
            boolean isCharging = state.isUsingItem
                && state.useItemHand == InteractionHand.MAIN_HAND
                && state.mainArm == HumanoidArm.LEFT
                || state.useItemHand == InteractionHand.OFF_HAND
                && state.mainArm == HumanoidArm.RIGHT;
            isCharging = isCharging && useTimeAtLeast(10);
            state.leftArmPose = isCharging ? ArmPose.THROW_TRIDENT : ArmPose.SPEAR;
        }
    }

    private static boolean useTimeAtLeast(int ticks) {
        Player player = Minecraft.getInstance().player;
        if (player == null || !player.isUsingItem()) return false;
        ItemStack useItem = player.getUseItem();
        if (!(useItem.getItem() instanceof AshenSpearItem)) return false;
        return useItem.getUseDuration(player) - player.getUseItemRemainingTicks() >= ticks;
    }
}
