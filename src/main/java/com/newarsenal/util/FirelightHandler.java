package com.newarsenal.util;

import com.newarsenal.attachment.BackWeaponData;
import com.newarsenal.attachment.FirelightData;
import com.newarsenal.attachment.ModAttachments;
import com.newarsenal.index.ModSounds;
import com.newarsenal.item.ModItems;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FirelightHandler {

    private static final int GREEN = 0xBEF7E1;
    private static final float SMALL_MARK_SCALE = 0.4F;
    private static final float BIG_MARK_SCALE = 1.0F;
    private static final int MARK_DURATION_TICKS = 100;
    private static final double ABILITY_RANGE = 10.0;
    private static final Map<UUID, Boolean> WAS_CROUCHING = new HashMap<>();
    private static final Map<UUID, PendingAbility> PENDING_ABILITIES = new HashMap<>();

    private record PendingAbility(UUID targetUuid, long endTick, boolean isSpecial) {}

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerLevel world : server.getAllLevels()) {
                long gameTime = world.getGameTime();

                for (ServerPlayer player : world.players()) {
                    handleMark(world, player, gameTime);
                    handleAbility(world, player, gameTime);
                    handlePendingAbility(world, player, gameTime);
                }
            }
        });
    }

    private static void handleMark(
        ServerLevel world,
        ServerPlayer player,
        long gameTime
    ) {
        FirelightData data = player.getAttached(ModAttachments.FIRELIGHT_MARK);
        if (data == null || data.markedTarget().isEmpty()) return;

        if (gameTime - data.markTime() > MARK_DURATION_TICKS) {
            player.setAttached(
                ModAttachments.FIRELIGHT_MARK,
                new FirelightData()
            );
            return;
        }

        UUID targetUuid = data.markedTarget().get();
        Entity target = world.getEntity(targetUuid);
        if (
            target == null ||
            !target.isAlive() ||
            !(target instanceof LivingEntity living)
        ) {
            player.setAttached(
                ModAttachments.FIRELIGHT_MARK,
                new FirelightData()
            );
            return;
        }

        if (player.distanceToSqr(living) > 64.0 * 64.0) {
            player.setAttached(
                ModAttachments.FIRELIGHT_MARK,
                new FirelightData()
            );
            return;
        }

        Vec3 pos = new Vec3(
            living.getX(),
            living.getY() + living.getBbHeight() + 0.5,
            living.getZ()
        );
        int stage = data.stage();
        float scale = stage >= 2 ? BIG_MARK_SCALE : SMALL_MARK_SCALE;
        int particleCount = stage >= 2 ? 3 : 2;
        double spread = stage >= 2 ? 0.4 : 0.25;
        DustParticleOptions dust = new DustParticleOptions(
            GREEN,
            scale
        );
        for (int i = 0; i < particleCount; i++) {
            double dx = (world.getRandom().nextDouble() - 0.5) * spread;
            double dy = (world.getRandom().nextDouble() - 0.5) * spread * 0.75;
            double dz = (world.getRandom().nextDouble() - 0.5) * spread;
            world.sendParticles(
                dust,
                pos.x + dx,
                pos.y + dy,
                pos.z + dz,
                1,
                0,
                0,
                0,
                0
            );
        }
    }

    private static void handleAbility(
        ServerLevel world,
        ServerPlayer player,
        long gameTime
    ) {
        if (PENDING_ABILITIES.containsKey(player.getUUID())) return;

        ItemStack stack = player.getMainHandItem();
        if (!stack.is(ModItems.FIRELIGHT)) return;

        boolean isCrouching = player.isCrouching();
        boolean wasCrouching = WAS_CROUCHING.getOrDefault(
            player.getUUID(),
            false
        );
        WAS_CROUCHING.put(player.getUUID(), isCrouching);

        if (!isCrouching || wasCrouching) return;

        FirelightData data = player.getAttached(ModAttachments.FIRELIGHT_MARK);
        if (data == null || data.markedTarget().isEmpty() || data.stage() < 2) return;

        UUID targetUuid = data.markedTarget().get();
        Entity target = world.getEntity(targetUuid);
        if (
            target == null ||
            !target.isAlive() ||
            !(target instanceof LivingEntity living)
        ) return;

        if (
            player.distanceToSqr(living) > ABILITY_RANGE * ABILITY_RANGE
        ) return;

        if (!ManaHandler.consumeMana(player, 35.0F)) return;

        BackWeaponData backData = player.getAttached(ModAttachments.BACK_WEAPON);
        if (backData != null && backData.backWeapon() == stack) {
            player.setAttached(ModAttachments.BACK_WEAPON, new BackWeaponData(stack, backData.holdingBackWeapon()));
        }

        player.setAttached(ModAttachments.FIRELIGHT_MARK, new FirelightData());

        boolean isSpecial = world.getRandom().nextFloat() < 0.1F;
        int delayTicks = isSpecial ? 11 : 2;

        PENDING_ABILITIES.put(player.getUUID(), new PendingAbility(targetUuid, gameTime + delayTicks, isSpecial));

        world.playSound(null, player.getX(), player.getY(), player.getZ(),
            isSpecial ? ModSounds.ITEM_FIRELIGHT_ABILITY_CRITICAL_HIT : ModSounds.ITEM_FIRELIGHT_ABILITY_HIT,
            SoundSource.PLAYERS, 1.0F, 1.0F);

        var stopSound = new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(
            ModSounds.ITEM_FIRELIGHT_TARGET.location(), SoundSource.PLAYERS
        );
        for (ServerPlayer p : world.players()) {
            p.connection.send(stopSound);
        }

        Vec3 playerPos = player.position();
        for (int i = 0; i < 20; i++) {
            double dx = (world.getRandom().nextDouble() - 0.5) * 1.5;
            double dy = world.getRandom().nextDouble() * 1.0;
            double dz = (world.getRandom().nextDouble() - 0.5) * 1.5;
            world.sendParticles(
                ParticleTypes.CLOUD,
                playerPos.x + dx,
                playerPos.y + dy,
                playerPos.z + dz,
                1, 0, 0.1, 0, 0
            );
        }

        player.setInvisible(true);
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100, 0, false, false, false));
    }

    private static void handlePendingAbility(
        ServerLevel world,
        ServerPlayer player,
        long gameTime
    ) {
        PendingAbility pending = PENDING_ABILITIES.get(player.getUUID());
        if (pending == null) return;

        if (gameTime < pending.endTick) return;
        PENDING_ABILITIES.remove(player.getUUID());

        player.setInvisible(false);
        player.removeEffect(MobEffects.INVISIBILITY);

        Entity target = world.getEntity(pending.targetUuid);
        if (
            target == null ||
            !target.isAlive() ||
            !(target instanceof LivingEntity living)
        ) return;

        if (
            player.distanceToSqr(living) > ABILITY_RANGE * ABILITY_RANGE
        ) return;

        ItemStack stack = player.getMainHandItem();
        if (!stack.is(ModItems.FIRELIGHT)) return;

        Vec3 playerPos = player.position();
        Vec3 targetPos = living.position();
        Vec3 dir = new Vec3(
            playerPos.x - targetPos.x,
            0,
            playerPos.z - targetPos.z
        ).normalize();
        Vec3 landAt = new Vec3(
            targetPos.x + dir.x * 1.0,
            targetPos.y,
            targetPos.z + dir.z * 1.0
        );
        player.teleportTo(
            world,
            landAt.x,
            landAt.y,
            landAt.z,
            Set.of(),
            player.getYRot(),
            player.getXRot(),
            true
        );
        player.fallDistance = 0.0F;

        float damage = (float) player.getAttributeValue(
            Attributes.ATTACK_DAMAGE
        );
        if (pending.isSpecial) {
            player.invulnerableTime = 1;
            damage *= 2.0F;
            world.sendParticles(
                new DustParticleOptions(GREEN, 3.0F),
                living.getX(), living.getY() + living.getBbHeight() * 0.5, living.getZ(),
                180, 2.0, 2.0, 2.0, 1.5
            );
        } else {
            damage *= 1.5F;
        }
        living.hurt(player.damageSources().playerAttack(player), damage);
    }
}
