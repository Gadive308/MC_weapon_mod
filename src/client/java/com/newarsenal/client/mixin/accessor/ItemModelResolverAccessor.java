package com.newarsenal.client.mixin.accessor;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntityRenderer.class)
public interface ItemModelResolverAccessor {
    @Accessor("itemModelResolver")
    ItemModelResolver getItemModelResolver();
}
