package com.newarsenal.item;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;

import java.util.List;
import java.util.Optional;

public class TelepathyCompassItem extends Item {
    public TelepathyCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        if (slot != EquipmentSlot.MAINHAND && slot != EquipmentSlot.OFFHAND) return;
        if (!(entity instanceof LivingEntity holder)) return;

        Player nearest = findNearestPumpkinPlayer(level.getServer().getPlayerList().getPlayers(), holder);
        LodestoneTracker current = stack.get(DataComponents.LODESTONE_TRACKER);

        if (nearest != null) {
            GlobalPos newPos = GlobalPos.of(level.dimension(), nearest.blockPosition());
            if (current == null || !current.target().map(newPos::equals).orElse(false)) {
                stack.set(DataComponents.LODESTONE_TRACKER,
                    new LodestoneTracker(Optional.of(newPos), false));
            }
        } else if (current != null) {
            stack.remove(DataComponents.LODESTONE_TRACKER);
        }
    }

    private Player findNearestPumpkinPlayer(List<? extends Player> players, LivingEntity holder) {
        Player nearest = null;
        double nearestDist = Double.MAX_VALUE;
        for (Player player : players) {
            if (player == holder || !player.isAlive()) continue;
            if (!player.getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN)) continue;
            double dist = holder.distanceToSqr(player);
            if (dist < nearestDist) {
                nearestDist = dist;
                nearest = player;
            }
        }
        return nearest;
    }
}
