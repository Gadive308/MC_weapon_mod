package com.newarsenal.item;

import com.newarsenal.entity.ThrownAshenSpear;
import com.newarsenal.index.ModSounds;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;

public class AshenSpearItem extends Item implements ProjectileItem {
    public AshenSpearItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return stack.has(ModDataComponents.ASHEN_SPEAR_CHARGING) ? ItemUseAnimation.TRIDENT : ItemUseAnimation.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.nextDamageWillBreak() || player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.FAIL;
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int timeLeft) {
        if (!(entity instanceof Player player)) return;

        int useTime = this.getUseDuration(stack, entity) - timeLeft;

        if (level.isClientSide() && useTime >= 10) {
            stack.set(ModDataComponents.ASHEN_SPEAR_CHARGING, Unit.INSTANCE);
            stack.set(DataComponents.USE_EFFECTS, new UseEffects(true, true, 0.2F));
        }

        if (useTime < 50) return;

        if (level.isClientSide()) {
            stack.remove(ModDataComponents.ASHEN_SPEAR_CHARGING);
            stack.set(DataComponents.USE_EFFECTS, new UseEffects(false, false, 1.0F));
        }
        player.stopUsingItem();

        if (!level.isClientSide()) {
            player.getCooldowns().addCooldown(new ItemStack(this), 30);
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return false;

        if (level.isClientSide()) {
            stack.remove(ModDataComponents.ASHEN_SPEAR_CHARGING);
            stack.set(DataComponents.USE_EFFECTS, new UseEffects(false, false, 1.0F));
        }

        int useTime = this.getUseDuration(stack, entity) - timeLeft;
        if (useTime < 1) return false;
        if (useTime >= 50) return false;

        if (stack.nextDamageWillBreak()) return false;

        boolean shortThrow = useTime < 10;

        player.awardStat(Stats.ITEM_USED.get(this));

        if (level instanceof ServerLevel serverLevel) {
            stack.hurtWithoutBreaking(1, player);

            ThrownAshenSpear spear = new ThrownAshenSpear(serverLevel, player, stack.copy())
                .setLifetime(shortThrow ? 2 : 20);
            spear.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.75F, 1.0F);

            if (player.hasInfiniteMaterials()) {
                spear.pickup = spear.pickup.CREATIVE_ONLY;
            }

            serverLevel.addFreshEntity(spear);
            serverLevel.playSound(
                null, player.getX(), player.getY(), player.getZ(),
                shortThrow ? ModSounds.ITEM_ASHEN_SPEAR_THROW_SHORT : ModSounds.ITEM_ASHEN_SPEAR_THROW_LONG,
                SoundSource.PLAYERS, 1.0F, 1.0F
            );

            player.getCooldowns().addCooldown(new ItemStack(this), 30);
        }

        return true;
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        ThrownAshenSpear spear = new ThrownAshenSpear(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1));
        spear.pickup = AbstractArrow.Pickup.ALLOWED;
        return spear;
    }
}
