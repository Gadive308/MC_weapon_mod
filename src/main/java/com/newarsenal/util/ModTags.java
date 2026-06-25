package com.newarsenal.util;

import com.newarsenal.NewArsenal;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
    public static final TagKey<Item> SPEARS = TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("spears"));
    public static final TagKey<Item> VANILLA_SWORDS = vanilla("swords");
    public static final TagKey<Item> VANILLA_AXES = vanilla("axes");
    public static final TagKey<Item> VANILLA_PICKAXES = vanilla("pickaxes");
    public static final TagKey<Item> VANILLA_SHOVELS = vanilla("shovels");
    public static final TagKey<Item> VANILLA_HOES = vanilla("hoes");

    private static TagKey<Item> create(String name) {
        return TagKey.create(Registries.ITEM, NewArsenal.id(name));
    }

    private static TagKey<Item> vanilla(String name) {
        return TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace(name));
    }

    public static void initialize() {}
}
