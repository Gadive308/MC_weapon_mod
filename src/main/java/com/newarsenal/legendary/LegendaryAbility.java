package com.newarsenal.legendary;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public interface LegendaryAbility {
    String id();

    int cooldownTicks();

    boolean tryUse(ServerPlayer player, ItemStack stack);
}
