package com.newarsenal.legendary;

import com.newarsenal.item.ModDataComponents;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;

public final class OwnerData {
    private OwnerData() {}

    public static Optional<UUID> getOwner(ItemStack stack) {
        String raw = stack.get(ModDataComponents.FEARMONGER_OWNER);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(raw));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    public static void setOwner(ItemStack stack, UUID owner) {
        stack.set(ModDataComponents.FEARMONGER_OWNER, owner.toString());
    }

    public static boolean isOwnedBy(ItemStack stack, UUID owner) {
        return getOwner(stack).map(owner::equals).orElse(false);
    }
}
