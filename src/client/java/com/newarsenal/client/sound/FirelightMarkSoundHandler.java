package com.newarsenal.client.sound;

import com.newarsenal.attachment.FirelightData;
import com.newarsenal.attachment.ModAttachments;
import com.newarsenal.index.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

public class FirelightMarkSoundHandler {
    private static SoundInstance currentSound;

    public static void tick(Minecraft client) {
        Player player = client.player;
        if (player == null) return;

        FirelightData data = player.getAttached(ModAttachments.FIRELIGHT_MARK);
        boolean hasBigMark = data != null && data.markedTarget().isPresent() && data.stage() >= 2;

        if (hasBigMark && currentSound == null) {
            currentSound = new SimpleSoundInstance(
                ModSounds.ITEM_FIRELIGHT_TARGET.location(),
                SoundSource.PLAYERS,
                1.0F, 1.0F,
                SoundInstance.createUnseededRandom(),
                true, 0,
                SoundInstance.Attenuation.NONE,
                0.0, 0.0, 0.0,
                true
            );
            client.getSoundManager().play(currentSound);
        } else if (!hasBigMark && currentSound != null) {
            client.getSoundManager().stop(currentSound);
            currentSound = null;
        }
    }
}
