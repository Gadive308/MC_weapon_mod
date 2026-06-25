package com.newarsenal.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.newarsenal.client.BackWeaponAccess;
import com.newarsenal.item.AmariteSwordItem;
import com.newarsenal.item.AnchorbladeItem;
import com.newarsenal.item.AshenSpearItem;
import com.newarsenal.item.ExcaliburMorganItem;
import com.newarsenal.item.FirelightItem;
import com.newarsenal.item.ScytheItem;
import com.newarsenal.item.TwinisterItem;
import com.newarsenal.item.WickedScytheItem;
import com.newarsenal.util.ModTags;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.TridentItem;

public class BackWeaponRenderLayer
    extends RenderLayer<AvatarRenderState, PlayerModel>
{

    public BackWeaponRenderLayer(
        RenderLayerParent<AvatarRenderState, PlayerModel> parent
    ) {
        super(parent);
    }

    @Override
    public void submit(
        PoseStack poseStack,
        SubmitNodeCollector collector,
        int light,
        AvatarRenderState renderState,
        float limbSwing,
        float limbSwingAmount
    ) {
        if (renderState.isInvisible) return;

        BackWeaponAccess accessor = (BackWeaponAccess) (Object) renderState;
        ItemStack backWeapon = accessor.newArsenal$backWeaponStack();
        if (backWeapon.isEmpty()) return;

        poseStack.pushPose();

        float r = Mth.clamp(renderState.capeLean, 0.0F, 40.0F);
        float q = Mth.clamp(renderState.capeFlap, -6.0F, 0.0F);
        float s = Mth.clamp(renderState.capeLean2, -20.0F, 20.0F);

        float zOffset = 0.05F;
        if (renderState.showCape) zOffset += 0.05F;
        if (!renderState.chestEquipment.isEmpty()) zOffset += 0.05F;
        poseStack.translate(0.0F, 0.0F, zOffset);

        poseStack.mulPose(Axis.XP.rotationDegrees(6.0F + r / 2.0F + q));
        poseStack.mulPose(Axis.ZP.rotationDegrees(s / 2.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - s / 2.0F));

        Item item = backWeapon.getItem();
        if (
            item instanceof ScytheItem ||
            item instanceof AnchorbladeItem ||
            item instanceof AmariteSwordItem ||
            item instanceof AshenSpearItem ||
            item instanceof WickedScytheItem ||
            item instanceof ExcaliburMorganItem ||
            item instanceof TwinisterItem
        ) {
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.translate(0.0, 0.2, 0.11);
            poseStack.scale(1.6F, 1.6F, 1.6F);
        } else if (item instanceof FirelightItem) {
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
            poseStack.mulPose(Axis.XP.rotationDegrees(-45.0F));
            poseStack.translate(0.15, -0.3, 0.15);
            poseStack.scale(1.3F, 1.3F, 1.3F);
        } else if (item instanceof TridentItem) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
            poseStack.translate(0.65, 1.42, 0.43);
            poseStack.scale(1.1F, 1.1F, 1.1F);
        } else if (item instanceof MaceItem) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
            poseStack.translate(0.3, -0.08, -0.1);
        } else if (backWeapon.is(ModTags.SPEARS)) {
            poseStack.translate(0.0, 0.2, -0.1);
            poseStack.scale(1.5F, 1.5F, 1.5F);
        } else if (item instanceof BowItem || item instanceof CrossbowItem) {
            poseStack.translate(0.0, 0.37, -0.1);
            poseStack.scale(1.1F, 1.1F, 1.1F);
        } else if (
            backWeapon.is(ModTags.VANILLA_SWORDS) ||
            backWeapon.is(ModTags.VANILLA_AXES) ||
            backWeapon.is(ModTags.VANILLA_PICKAXES) ||
            backWeapon.is(ModTags.VANILLA_SHOVELS) ||
            backWeapon.is(ModTags.VANILLA_HOES)
        ) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            poseStack.translate(0.4, 0.0, -0.1);
            poseStack.scale(1.1F, 1.1F, 1.1F);
        } else {
            poseStack.translate(0.0, 0.3, -0.1);
        }

        accessor
            .newArsenal$backWeaponItem()
            .submit(
                poseStack,
                collector,
                light,
                OverlayTexture.NO_OVERLAY,
                renderState.outlineColor
            );

        poseStack.popPose();
    }
}
