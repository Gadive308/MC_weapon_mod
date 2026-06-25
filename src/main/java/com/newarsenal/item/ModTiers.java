package com.newarsenal.item;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ToolMaterial;

public class ModTiers {
    public static final ToolMaterial SCYTHE = new ToolMaterial(
        BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
        2031,
        9.0F,
        4.0F,
        15,
        ItemTags.NETHERITE_TOOL_MATERIALS
    );

    public static final ToolMaterial ANCHORBLADE = new ToolMaterial(
        BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
        2031,
        12.0F,
        4.0F,
        15,
        ItemTags.NETHERITE_TOOL_MATERIALS
    );
}
