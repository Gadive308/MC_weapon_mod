package com.newarsenal.client.sound;

import com.newarsenal.index.ModSounds;
import com.newarsenal.item.AshenSpearItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class AshenSpearChannelingSoundHandler {
    private static SoundInstance currentSound;

    public static void tick(Minecraft client) {
        Player player = client.player;
        if (player == null) return;

        ItemStack useItem = player.getUseItem();
        boolean isChanneling = player.isUsingItem() && useItem.getItem() instanceof AshenSpearItem
            && useItem.getUseDuration(player) - player.getUseItemRemainingTicks() >= 10;

        if (isChanneling && currentSound == null) {
            currentSound = SimpleSoundInstance.forLocalAmbience(
                ModSounds.ITEM_ASHEN_SPEAR_CHANNELING, 1.0F, 1.0F
            );
            client.getSoundManager().play(currentSound);
        } else if (!isChanneling && currentSound != null) {
            client.getSoundManager().stop(currentSound);
            currentSound = null;
        }
    }
}
