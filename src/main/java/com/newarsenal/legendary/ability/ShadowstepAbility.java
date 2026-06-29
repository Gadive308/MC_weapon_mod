package com.newarsenal.legendary.ability;

import com.newarsenal.index.ModSounds;
import com.newarsenal.legendary.FearmongerConfig;
import com.newarsenal.legendary.FearmongerParticleManager;
import com.newarsenal.legendary.LegendaryAbility;
import com.newarsenal.legendary.LegendaryWeaponManager;
import com.newarsenal.item.ModItems;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ShadowstepAbility implements LegendaryAbility {
    public static final ShadowstepAbility INSTANCE = new ShadowstepAbility();

    private ShadowstepAbility() {}

    @Override
    public String id() {
        return FearmongerConfig.SHADOWSTEP_ABILITY_ID;
    }

    @Override
    public int cooldownTicks() {
        return FearmongerConfig.SHADOWSTEP_COOLDOWN_TICKS;
    }

    @Override
    public boolean tryUse(ServerPlayer player, ItemStack stack) {
        if (!stack.is(ModItems.FEARMONGER) || LegendaryWeaponManager.isOnCooldown(player, this)) {
            return false;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return false;
        }

        BlockPos destination = findDestination(level, player);
        if (destination == null) {
            return false;
        }

        Vec3 oldPos = player.position();
        Vec3 landAt = Vec3.atBottomCenterOf(destination);
        FearmongerParticleManager.shadowstepBurst(level, oldPos);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.ITEM_FEARMONGER_SHADOWSTEP, SoundSource.PLAYERS, 0.9F, 1.0F);

        player.teleportTo(level, landAt.x, landAt.y, landAt.z, Set.of(), player.getYRot(), player.getXRot(), true);
        player.fallDistance = 0.0F;
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, FearmongerConfig.INVISIBILITY_DURATION_TICKS, 0, false, false, true));

        createDarknessField(level, player, player.position());
        level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.ITEM_FEARMONGER_LAUGH, SoundSource.PLAYERS, 1.0F, 0.8F);
        LegendaryWeaponManager.startCooldown(player, this);
        return true;
    }

    private static BlockPos findDestination(ServerLevel level, ServerPlayer player) {
        HitResult hit = player.pick(FearmongerConfig.SHADOWSTEP_RANGE, 0.0F, false);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() == HitResult.Type.MISS) {
            return null;
        }

        BlockPos first = blockHit.getBlockPos().relative(blockHit.getDirection());
        BlockPos[] candidates = new BlockPos[] {
            first,
            blockHit.getBlockPos().above(),
            blockHit.getBlockPos(),
            first.below()
        };

        for (BlockPos candidate : candidates) {
            if (isSafeLanding(level, player, candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean isSafeLanding(ServerLevel level, ServerPlayer player, BlockPos pos) {
        BlockState feet = level.getBlockState(pos);
        BlockState head = level.getBlockState(pos.above());
        BlockPos floorPos = pos.below();
        BlockState floor = level.getBlockState(floorPos);
        return feet.isAir()
            && head.isAir()
            && floor.entityCanStandOn(level, floorPos, player);
    }

    private static void createDarknessField(ServerLevel level, ServerPlayer caster, Vec3 center) {
        FearmongerParticleManager.darknessField(level, center);
        AABB field = new AABB(
            center.x - FearmongerConfig.DARKNESS_FIELD_RADIUS,
            center.y - 1.0,
            center.z - FearmongerConfig.DARKNESS_FIELD_RADIUS,
            center.x + FearmongerConfig.DARKNESS_FIELD_RADIUS,
            center.y + 2.0,
            center.z + FearmongerConfig.DARKNESS_FIELD_RADIUS
        );

        List<Entity> entities = level.getEntities((Entity) null, field, entity -> entity instanceof LivingEntity && entity != caster);
        for (Entity entity : entities) {
            if (entity instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, FearmongerConfig.DARKNESS_DURATION_TICKS, 0, false, true, true));
            }
        }
    }
}
