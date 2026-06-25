package com.newarsenal.client;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemStack;

public interface BackWeaponAccess {
    ItemStackRenderState newArsenal$backWeaponItem();
    ItemStack newArsenal$backWeaponStack();
    void newArsenal$backWeaponStack(ItemStack stack);
}
