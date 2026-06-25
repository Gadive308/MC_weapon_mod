package com.newarsenal.item;

import com.newarsenal.attachment.BackWeaponData;
import com.newarsenal.attachment.FirelightData;
import com.newarsenal.attachment.ModAttachments;
import com.newarsenal.index.ModSounds;
import java.util.Optional;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FirelightItem extends Item {
    private static final int GREEN = 0xBEF7E1;
    private static final float SMALL_PARTICLE_SCALE = 0.4F;
    private static final float BIG_PARTICLE_SCALE = 1.0F;

    public FirelightItem(Properties properties) {
        super(properties);
    }

    @Override
    public float getAttackDamageBonus(Entity target, float damage, DamageSource source) {
        if (source.getEntity() instanceof Player player && target.getUUID() != null) {
            ItemStack stack = player.getMainHandItem();
            if (stack.is(this)) {
                FirelightData data = player.getAttached(ModAttachments.FIRELIGHT_MARK);
                if (data != null && data.markedTarget().isPresent()
                    && data.markedTarget().get().equals(target.getUUID())
                    && data.stage() >= 2) {
                    return damage * 0.25F;
                }
            }
        }
        return 0.0F;
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level().isClientSide()) return;

        if (!(attacker instanceof Player player)) {
            super.hurtEnemy(stack, target, attacker);
            return;
        }

        FirelightData data = player.getAttached(ModAttachments.FIRELIGHT_MARK);
        boolean sameMarked = data != null && data.markedTarget().isPresent()
            && data.markedTarget().get().equals(target.getUUID());

        if (sameMarked && data.stage() >= 2) {
            player.setAttached(ModAttachments.FIRELIGHT_MARK, new FirelightData());
            attacker.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                ModSounds.ITEM_FIRELIGHT_CRITICAL_HIT, SoundSource.PLAYERS, 1.0F, 1.0F);
        } else if (sameMarked && data.stage() == 1) {
            long time = player.level().getGameTime();
            player.setAttached(ModAttachments.FIRELIGHT_MARK, new FirelightData(Optional.of(target.getUUID()), time, 2));
            spawnMarkParticles((ServerLevel) attacker.level(), target, BIG_PARTICLE_SCALE, 12, 0.6, 0.4, 0.6);
            attacker.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                ModSounds.ITEM_FIRELIGHT_HIT, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (target.isAlive()) {
                attacker.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                    ModSounds.ITEM_FIRELIGHT_TARGET, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        } else {
            long time = player.level().getGameTime();
            player.setAttached(ModAttachments.FIRELIGHT_MARK, new FirelightData(Optional.of(target.getUUID()), time, 1));
            spawnMarkParticles((ServerLevel) attacker.level(), target, SMALL_PARTICLE_SCALE, 6, 0.3, 0.2, 0.3);
            attacker.level().playSound(null, target.getX(), target.getY(), target.getZ(),
                ModSounds.ITEM_FIRELIGHT_HIT, SoundSource.PLAYERS, 1.0F, 1.0F);
        }

        BackWeaponData backData = player.getAttached(ModAttachments.BACK_WEAPON);
        if (backData != null && backData.backWeapon() == stack) {
            player.setAttached(ModAttachments.BACK_WEAPON, new BackWeaponData(stack, backData.holdingBackWeapon()));
        }

        super.hurtEnemy(stack, target, attacker);
    }

    public static void spawnMarkParticles(ServerLevel level, LivingEntity target, float scale, int count, double spreadX, double spreadY, double spreadZ) {
        Vec3 pos = new Vec3(target.getX(), target.getY() + target.getBbHeight() + 0.5, target.getZ());
        DustParticleOptions dust = new DustParticleOptions(GREEN, scale);
        for (int i = 0; i < count; i++) {
            double dx = (level.getRandom().nextDouble() - 0.5) * spreadX;
            double dy = (level.getRandom().nextDouble() - 0.5) * spreadY;
            double dz = (level.getRandom().nextDouble() - 0.5) * spreadZ;
            level.sendParticles(dust, pos.x + dx, pos.y + dy, pos.z + dz, 1, 0, 0, 0, 0);
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return false;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return 0;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0;
    }
}
