package com.newarsenal.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.newarsenal.entity.PhantomKnifeEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;

public class PhantomKnifeRenderer extends EntityRenderer<PhantomKnifeEntity, PhantomKnifeRenderState> {
    private final net.minecraft.client.renderer.item.ItemModelResolver itemModelResolver;

    public PhantomKnifeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemModelResolver = context.getItemModelResolver();
    }

    @Override
    public PhantomKnifeRenderState createRenderState() {
        return new PhantomKnifeRenderState();
    }

    @Override
    public void extractRenderState(PhantomKnifeEntity entity, PhantomKnifeRenderState state, float tickDelta) {
        super.extractRenderState(entity, state, tickDelta);
        this.itemModelResolver.updateForNonLiving(state.item, entity.getItem(), ItemDisplayContext.NONE, entity);
        state.yRot = entity.getYRot(tickDelta);
        state.xRot = entity.getXRot(tickDelta);
    }

    @Override
    public void submit(PhantomKnifeRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(0.9F, 0.9F, 0.9F);
        poseStack.mulPose(Axis.YP.rotationDegrees(state.yRot - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(state.xRot - 45.0F));
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }
}
