package com.newarsenal.legendary;

import com.newarsenal.attachment.BackWeaponData;
import com.newarsenal.attachment.ModAttachments;
import com.newarsenal.item.FearmongerItem;
import com.newarsenal.item.ModItems;
import com.newarsenal.networking.SyncFearmongerCooldownPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public final class LegendaryWeaponManager {
    private static final int COOLDOWN_SYNC_INTERVAL_TICKS = 10;

    private static final Map<UUID, Map<String, Long>> COOLDOWNS = new HashMap<>();
    private static final Map<UUID, ItemStack> DEATH_RETURNS = new HashMap<>();

    private LegendaryWeaponManager() {}

    public static void initialize() {
        ServerPlayerEvents.ALLOW_DEATH.register((player, damageSource, damageAmount) -> {
            rememberDeathBoundFearmonger(player);
            return true;
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> restoreDeathBoundFearmonger(newPlayer));
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> restoreDeathBoundFearmonger(newPlayer));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.level() instanceof ServerLevel level) {
                    scanPlayer(level, player);
                }
            }
        });
    }

    public static Optional<ItemStack> findOwnedFearmonger(ServerPlayer player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(ModItems.FEARMONGER) && OwnerData.isOwnedBy(stack, player.getUUID())) {
                return Optional.of(stack);
            }
        }

        BackWeaponData backData = player.getAttached(ModAttachments.BACK_WEAPON);
        if (backData != null
            && backData.backWeapon().is(ModItems.FEARMONGER)
            && OwnerData.isOwnedBy(backData.backWeapon(), player.getUUID())) {
            return Optional.of(backData.backWeapon());
        }

        return Optional.empty();
    }

    public static boolean isOnCooldown(ServerPlayer player, LegendaryAbility ability) {
        return remainingCooldown(player, ability.id()) > 0;
    }

    public static int remainingCooldown(ServerPlayer player, String abilityId) {
        long now = player.level().getGameTime();
        long endsAt = COOLDOWNS
            .getOrDefault(player.getUUID(), Map.of())
            .getOrDefault(abilityId, 0L);
        return (int) Math.max(0L, endsAt - now);
    }

    public static void startCooldown(ServerPlayer player, LegendaryAbility ability) {
        COOLDOWNS
            .computeIfAbsent(player.getUUID(), ignored -> new HashMap<>())
            .put(ability.id(), player.level().getGameTime() + ability.cooldownTicks());
        syncCooldowns(player);
    }

    public static void onInventoryTick(ServerLevel level, Entity entity, ItemStack stack) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        if (!normalizeHeldStack(level, player, stack)) {
            stack.setCount(0);
            return;
        }
        if (stack.is(ModItems.FEARMONGER) && player.getMainHandItem() == stack) {
            FearmongerParticleManager.ambient(level, player);
        }
    }

    public static boolean handleDroppedStack(ServerLevel level, ItemStack stack) {
        if (!stack.is(ModItems.FEARMONGER)) {
            return false;
        }

        normalizeUnheldStack(level, stack);
        Optional<UUID> owner = OwnerData.getOwner(stack);
        if (owner.isEmpty()) {
            return FearmongerWorldData.get(level).isFearmongerObtained();
        }

        return returnToOwner(level, stack, owner.get());
    }

    private static void scanPlayer(ServerLevel level, ServerPlayer player) {
        int ownedCopies = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.is(ModItems.FEARMONGER)) {
                continue;
            }
            if (!normalizeHeldStack(level, player, stack)) {
                player.getInventory().setItem(slot, ItemStack.EMPTY);
                continue;
            }
            ownedCopies++;
            if (ownedCopies > 1) {
                player.getInventory().setItem(slot, ItemStack.EMPTY);
            }
        }

        BackWeaponData backData = player.getAttached(ModAttachments.BACK_WEAPON);
        if (backData != null && backData.backWeapon().is(ModItems.FEARMONGER)) {
            ItemStack backWeapon = backData.backWeapon();
            if (!normalizeHeldStack(level, player, backWeapon) || ownedCopies > 0) {
                player.setAttached(ModAttachments.BACK_WEAPON, new BackWeaponData());
            } else {
                FearmongerParticleManager.ambient(level, player);
            }
        }

        if (level.getGameTime() % COOLDOWN_SYNC_INTERVAL_TICKS == 0L && (ownedCopies > 0 || hasActiveCooldown(player))) {
            syncCooldowns(player);
        }
    }

    private static boolean hasActiveCooldown(ServerPlayer player) {
        return remainingCooldown(player, FearmongerConfig.SHADOWSTEP_ABILITY_ID) > 0
            || remainingCooldown(player, FearmongerConfig.PHANTOM_KNIFE_ABILITY_ID) > 0;
    }

    private static void syncCooldowns(ServerPlayer player) {
        if (!ServerPlayNetworking.canSend(player, SyncFearmongerCooldownPayload.TYPE)) {
            return;
        }

        ServerPlayNetworking.send(player, new SyncFearmongerCooldownPayload(
            remainingCooldown(player, FearmongerConfig.SHADOWSTEP_ABILITY_ID),
            FearmongerConfig.SHADOWSTEP_COOLDOWN_TICKS,
            remainingCooldown(player, FearmongerConfig.PHANTOM_KNIFE_ABILITY_ID),
            FearmongerConfig.PHANTOM_KNIFE_COOLDOWN_TICKS
        ));
    }

    private static boolean normalizeHeldStack(ServerLevel level, ServerPlayer holder, ItemStack stack) {
        if (!stack.is(ModItems.FEARMONGER)) {
            return true;
        }

        stack.setCount(1);
        stack.setDamageValue(0);

        FearmongerWorldData data = FearmongerWorldData.get(level);
        Optional<UUID> stackOwner = OwnerData.getOwner(stack);

        if (stackOwner.isEmpty()) {
            if (!data.isFearmongerObtained()) {
                bind(level, holder, stack, data);
                return true;
            }

            Optional<UUID> worldOwner = data.fearmongerOwner();
            if (worldOwner.isPresent()) {
                OwnerData.setOwner(stack, worldOwner.get());
                returnToOwner(level, stack, worldOwner.get());
                return false;
            }

            return false;
        }

        UUID owner = stackOwner.get();
        if (data.isFearmongerObtained()
            && data.fearmongerOwner().isPresent()
            && !data.fearmongerOwner().get().equals(owner)) {
            UUID worldOwner = data.fearmongerOwner().get();
            OwnerData.setOwner(stack, worldOwner);
            returnToOwner(level, stack, worldOwner);
            return false;
        }

        if (!data.isFearmongerObtained()) {
            data.markFearmongerObtained(owner);
        }

        if (!owner.equals(holder.getUUID())) {
            returnToOwner(level, stack, owner);
            return false;
        }

        ensureBindingCurse(level, stack);
        return true;
    }

    private static void normalizeUnheldStack(ServerLevel level, ItemStack stack) {
        FearmongerWorldData data = FearmongerWorldData.get(level);
        Optional<UUID> owner = OwnerData.getOwner(stack);
        if (owner.isEmpty() && data.fearmongerOwner().isPresent()) {
            OwnerData.setOwner(stack, data.fearmongerOwner().get());
        }
        ensureBindingCurse(level, stack);
    }

    private static void bind(ServerLevel level, ServerPlayer owner, ItemStack stack, FearmongerWorldData data) {
        OwnerData.setOwner(stack, owner.getUUID());
        data.markFearmongerObtained(owner.getUUID());
        ensureBindingCurse(level, stack);
    }

    private static boolean returnToOwner(ServerLevel level, ItemStack stack, UUID ownerId) {
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(ownerId);
        if (owner == null || owner.isRemoved()) {
            return false;
        }
        if (hasFearmonger(owner)) {
            return true;
        }
        ItemStack returned = stack.copyWithCount(1);
        OwnerData.setOwner(returned, ownerId);
        ensureBindingCurse(level, returned);
        return owner.getInventory().add(returned);
    }

    private static boolean hasFearmonger(ServerPlayer player) {
        return findOwnedFearmonger(player).isPresent();
    }

    private static boolean hasFearmongerInInventory(ServerPlayer player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(ModItems.FEARMONGER) && OwnerData.isOwnedBy(stack, player.getUUID())) {
                return true;
            }
        }
        return false;
    }

    private static void rememberDeathBoundFearmonger(ServerPlayer player) {
        findOwnedFearmonger(player).ifPresent(stack -> {
            ItemStack saved = stack.copyWithCount(1);
            OwnerData.setOwner(saved, player.getUUID());
            if (player.level() instanceof ServerLevel level) {
                ensureBindingCurse(level, saved);
            }
            DEATH_RETURNS.put(player.getUUID(), saved);
        });
    }

    private static void restoreDeathBoundFearmonger(ServerPlayer player) {
        ItemStack saved = DEATH_RETURNS.remove(player.getUUID());
        if (saved == null || hasFearmongerInInventory(player)) {
            return;
        }

        ItemStack restored = saved.copyWithCount(1);
        OwnerData.setOwner(restored, player.getUUID());
        if (player.level() instanceof ServerLevel level) {
            ensureBindingCurse(level, restored);
        }

        if (!player.getInventory().add(restored)) {
            player.getInventory().setItem(player.getInventory().getSelectedSlot(), restored);
        }
    }

    private static void ensureBindingCurse(ServerLevel level, ItemStack stack) {
        if (!(stack.getItem() instanceof FearmongerItem)) {
            return;
        }

        Holder<Enchantment> binding = level.registryAccess()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(Enchantments.BINDING_CURSE);

        if (stack.getEnchantments().getLevel(binding) <= 0) {
            stack.enchant(binding, 1);
        }
    }
}
