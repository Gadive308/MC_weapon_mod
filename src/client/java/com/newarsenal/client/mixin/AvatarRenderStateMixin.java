package com.newarsenal.client.mixin;

import com.newarsenal.client.BackWeaponAccess;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements BackWeaponAccess {
    @Unique
    private final ItemStackRenderState newArsenal$backWeaponItem = new ItemStackRenderState();
    @Unique
    private ItemStack newArsenal$backWeaponStack = ItemStack.EMPTY;

    @Override
    public ItemStackRenderState newArsenal$backWeaponItem() { return newArsenal$backWeaponItem; }

    @Override
    public ItemStack newArsenal$backWeaponStack() { return newArsenal$backWeaponStack; }

    @Override
    public void newArsenal$backWeaponStack(ItemStack stack) { newArsenal$backWeaponStack = stack; }
}
