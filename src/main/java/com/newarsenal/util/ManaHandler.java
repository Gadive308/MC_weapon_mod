package com.newarsenal.util;

import com.newarsenal.attachment.ManaData;
import com.newarsenal.attachment.ModAttachments;
import com.newarsenal.networking.SyncManaPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class ManaHandler {
    private static final int MANA_REGEN_TICKS = 10;

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (server.getTickCount() % MANA_REGEN_TICKS == 0) {
                    tickManaRegen(player);
                }
            }
        });
    }

    private static void tickManaRegen(ServerPlayer player) {
        ManaData data = player.getAttached(ModAttachments.MANA_DATA);
        if (data == null) {
            data = new ManaData();
            player.setAttached(ModAttachments.MANA_DATA, data);
            return;
        }
        if (data.mana() < ManaData.MAX_MANA) {
            float newMana = Math.min(data.mana() + 1.0F, ManaData.MAX_MANA);
            player.setAttached(ModAttachments.MANA_DATA, new ManaData(newMana));
            ServerPlayNetworking.send(player, new SyncManaPayload(newMana));
        }
    }

    public static boolean consumeMana(ServerPlayer player, float amount) {
        ManaData data = player.getAttached(ModAttachments.MANA_DATA);
        if (data == null) {
            data = new ManaData();
            player.setAttached(ModAttachments.MANA_DATA, data);
        }
        if (data.mana() < amount) return false;
        float newMana = data.mana() - amount;
        player.setAttached(ModAttachments.MANA_DATA, new ManaData(newMana));
        ServerPlayNetworking.send(player, new SyncManaPayload(newMana));
        return true;
    }
}
