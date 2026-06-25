package com.newarsenal.client.mixin;

import com.newarsenal.attachment.BackWeaponData;
import com.newarsenal.attachment.ModAttachments;
import com.newarsenal.client.BackWeaponAccess;
import com.newarsenal.client.mixin.accessor.ItemModelResolverAccessor;
import com.newarsenal.client.mixin.accessor.ItemStackRenderStateAccessor;
import com.newarsenal.item.AmariteSwordItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {

    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
        at = @At("TAIL")
    )
    private void newArsenal$extractBackWeapon(
        Avatar entity,
        AvatarRenderState renderState,
        float tickDelta,
        CallbackInfo ci
    ) {
        if (!(entity instanceof Player player)) return;

        BackWeaponData data = player.getAttached(ModAttachments.BACK_WEAPON);
        ItemStack backWeapon =
            data != null && !data.holdingBackWeapon()
                ? data.backWeapon()
                : ItemStack.EMPTY;

        BackWeaponAccess accessor = (BackWeaponAccess) (Object) renderState;
        accessor.newArsenal$backWeaponStack(backWeapon);

        ItemStackRenderState weaponState = accessor.newArsenal$backWeaponItem();
        if (!backWeapon.isEmpty()) {
            ItemStack visualStack = backWeapon.copy();
            visualStack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);

            ItemModelResolverAccessor resolver = (ItemModelResolverAccessor) this;
            resolver
                .getItemModelResolver()
                .updateForLiving(
                    weaponState,
                    visualStack,
                    ItemDisplayContext.THIRD_PERSON_LEFT_HAND,
                    (LivingEntity) entity
                );

            ItemStackRenderStateAccessor stateAccess =
                (ItemStackRenderStateAccessor) (Object) weaponState;
            ItemStackRenderState.LayerRenderState[] layers =
                stateAccess.getLayers();
            int count = stateAccess.getActiveLayerCount();
            for (int i = 0; i < count; i++) {
                layers[i].setItemTransform(ItemTransform.NO_TRANSFORM);
            }
        } else {
            weaponState.clear();
        }

        ItemStack mainHandItem = entity.getItemInHand(InteractionHand.MAIN_HAND);
        if (mainHandItem.getItem() instanceof AmariteSwordItem && !entity.isUsingItem()) {
            HumanoidArm mainArm = entity.getMainArm();
            ItemStack offHandItem = entity.getItemInHand(InteractionHand.OFF_HAND);
            HumanoidModel.ArmPose otherArmPose = offHandItem.isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;

            if (mainArm == HumanoidArm.RIGHT) {
                renderState.rightArmPose = HumanoidModel.ArmPose.CROSSBOW_HOLD;
                renderState.leftArmPose = otherArmPose;
            } else {
                renderState.leftArmPose = HumanoidModel.ArmPose.CROSSBOW_HOLD;
                renderState.rightArmPose = otherArmPose;
            }
        }
    }
}
