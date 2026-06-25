package com.newarsenal.item;

import com.newarsenal.attachment.BackWeaponData;
import com.newarsenal.attachment.ModAttachments;
import com.newarsenal.effect.ModEffects;
import com.newarsenal.index.ModSounds;
import com.newarsenal.util.PlayerAttackStrengthAccess;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ScytheItem extends Item {
    private static final float AOE_RADIUS = 3.0F;
    private static final float AOE_DAMAGE = 4.0F;
    private static final int STUN_DURATION = 10;
    private static final int SHIELD_COOLDOWN = 100;

    public ScytheItem(ToolMaterial material, float attackDamage, float attackSpeed, Properties properties) {
        super(buildProperties(material, properties));
    }

    private static Properties buildProperties(ToolMaterial material, Properties properties) {
        return properties
            .repairable(material.repairItems())
            .enchantable(material.enchantmentValue())
            .attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                        7.0,
                        AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                    new AttributeModifier(Item.BASE_ATTACK_SPEED_ID,
                        -3.0,
                        AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND)
                .build())
            .component(DataComponents.WEAPON, new Weapon(2, 0.0F))
            .component(DataComponents.TOOL, new Tool(
                List.of(
                    Tool.Rule.deniesDrops(HolderSet.emptyNamed(BuiltInRegistries.BLOCK, material.incorrectBlocksForDrops())),
                    Tool.Rule.minesAndDrops(HolderSet.emptyNamed(BuiltInRegistries.BLOCK, BlockTags.MINEABLE_WITH_HOE), material.speed())
                ),
                1.0F, 1, true
            ));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && context.isSecondaryUseActive()
            && context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.SMITHING_TABLE)) {
            if (!context.getLevel().isClientSide()) {
                ItemStack stack = context.getItemInHand();
                BackWeaponData backData = player.getAttached(ModAttachments.BACK_WEAPON);
                if (backData != null && ItemStack.isSameItemSameComponents(stack, backData.backWeapon())) {
                    return InteractionResult.SUCCESS_SERVER;
                }
                ScytheSkin current = ScytheSkin.fromStack(stack);
                ScytheSkin next = current.next();
                next.applyToStack(stack);
                context.getLevel().playSound(null, context.getClickedPos(), SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        return InteractionResult.SUCCESS_SERVER;
    }
    return super.useOn(context);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide()) {
            boolean isFullyCharged = true;
            if (attacker instanceof Player player) {
                isFullyCharged = ((PlayerAttackStrengthAccess) player).newArsenal$getLastAttackStrength() > 0.9F;
            }

            boolean isCritical = isFullyCharged
                && attacker.fallDistance > 0.0F
                && !attacker.onGround()
                && !attacker.isInWater()
                && !attacker.hasEffect(MobEffects.BLINDNESS)
                && !attacker.isPassenger();

            if (isCritical) {
                target.addEffect(new MobEffectInstance(ModEffects.STUN, STUN_DURATION, 0, false, true));

                if (target.isBlocking()) {
                    ItemStack activeItem = target.getUseItem();
                    target.stopUsingItem();
                    if (target instanceof Player player) {
                        player.getCooldowns().addCooldown(activeItem, SHIELD_COOLDOWN);
                    }
                }

                Vec3 pull = attacker.position().subtract(target.position()).normalize().scale(0.8);
                target.setDeltaMovement(pull.x, 0.2, pull.z);
                target.hurtMarked = true;
            } else {
                AABB box = target.getBoundingBox().inflate(AOE_RADIUS, 1.0, AOE_RADIUS);
                List<Entity> nearby = target.level().getEntities(target, box);

                for (Entity entity : nearby) {
                    if (entity != attacker && entity != target && entity instanceof LivingEntity living && living.isAlive()) {
                        living.hurt(attacker.damageSources().mobAttack(attacker), AOE_DAMAGE);
                    }
                }

                if (attacker.level() instanceof ServerLevel serverLevel) {
                    double x = attacker.getX() + -Math.sin(Math.toRadians(attacker.getYRot()));
                    double y = attacker.getY() + attacker.getBbHeight() * 0.5;
                    double z = attacker.getZ() + Math.cos(Math.toRadians(attacker.getYRot()));
                    serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
                }
            }

            target.level().playSound(null, target.getX(), target.getY(), target.getZ(), ModSounds.ITEM_SCYTHE_HIT, target.getSoundSource(), 1.0F, (float) (1.0F + attacker.getRandom().nextGaussian() / 10.0));
        }

        super.hurtEnemy(stack, target, attacker);
    }

    public enum ScytheSkin {
        DEFAULT(0),
        GILDED(1),
        CARRION(2),
        CLOWN(3),
        SCISSORS(4),
        FOLLY(5);

        public final int id;

        ScytheSkin(int id) {
            this.id = id;
        }

        public static ScytheSkin fromStack(ItemStack stack) {
            CustomModelData data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
            if (data != null) {
                Float value = data.getFloat(0);
                if (value != null) {
                    for (ScytheSkin skin : values()) {
                        if (skin.id == (int) Math.round(value)) return skin;
                    }
                }
            }
            return DEFAULT;
        }

        public void applyToStack(ItemStack stack) {
            if (this == DEFAULT) {
                stack.remove(DataComponents.CUSTOM_MODEL_DATA);
            } else {
                stack.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(List.of((float) id), List.of(), List.of(), List.of()));
            }
        }

        public ScytheSkin next() {
            ScytheSkin[] values = values();
            return values[(ordinal() + 1) % values.length];
        }
    }
}
