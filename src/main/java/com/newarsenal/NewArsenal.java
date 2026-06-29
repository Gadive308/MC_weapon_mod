package com.newarsenal;

import com.newarsenal.attachment.ModAttachments;
import com.newarsenal.effect.ModEffects;
import com.newarsenal.entity.ModEntities;
import com.newarsenal.index.ModDamageTypes;
import com.newarsenal.index.ModSounds;
import com.newarsenal.item.ModDataComponents;
import com.newarsenal.item.ModItems;
import com.newarsenal.legendary.LegendaryWeaponManager;
import com.newarsenal.networking.ModNetworking;
import com.newarsenal.util.FirelightHandler;
import com.newarsenal.util.ManaHandler;
import com.newarsenal.util.ModTags;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NewArsenal implements ModInitializer {
    public static final String MOD_ID = "new-arsenal";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ResourceKey<CreativeModeTab> ARSENAL_TAB_KEY = ResourceKey.create(
        Registries.CREATIVE_MODE_TAB, id("arsenal")
    );

    @Override
    public void onInitialize() {
        ModDataComponents.register();
        ModItems.register();
        ModEntities.register();
        ModEffects.register();
        ModSounds.register();
        ModDamageTypes.register();
        ModTags.initialize();
        ModAttachments.initialize();
        ModNetworking.initialize();
        LegendaryWeaponManager.initialize();
        FirelightHandler.initialize();
        ManaHandler.initialize();

        Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            ARSENAL_TAB_KEY,
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 2)
                .title(Component.translatable("creativetab.new-arsenal.new_arsenal_tab"))
                .icon(() -> new ItemStack(ModItems.SCYTHE))
                .displayItems((parameters, output) -> {
                    output.accept(ModItems.SCYTHE);
                    output.accept(ModItems.ANCHORBLADE);
                    output.accept(ModItems.AMARITE_SWORD);
                    output.accept(ModItems.ASHEN_SPEAR);
                    output.accept(ModItems.WICKED_SCYTHE);
                    output.accept(ModItems.FIRELIGHT);
                    output.accept(ModItems.EXCALIBUR_MORGAN);
                    output.accept(ModItems.TWINISTER);
                    output.accept(ModItems.CACTUS_HAMMER);
                    output.accept(ModItems.TELEPATHY_COMPASS);
                    output.accept(ModItems.FEARMONGER);
                })
                .build()
        );

        LOGGER.info("New Arsenal initialized!");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
