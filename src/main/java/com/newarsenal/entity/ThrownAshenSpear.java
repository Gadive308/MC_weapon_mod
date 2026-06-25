package com.newarsenal.entity;

import com.newarsenal.entity.ModEntities;
import com.newarsenal.item.ModItems;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownAshenSpear extends ThrownTrident implements ItemSupplier {

    private final IntOpenHashSet piercedEntities = new IntOpenHashSet();
    private int lifetime = 20;

    public ThrownAshenSpear(
        EntityType<? extends ThrownAshenSpear> entityType,
        Level level
    ) {
        super(entityType, level);
    }

    public ThrownAshenSpear(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.THROWN_ASHEN_SPEAR, level);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
        this.setOwner(owner);
        this.setPickupItemStack(stack.copy());
        this.pickup = Pickup.ALLOWED;
    }

    public ThrownAshenSpear(
        Level level,
        double x,
        double y,
        double z,
        ItemStack stack
    ) {
        super(ModEntities.THROWN_ASHEN_SPEAR, level);
        this.setPos(x, y, z);
        this.setPickupItemStack(stack.copy());
        this.pickup = Pickup.ALLOWED;
    }

    public ThrownAshenSpear setLifetime(int lifetime) {
        this.lifetime = lifetime;
        return this;
    }

    @Override
    public ItemStack getItem() {
        return this.getPickupItemStackOrigin();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.ASHEN_SPEAR);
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
                    new DustParticleOptions(0xB38EF3, 1.2F),
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.3,
                    this.getY() + (this.random.nextDouble() - 0.5) * 0.3,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.3,
                    0.0, 0.0, 0.0
                );
            }
        }
    }

    @Override
    public byte getPierceLevel() {
        return 100;
    }

    @Override
    protected EntityHitResult findHitEntity(Vec3 start, Vec3 end) {
        return ProjectileUtil.getEntityHitResult(
            this.level(),
            this,
            start,
            end,
            this.getBoundingBox()
                .expandTowards(this.getDeltaMovement())
                .inflate(1.0),
            entity ->
                this.canHitEntity(entity) &&
                !this.piercedEntities.contains(entity.getId())
        );
    }

    @Override
    protected Collection<EntityHitResult> findHitEntities(
        Vec3 start,
        Vec3 end
    ) {
        if (this.piercedEntities.size() >= this.getPierceLevel() + 1) {
            return List.of();
        }
        return ProjectileUtil.getManyEntityHitResult(
            this.level(),
            this,
            start,
            end,
            this.getBoundingBox()
                .expandTowards(this.getDeltaMovement())
                .inflate(1.0),
            entity ->
                this.canHitEntity(entity) &&
                !this.piercedEntities.contains(entity.getId()),
            false
        );
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        boolean firstHit = this.piercedEntities.isEmpty();
        float damage = firstHit ? 12.0F : 8.0F;
        Entity owner = this.getOwner();
        DamageSource damageSource = this.damageSources().trident(
            this,
            owner == null ? this : owner
        );

        Level level = this.level();
        if (level instanceof ServerLevel serverLevel) {
            damage = EnchantmentHelper.modifyDamage(
                serverLevel,
                this.getWeaponItem(),
                target,
                damageSource,
                damage
            );
        }

        if (firstHit) {
            this.setCritArrow(true);
        }

        if (target.hurtOrSimulate(damageSource, damage)) {
            if (level instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffectsWithItemSourceOnBreak(
                    serverLevel,
                    target,
                    damageSource,
                    this.getWeaponItem(),
                    s -> {}
                );
            }

            if (target instanceof LivingEntity livingTarget) {
                this.doKnockback(livingTarget, damageSource);
                this.doPostHurtEffects(livingTarget);
            }
        }

        this.piercedEntities.add(target.getId());
        if (this.piercedEntities.size() >= this.getPierceLevel() + 1) {
            this.discard();
            return;
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        this.piercedEntities.clear();
        this.discard();
    }
}
