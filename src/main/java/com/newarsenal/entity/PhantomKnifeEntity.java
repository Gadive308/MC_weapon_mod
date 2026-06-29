package com.newarsenal.entity;

import com.newarsenal.index.ModSounds;
import com.newarsenal.item.ModItems;
import com.newarsenal.legendary.FearmongerConfig;
import com.newarsenal.legendary.FearmongerParticleManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class PhantomKnifeEntity extends ThrownTrident implements ItemSupplier {
    private int lifetime = FearmongerConfig.PHANTOM_KNIFE_LIFETIME_TICKS;

    public PhantomKnifeEntity(EntityType<? extends PhantomKnifeEntity> entityType, Level level) {
        super(entityType, level);
        this.pickup = Pickup.DISALLOWED;
    }

    public PhantomKnifeEntity(Level level, LivingEntity owner, ItemStack displayStack) {
        super(ModEntities.PHANTOM_KNIFE, level);
        this.setPos(owner.getX(), owner.getEyeY() - 0.15, owner.getZ());
        this.setOwner(owner);
        this.setPickupItemStack(displayStack.copyWithCount(1));
        this.pickup = Pickup.DISALLOWED;
    }

    @Override
    public ItemStack getItem() {
        return this.getPickupItemStackOrigin();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.FEARMONGER);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.tickCount > this.lifetime) {
            this.discard();
            return;
        }

        if (this.level().isClientSide() && !this.isInGround() && this.isAlive()) {
            for (int i = 0; i < 3; i++) {
                this.level().addParticle(
                    FearmongerParticleManager.phantomTrail(),
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.25,
                    this.getY() + (this.random.nextDouble() - 0.5) * 0.25,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.25,
                    0.0, 0.0, 0.0
                );
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        DamageSource damageSource = this.damageSources().trident(this, owner == null ? this : owner);

        if (target.hurtOrSimulate(damageSource, FearmongerConfig.PHANTOM_KNIFE_DAMAGE) && target instanceof LivingEntity livingTarget) {
            livingTarget.addEffect(new MobEffectInstance(MobEffects.POISON, FearmongerConfig.PHANTOM_KNIFE_POISON_TICKS, 0, false, true, true));
            livingTarget.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, FearmongerConfig.PHANTOM_KNIFE_SLOWNESS_TICKS, 0, false, true, true));
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.playSound(null, livingTarget.getX(), livingTarget.getY(), livingTarget.getZ(), ModSounds.ITEM_FEARMONGER_STAB, SoundSource.PLAYERS, 1.0F, 1.2F);
            }
        }
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        this.discard();
    }
}
