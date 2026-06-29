package com.newarsenal.item;

import com.newarsenal.NewArsenal;
import com.newarsenal.legendary.FearmongerConfig;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.component.Weapon;

public class ModItems {
    public static final ResourceKey<Item> SCYTHE_KEY = ResourceKey.create(Registries.ITEM, NewArsenal.id("scythe"));
    public static final ResourceKey<Item> ANCHORBLADE_KEY = ResourceKey.create(Registries.ITEM, NewArsenal.id("anchorblade"));
    public static final ResourceKey<Item> AMARITE_SWORD_KEY = ResourceKey.create(Registries.ITEM, NewArsenal.id("amarite_sword"));
    public static final ResourceKey<Item> ASHEN_SPEAR_KEY = ResourceKey.create(Registries.ITEM, NewArsenal.id("ashen_spear"));
    public static final ResourceKey<Item> WICKED_SCYTHE_KEY = ResourceKey.create(Registries.ITEM, NewArsenal.id("wicked_scythe"));
    public static final ResourceKey<Item> FIRELIGHT_KEY = ResourceKey.create(Registries.ITEM, NewArsenal.id("firelight"));
    public static final ResourceKey<Item> EXCALIBUR_MORGAN_KEY = ResourceKey.create(Registries.ITEM, NewArsenal.id("excalibur_morgan"));
    public static final ResourceKey<Item> TWINISTER_KEY = ResourceKey.create(Registries.ITEM, NewArsenal.id("twinister"));
    public static final ResourceKey<Item> CACTUS_HAMMER_KEY = ResourceKey.create(Registries.ITEM, NewArsenal.id("cactus_hammer"));
    public static final ResourceKey<Item> TELEPATHY_COMPASS_KEY = ResourceKey.create(Registries.ITEM, NewArsenal.id("telepathycompass"));
    public static final ResourceKey<Item> FEARMONGER_KEY = ResourceKey.create(Registries.ITEM, NewArsenal.id("fearmonger"));

    public static final Item SCYTHE = Registry.register(
        BuiltInRegistries.ITEM,
        SCYTHE_KEY,
        new ScytheItem(
            ModTiers.SCYTHE,
            3.0F,
            -4.0F,
            new Item.Properties()
                .setId(SCYTHE_KEY)
                .stacksTo(1)
                .durability(2031)
                .fireResistant()
        )
    );

    public static final Item ANCHORBLADE = Registry.register(
        BuiltInRegistries.ITEM,
        ANCHORBLADE_KEY,
        new AnchorbladeItem(
            ModTiers.ANCHORBLADE,
            3.0F,
            -4.0F,
            new Item.Properties()
                .setId(ANCHORBLADE_KEY)
                .stacksTo(1)
                .durability(2031)
                .fireResistant()
        )
    );

    private static Item.Properties baseWeaponProps(ResourceKey<Item> key) {
        return new Item.Properties()
            .setId(key)
            .stacksTo(1)
            .durability(2031)
            .fireResistant()
            .repairable(ModTiers.SCYTHE.repairItems())
            .enchantable(ModTiers.SCYTHE.enchantmentValue())
            .component(DataComponents.WEAPON, new Weapon(2, 0.0F))
            .component(DataComponents.TOOL, new Tool(
                List.of(Tool.Rule.deniesDrops(HolderSet.emptyNamed(BuiltInRegistries.BLOCK, ModTiers.SCYTHE.incorrectBlocksForDrops()))),
                1.0F, 1, true
            ));
    }

    private static Item.Properties legendaryDaggerProps(ResourceKey<Item> key) {
        return new Item.Properties()
            .setId(key)
            .stacksTo(1)
            .durability(FearmongerConfig.DURABILITY)
            .fireResistant()
            .repairable(ModTiers.SCYTHE.repairItems())
            .enchantable(ModTiers.SCYTHE.enchantmentValue())
            .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
            .component(DataComponents.RARITY, Rarity.EPIC)
            .component(DataComponents.WEAPON, new Weapon(1, 0.0F))
            .component(DataComponents.TOOL, new Tool(
                List.of(Tool.Rule.deniesDrops(HolderSet.emptyNamed(BuiltInRegistries.BLOCK, ModTiers.SCYTHE.incorrectBlocksForDrops()))),
                1.0F, 1, true
            ))
            .attributes(createWeaponAttributes(FearmongerConfig.BASE_DAMAGE, FearmongerConfig.ATTACK_SPEED));
    }

    public static final Item AMARITE_SWORD = Registry.register(
        BuiltInRegistries.ITEM,
        AMARITE_SWORD_KEY,
        new AmariteSwordItem(
            baseWeaponProps(AMARITE_SWORD_KEY)
                .attributes(createWeaponAttributes(8.0, -2.4))
        )
    );

    public static final Item ASHEN_SPEAR = Registry.register(
        BuiltInRegistries.ITEM,
        ASHEN_SPEAR_KEY,
        new AshenSpearItem(
            new Item.Properties()
                .setId(ASHEN_SPEAR_KEY)
                .stacksTo(1)
                .fireResistant()
                .durability(ModTiers.SCYTHE.durability())
                .repairable(ModTiers.SCYTHE.repairItems())
                .enchantable(ModTiers.SCYTHE.enchantmentValue())
                .delayedHolderComponent(DataComponents.DAMAGE_TYPE, DamageTypes.SPEAR)
                .component(DataComponents.PIERCING_WEAPON, new PiercingWeapon(
                    true, true,
                    Optional.empty(),
                    Optional.empty()
                ))
                .component(DataComponents.ATTACK_RANGE, new AttackRange(
                    2.0F, 4.5F, 2.0F, 6.5F, 0.125F, 0.5F
                ))
                .component(DataComponents.MINIMUM_ATTACK_CHARGE, 1.0F)
                .component(DataComponents.SWING_ANIMATION, new SwingAnimation(
                    SwingAnimationType.STAB, 13
                ))
                .component(DataComponents.USE_EFFECTS, new UseEffects(false, false, 1.0F))
                .component(DataComponents.WEAPON, new Weapon(1))
                .attributes(createWeaponAttributes(8.0, -2.8))
        )
    );

    public static final Item WICKED_SCYTHE = Registry.register(
        BuiltInRegistries.ITEM,
        WICKED_SCYTHE_KEY,
        new WickedScytheItem(
            baseWeaponProps(WICKED_SCYTHE_KEY)
                .attributes(createWeaponAttributes(9.0, -3.0))
        )
    );

    public static final Item FIRELIGHT = Registry.register(
        BuiltInRegistries.ITEM,
        FIRELIGHT_KEY,
        new FirelightItem(
            baseWeaponProps(FIRELIGHT_KEY)
                .attributes(createWeaponAttributes(8.0, -2.4))
        )
    );

    public static final Item EXCALIBUR_MORGAN = Registry.register(
        BuiltInRegistries.ITEM,
        EXCALIBUR_MORGAN_KEY,
        new ExcaliburMorganItem(
            baseWeaponProps(EXCALIBUR_MORGAN_KEY)
                .attributes(createWeaponAttributes(11.0, -2.8))
        )
    );

    public static final Item TWINISTER = Registry.register(
        BuiltInRegistries.ITEM,
        TWINISTER_KEY,
        new TwinisterItem(
            baseWeaponProps(TWINISTER_KEY)
                .attributes(createWeaponAttributes(10.0, -2.6))
        )
    );

    public static final Item TELEPATHY_COMPASS = Registry.register(
        BuiltInRegistries.ITEM,
        TELEPATHY_COMPASS_KEY,
        new TelepathyCompassItem(
            new Item.Properties()
                .setId(TELEPATHY_COMPASS_KEY)
                .stacksTo(1)
        )
    );

    public static final Item CACTUS_HAMMER = Registry.register(
        BuiltInRegistries.ITEM,
        CACTUS_HAMMER_KEY,
        new CactusHammerItem(
            baseWeaponProps(CACTUS_HAMMER_KEY)
                .attributes(createWeaponAttributes(12.0, -3.2))
        )
    );

    public static final Item FEARMONGER = Registry.register(
        BuiltInRegistries.ITEM,
        FEARMONGER_KEY,
        new FearmongerItem(legendaryDaggerProps(FEARMONGER_KEY))
    );

    private static ItemAttributeModifiers createWeaponAttributes(double damage, double speed) {
        return ItemAttributeModifiers.builder()
            .add(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(
                    Item.BASE_ATTACK_DAMAGE_ID,
                    damage,
                    AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.MAINHAND
            )
            .add(
                Attributes.ATTACK_SPEED,
                new AttributeModifier(
                    Item.BASE_ATTACK_SPEED_ID,
                    speed,
                    AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.MAINHAND
            )
            .build();
    }

    public static void register() {}
}
